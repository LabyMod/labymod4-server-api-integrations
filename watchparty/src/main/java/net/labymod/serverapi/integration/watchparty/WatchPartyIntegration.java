/*
 * MIT License
 *
 * Copyright (c) 2025 LabyMedia GmbH
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package net.labymod.serverapi.integration.watchparty;

import com.google.auto.service.AutoService;
import net.labymod.serverapi.api.packet.Direction;
import net.labymod.serverapi.core.AbstractLabyModPlayer;
import net.labymod.serverapi.core.AbstractLabyModProtocolService;
import net.labymod.serverapi.core.AddonProtocol;
import net.labymod.serverapi.core.integration.LabyModIntegrationPlayer;
import net.labymod.serverapi.core.integration.LabyModProtocolIntegration;
import net.labymod.serverapi.integration.watchparty.packets.ClockSyncRequestPacket;
import net.labymod.serverapi.integration.watchparty.packets.ClockSyncResponsePacket;
import net.labymod.serverapi.integration.watchparty.packets.MediaLookupRequestPacket;
import net.labymod.serverapi.integration.watchparty.packets.MediaLookupResultPacket;
import net.labymod.serverapi.integration.watchparty.packets.ScreenPreloadPacket;
import net.labymod.serverapi.integration.watchparty.packets.ScreenRemovePacket;
import net.labymod.serverapi.integration.watchparty.packets.ScreenReportPacket;
import net.labymod.serverapi.integration.watchparty.packets.ScreenStatePacket;
import net.labymod.serverapi.integration.watchparty.packets.ScreenVolumePacket;
import org.jetbrains.annotations.NotNull;

/**
 * Protocol of the Watch Party addon. Servers use it to show synchronized videos and streams on
 * in-world screens.
 *
 * <p>Timing model: the server is the single source of truth. Every {@link ScreenStatePacket}
 * carries a position together with the server time at which that position is valid. Clients
 * estimate the offset between their own clock and the server clock with
 * {@link ClockSyncRequestPacket}/{@link ClockSyncResponsePacket} and derive the expected position
 * themselves, so no periodic position updates are required. A reference time in the future
 * schedules a synchronized start.</p>
 */
@AutoService(LabyModProtocolIntegration.class)
public class WatchPartyIntegration implements LabyModProtocolIntegration {

  /**
   * Version of this protocol. Sent by clients with every clock sync request, so servers can
   * detect outdated addons.
   */
  public static final int PROTOCOL_VERSION = 1;

  public static final String NAMESPACE = "watchparty";

  private AbstractLabyModProtocolService protocolService;
  private AddonProtocol addonProtocol;

  @Override
  public void initialize(AbstractLabyModProtocolService protocolService) {
    if (this.protocolService != null) {
      throw new IllegalStateException("WatchPartyIntegration is already initialized");
    }

    this.protocolService = protocolService;

    this.addonProtocol = new AddonProtocol(protocolService, NAMESPACE);
    this.addonProtocol.registerPacket(0, ScreenStatePacket.class, Direction.CLIENTBOUND);
    this.addonProtocol.registerPacket(1, ScreenRemovePacket.class, Direction.CLIENTBOUND);
    this.addonProtocol.registerPacket(2, ScreenPreloadPacket.class, Direction.CLIENTBOUND);
    this.addonProtocol.registerPacket(3, ScreenVolumePacket.class, Direction.CLIENTBOUND);
    this.addonProtocol.registerPacket(4, ClockSyncResponsePacket.class, Direction.CLIENTBOUND);
    this.addonProtocol.registerPacket(5, ClockSyncRequestPacket.class, Direction.SERVERBOUND);
    this.addonProtocol.registerPacket(6, ScreenReportPacket.class, Direction.SERVERBOUND);
    this.addonProtocol.registerPacket(7, MediaLookupRequestPacket.class, Direction.CLIENTBOUND);
    this.addonProtocol.registerPacket(8, MediaLookupResultPacket.class, Direction.SERVERBOUND);

    protocolService.registry().registerProtocol(this.addonProtocol);
  }

  @Override
  public LabyModIntegrationPlayer createIntegrationPlayer(AbstractLabyModPlayer<?> labyModPlayer) {
    return new WatchPartyPlayer(this.addonProtocol, labyModPlayer.getUniqueId());
  }

  public @NotNull AddonProtocol watchPartyProtocol() {
    if (this.addonProtocol == null) {
      throw new IllegalStateException("WatchPartyIntegration is not initialized yet");
    }

    return this.addonProtocol;
  }
}
