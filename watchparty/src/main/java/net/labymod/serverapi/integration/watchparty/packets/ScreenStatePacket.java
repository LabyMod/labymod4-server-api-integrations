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
import net.labymod.serverapi.integration.watchparty.model.ScreenState;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * Creates or updates a screen. Servers send it whenever the state changes and periodically as a
 * heartbeat.
 */
public class ScreenStatePacket implements Packet {

  private ScreenState state;

  public ScreenStatePacket(@NotNull ScreenState state) {
    Objects.requireNonNull(state, "State cannot be null");
    this.state = state;
  }

  @Override
  public void read(@NotNull PayloadReader reader) {
    this.state = ScreenState.read(reader);
  }

  @Override
  public void write(@NotNull PayloadWriter writer) {
    this.state.write(writer);
  }

  public @NotNull ScreenState state() {
    return this.state;
  }

  @Override
  public String toString() {
    return "ScreenStatePacket{state=" + this.state + '}';
  }
}
