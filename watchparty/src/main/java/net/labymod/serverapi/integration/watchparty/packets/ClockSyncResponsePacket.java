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

package net.labymod.serverapi.integration.watchparty.packets;

import net.labymod.serverapi.api.packet.Packet;
import net.labymod.serverapi.api.payload.io.PayloadReader;
import net.labymod.serverapi.api.payload.io.PayloadWriter;
import org.jetbrains.annotations.NotNull;

/**
 * Answer to a {@link ClockSyncRequestPacket}.
 */
public class ClockSyncResponsePacket implements Packet {

  private int requestId;
  private long clientTimeMillis;
  private long serverTimeMillis;

  public ClockSyncResponsePacket(int requestId, long clientTimeMillis, long serverTimeMillis) {
    this.requestId = requestId;
    this.clientTimeMillis = clientTimeMillis;
    this.serverTimeMillis = serverTimeMillis;
  }

  public static @NotNull ClockSyncResponsePacket answer(
      @NotNull ClockSyncRequestPacket request,
      long serverTimeMillis
  ) {
    return new ClockSyncResponsePacket(
        request.getRequestId(),
        request.getClientTimeMillis(),
        serverTimeMillis
    );
  }

  @Override
  public void read(@NotNull PayloadReader reader) {
    this.requestId = reader.readVarInt();
    this.clientTimeMillis = reader.readLong();
    this.serverTimeMillis = reader.readLong();
  }

  @Override
  public void write(@NotNull PayloadWriter writer) {
    writer.writeVarInt(this.requestId);
    writer.writeLong(this.clientTimeMillis);
    writer.writeLong(this.serverTimeMillis);
  }

  public int getRequestId() {
    return this.requestId;
  }

  /**
   * @return the client time copied from the request
   */
  public long getClientTimeMillis() {
    return this.clientTimeMillis;
  }

  /**
   * @return the server time when the request was answered
   */
  public long getServerTimeMillis() {
    return this.serverTimeMillis;
  }

  @Override
  public String toString() {
    return "ClockSyncResponsePacket{requestId=" + this.requestId + ", clientTimeMillis="
        + this.clientTimeMillis + ", serverTimeMillis=" + this.serverTimeMillis + '}';
  }
}
