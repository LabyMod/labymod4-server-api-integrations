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

import net.labymod.serverapi.core.AddonProtocol;
import net.labymod.serverapi.core.integration.LabyModIntegrationPlayer;
import net.labymod.serverapi.integration.watchparty.model.ScreenState;
import net.labymod.serverapi.integration.watchparty.packets.MediaLookupRequestPacket;
import net.labymod.serverapi.integration.watchparty.packets.MediaLookupResultPacket;
import net.labymod.serverapi.integration.watchparty.packets.ScreenPreloadPacket;
import net.labymod.serverapi.integration.watchparty.packets.ScreenRemovePacket;
import net.labymod.serverapi.integration.watchparty.packets.ScreenStatePacket;
import net.labymod.serverapi.integration.watchparty.packets.ScreenVolumePacket;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class WatchPartyPlayer implements LabyModIntegrationPlayer {

  private final AddonProtocol addonProtocol;
  private final UUID uniqueId;

  protected WatchPartyPlayer(AddonProtocol addonProtocol, UUID uniqueId) {
    this.addonProtocol = addonProtocol;
    this.uniqueId = uniqueId;
  }

  /**
   * Shows the given state on a screen. Creates the screen if the player does not know it yet.
   */
  public void sendState(@NotNull ScreenState state) {
    this.addonProtocol.sendPacket(this.uniqueId, new ScreenStatePacket(state));
  }

  /**
   * Removes a screen and stops its playback.
   */
  public void removeScreen(@NotNull String screenId) {
    this.addonProtocol.sendPacket(this.uniqueId, new ScreenRemovePacket(screenId));
  }

  /**
   * Lets the client prepare the given media in the background, so it starts instantly once it
   * becomes the current media of the screen.
   *
   * @param url the media to prepare, or {@code null} to drop a previous hint
   */
  public void preload(@NotNull String screenId, @Nullable String url) {
    this.addonProtocol.sendPacket(this.uniqueId, new ScreenPreloadPacket(screenId, url));
  }

  /**
   * Changes the volume of a screen for this player.
   *
   * @param decibel  the volume in decibel, or the change if {@code relative} is true
   * @param relative whether the decibel value is added to the current volume
   */
  public void setVolume(@NotNull String screenId, float decibel, boolean relative) {
    this.addonProtocol.sendPacket(
        this.uniqueId,
        new ScreenVolumePacket(screenId, decibel, relative)
    );
  }

  /**
   * Asks the client to look up the title and length of the media. The client answers with a
   * {@link MediaLookupResultPacket} carrying the same request id.
   */
  public void lookupMedia(int requestId, @NotNull String url) {
    this.addonProtocol.sendPacket(this.uniqueId, new MediaLookupRequestPacket(requestId, url));
  }

  public @NotNull UUID getUniqueId() {
    return this.uniqueId;
  }

  @Override
  public String toString() {
    return "WatchPartyPlayer{uniqueId=" + this.uniqueId + '}';
  }
}
