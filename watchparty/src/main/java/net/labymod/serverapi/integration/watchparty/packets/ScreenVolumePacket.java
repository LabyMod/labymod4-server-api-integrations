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
 * Changes the volume of a screen for the receiving player.
 */
public class ScreenVolumePacket implements Packet {

  private String screenId;
  private float decibel;
  private boolean relative;

  public ScreenVolumePacket(@NotNull String screenId, float decibel, boolean relative) {
    Objects.requireNonNull(screenId, "Screen id cannot be null");
    this.screenId = screenId;
    this.decibel = decibel;
    this.relative = relative;
  }

  @Override
  public void read(@NotNull PayloadReader reader) {
    this.screenId = reader.readString();
    this.decibel = reader.readFloat();
    this.relative = reader.readBoolean();
  }

  @Override
  public void write(@NotNull PayloadWriter writer) {
    writer.writeString(this.screenId);
    writer.writeFloat(this.decibel);
    writer.writeBoolean(this.relative);
  }

  public @NotNull String getScreenId() {
    return this.screenId;
  }

  public float getDecibel() {
    return this.decibel;
  }

  public boolean isRelative() {
    return this.relative;
  }

  @Override
  public String toString() {
    return "ScreenVolumePacket{screenId='" + this.screenId + "', decibel=" + this.decibel
        + ", relative=" + this.relative + '}';
  }
}
