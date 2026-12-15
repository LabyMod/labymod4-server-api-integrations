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

import java.util.Objects;

/**
 * Asks the client to look up the title and length of a media URL, usually right after its player
 * submitted it. Clients extract media on their own connection, which the platforms block far less
 * often than server addresses. Answered with a {@link MediaLookupResultPacket}.
 */
public class MediaLookupRequestPacket implements Packet {

  private static final int MAX_URL_LENGTH = 2048;

  private int requestId;
  private String url;

  public MediaLookupRequestPacket(int requestId, @NotNull String url) {
    Objects.requireNonNull(url, "Url cannot be null");
    this.requestId = requestId;
    this.url = url;
  }

  @Override
  public void read(@NotNull PayloadReader reader) {
    this.requestId = reader.readVarInt();
    this.url = reader.readSizedString(MAX_URL_LENGTH);
  }

  @Override
  public void write(@NotNull PayloadWriter writer) {
    writer.writeVarInt(this.requestId);
    writer.writeString(this.url);
  }

  /**
   * @return the id the client echoes in its {@link MediaLookupResultPacket}
   */
  public int getRequestId() {
    return this.requestId;
  }

  public @NotNull String getUrl() {
    return this.url;
  }

  @Override
  public String toString() {
    return "MediaLookupRequestPacket{requestId=" + this.requestId + ", url='" + this.url + "'}";
  }
}
