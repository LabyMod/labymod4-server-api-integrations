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
import net.labymod.serverapi.integration.watchparty.model.ScreenStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Sent by the client whenever its playback status of a screen changes.
 */
public class ScreenReportPacket implements Packet {

  private static final int MAX_MESSAGE_LENGTH = 256;

  private String screenId;
  private int sessionId;
  private ScreenStatus status;
  private long positionMillis;
  private String message;

  public ScreenReportPacket(
      @NotNull String screenId,
      int sessionId,
      @NotNull ScreenStatus status,
      long positionMillis,
      @Nullable String message
  ) {
    Objects.requireNonNull(screenId, "Screen id cannot be null");
    Objects.requireNonNull(status, "Status cannot be null");
    this.screenId = screenId;
    this.sessionId = sessionId;
    this.status = status;
    this.positionMillis = positionMillis;
    this.message = message != null && message.length() > MAX_MESSAGE_LENGTH
        ? message.substring(0, MAX_MESSAGE_LENGTH)
        : message;
  }

  @Override
  public void read(@NotNull PayloadReader reader) {
    this.screenId = reader.readString();
    this.sessionId = reader.readVarInt();
    this.status = ScreenStatus.byId(reader.readVarInt());
    this.positionMillis = reader.readLong();
    this.message = reader.readOptional(() -> reader.readSizedString(MAX_MESSAGE_LENGTH));
  }

  @Override
  public void write(@NotNull PayloadWriter writer) {
    writer.writeString(this.screenId);
    writer.writeVarInt(this.sessionId);
    writer.writeVarInt(this.status.ordinal());
    writer.writeLong(this.positionMillis);
    writer.writeOptionalString(this.message);
  }

  public @NotNull String getScreenId() {
    return this.screenId;
  }

  /**
   * @return the session id of the state this report belongs to
   */
  public int getSessionId() {
    return this.sessionId;
  }

  public @NotNull ScreenStatus getStatus() {
    return this.status;
  }

  /**
   * @return the playback position of the client when the report was sent
   */
  public long getPositionMillis() {
    return this.positionMillis;
  }

  /**
   * @return a short, user-readable reason for {@link ScreenStatus#FAILED}
   */
  public @Nullable String getMessage() {
    return this.message;
  }

  @Override
  public String toString() {
    return "ScreenReportPacket{screenId='" + this.screenId + "', sessionId=" + this.sessionId
        + ", status=" + this.status + ", positionMillis=" + this.positionMillis + ", message='"
        + this.message + "'}";
  }
}
