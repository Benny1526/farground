package dev.farground;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** Draws the HUD line with Minecraft 1.21.1's drawing class. The 26.x copy is in src/mc26. */
public record HudCanvas(GuiGraphics g) implements Hud.Canvas {
	@Override
	public int width() {
		return g.guiWidth();
	}

	@Override
	public int height() {
		return g.guiHeight();
	}

	@Override
	public void fill(int x0, int y0, int x1, int y1, int color) {
		g.fill(x0, y0, x1, y1, color);
	}

	@Override
	public void text(Font font, String text, int x, int y, int color) {
		g.drawString(font, text, x, y, color, false);
	}
}
