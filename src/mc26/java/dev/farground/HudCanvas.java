package dev.farground;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Draws the HUD line with Minecraft 26.x's drawing class. src/mc1.21.1 has its own copy. */
public record HudCanvas(GuiGraphicsExtractor g) implements Hud.Canvas {
	/** What gets registered with the loader. */
	public record Layer(Hud hud) {
		/** Up to 26.3 the HUD callback also gets the frame time, which isn't used here. */
		public void extractRenderState(GuiGraphicsExtractor g, DeltaTracker delta) {
			extractRenderState(g);
		}

		public void extractRenderState(GuiGraphicsExtractor g) {
			hud.draw(new HudCanvas(g));
		}
	}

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
		g.text(font, text, x, y, color, false);
	}
}
