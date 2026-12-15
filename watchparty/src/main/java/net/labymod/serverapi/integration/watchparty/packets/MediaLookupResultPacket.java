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
import org.jetbrains.annotations.Nullable;

/**
 * The client's answer to a {@link MediaLookupRequestPacket}. Servers should treat the values as
 * player input: they come from the client that submitted the media.
 */
public class MediaLookupResultPacket implements Packet {

  public static final int MAX_TITLE_LENGTH = 256;
  private static final int MAX_ERROR_LENGTH = 256;

  private int requestId;
  private boolean success;
  private String title;
  private long durationMillis;
  private boolean live;
  private String error;

  private MediaLookupResultPacket(
      int requestId,
      boolean success,
      @Nullable String title,
      long durationMillis,
      boolean live,
      @Nullable String error
  ) {
    this.requestId = requestId;
    this.success = success;
    this.title = truncate(title, MAX_TITLE_LENGTH);
    this.durationMillis = durationMillis;
    this.live = live;
    this.error = truncate(error, MAX_ERROR_LENGTH);
  }

  /**
   * @param durationMillis length of the media, or -1 if unknown or live
   */
  public static MediaLookupResultPacket found(
      int requestId,
      @Nullable String title,
      long durationMillis,
      boolean live
  ) {
    return new MediaLookupResultPacket(requestId, true, title, live ? -1L : durationMillis, live,
        null);
  }

  /**
   * @param error a short, user-readable reason
   */
  public static MediaLookupResultPacket failed(int requestId, @Nullable String error) {
    return new MediaLookupResultPacket(requestId, false, null, -1L, false, error);
  }

  @Override
  public void read(@NotNull PayloadReader reader) {
    this.requestId = reader.readVarInt();
    this.success = reader.readBoolean();
    this.title = reader.readOptional(() -> reader.readSizedString(MAX_TITLE_LENGTH));
    this.durationMillis = reader.readLong();
    this.live = reader.readBoolean();
    this.error = reader.readOptional(() -> reader.readSizedString(MAX_ERROR_LENGTH));
  }

  @Override
  public void write(@NotNull PayloadWriter writer) {
    writer.writeVarInt(this.requestId);
    writer.writeBoolean(this.success);
    writer.writeOptionalString(this.title);
    writer.writeLong(this.durationMillis);
    writer.writeBoolean(this.live);
    writer.writeOptionalString(this.error);
  }

  public int getRequestId() {
    return this.requestId;
  }

  /**
   * @return whether the client could extract the media
   */
  public boolean isSuccess() {
    return this.success;
  }

  public @Nullable String getTitle() {
    return this.title;
  }

  /**
   * @return the length in milliseconds, or -1 if unknown or live
   */
  public long getDurationMillis() {
    return this.durationMillis;
  }

  public boolean isLive() {
    return this.live;
  }

  /**
   * @return why the lookup failed, if it did
   */
  public @Nullable String getError() {
    return this.error;
  }

  private static String truncate(String value, int maxLength) {
    return value != null && value.length() > maxLength ? value.substring(0, maxLength) : value;
  }

  @Override
  public String toString() {
    return "MediaLookupResultPacket{requestId=" + this.requestId + ", success=" + this.success
        + ", title='" + this.title + "', durationMillis=" + this.durationMillis + ", live="
        + this.live + ", error='" + this.error + "'}";
  }
}
