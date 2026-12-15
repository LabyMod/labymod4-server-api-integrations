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

package net.labymod.serverapi.integration.watchparty.model;

import net.labymod.serverapi.api.payload.io.PayloadReader;
import net.labymod.serverapi.api.payload.io.PayloadWriter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Complete state of a screen at one point in server time.
 *
 * <p>The expected playback position at server time {@code t} is
 * {@code positionMillis + max(0, t - referenceTimeMillis)} while playing, and
 * {@code positionMillis} while paused. A {@code referenceTimeMillis} in the future therefore means
 * "hold at {@code positionMillis} and start at that time", which lets every client start at the
 * same moment.</p>
 */
public final class ScreenState {

  public static final long UNKNOWN_DURATION = -1L;

  private final String screenId;
  private final int sessionId;
  private final String url;
  private final String title;
  private final boolean live;
  private final long durationMillis;
  private final boolean playing;
  private final long positionMillis;
  private final long referenceTimeMillis;

  private ScreenState(
      String screenId,
      int sessionId,
      String url,
      String title,
      boolean live,
      long durationMillis,
      boolean playing,
      long positionMillis,
      long referenceTimeMillis
  ) {
    this.screenId = screenId;
    this.sessionId = sessionId;
    this.url = url;
    this.title = title;
    this.live = live;
    this.durationMillis = durationMillis;
    this.playing = playing;
    this.positionMillis = positionMillis;
    this.referenceTimeMillis = referenceTimeMillis;
  }

  /**
   * A screen without media.
   */
  public static @NotNull ScreenState idle(@NotNull String screenId, int sessionId, long serverTime) {
    return new ScreenState(
        screenId, sessionId, null, null, false, UNKNOWN_DURATION, false, 0L, serverTime
    );
  }

  public static @NotNull ScreenState media(
      @NotNull String screenId,
      int sessionId,
      @NotNull String url,
      @Nullable String title,
      boolean live,
      long durationMillis,
      boolean playing,
      long positionMillis,
      long referenceTimeMillis
  ) {
    Objects.requireNonNull(screenId, "Screen id cannot be null");
    Objects.requireNonNull(url, "Url cannot be null");
    return new ScreenState(
        screenId,
        sessionId,
        url,
        title,
        live,
        durationMillis,
        playing,
        Math.max(0L, positionMillis),
        referenceTimeMillis
    );
  }

  public static @NotNull ScreenState read(@NotNull PayloadReader reader) {
    String screenId = reader.readString();
    int sessionId = reader.readVarInt();
    String url = reader.readOptionalString();
    String title = reader.readOptionalString();
    boolean live = reader.readBoolean();
    long durationMillis = reader.readLong();
    boolean playing = reader.readBoolean();
    long positionMillis = reader.readLong();
    long referenceTimeMillis = reader.readLong();
    return new ScreenState(
        screenId,
        sessionId,
        url,
        title,
        live,
        durationMillis,
        url != null && playing,
        Math.max(0L, positionMillis),
        referenceTimeMillis
    );
  }

  public void write(@NotNull PayloadWriter writer) {
    writer.writeString(this.screenId);
    writer.writeVarInt(this.sessionId);
    writer.writeOptionalString(this.url);
    writer.writeOptionalString(this.title);
    writer.writeBoolean(this.live);
    writer.writeLong(this.durationMillis);
    writer.writeBoolean(this.playing);
    writer.writeLong(this.positionMillis);
    writer.writeLong(this.referenceTimeMillis);
  }

  /**
   * Expected playback position at the given server time.
   */
  public long positionAt(long serverTimeMillis) {
    if (!this.playing || this.live) {
      return this.positionMillis;
    }

    long position = this.positionMillis + Math.max(0L, serverTimeMillis - this.referenceTimeMillis);
    if (this.durationMillis > 0L) {
      return Math.min(position, this.durationMillis);
    }
    return position;
  }

  /**
   * @return the id of the screen, matching the id of the screen sign in the world
   */
  public @NotNull String getScreenId() {
    return this.screenId;
  }

  /**
   * @return an id that changes whenever new media starts on the screen, used to match reports
   */
  public int getSessionId() {
    return this.sessionId;
  }

  public @Nullable String getUrl() {
    return this.url;
  }

  public @Nullable String getTitle() {
    return this.title;
  }

  public boolean isLive() {
    return this.live;
  }

  public boolean hasMedia() {
    return this.url != null;
  }

  /**
   * @return the duration of the media, or {@link #UNKNOWN_DURATION}
   */
  public long getDurationMillis() {
    return this.durationMillis;
  }

  public boolean isPlaying() {
    return this.playing;
  }

  public long getPositionMillis() {
    return this.positionMillis;
  }

  /**
   * @return the server time (epoch millis) at which {@link #getPositionMillis()} is valid
   */
  public long getReferenceTimeMillis() {
    return this.referenceTimeMillis;
  }

  @Override
  public String toString() {
    return "ScreenState{" +
        "screenId='" + this.screenId + '\'' +
        ", sessionId=" + this.sessionId +
        ", url='" + this.url + '\'' +
        ", title='" + this.title + '\'' +
        ", live=" + this.live +
        ", durationMillis=" + this.durationMillis +
        ", playing=" + this.playing +
        ", positionMillis=" + this.positionMillis +
        ", referenceTimeMillis=" + this.referenceTimeMillis +
        '}';
  }
}
