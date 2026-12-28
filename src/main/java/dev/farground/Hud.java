package dev.farground;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;

/** A small "Farground 42% · 95/s · ~1h 20m left" line in a corner of the screen. */
public final class Hud {
	private static final int MARGIN = 4;
	private static final int PAD = 3;

	/** The drawing calls this needs. Minecraft's own class for them differs per version (see HudCanvas). */
	public interface Canvas {
		int width();
		int height();
		void fill(int x0, int y0, int x1, int y1, int color);
		void text(Font font, String text, int x, int y, int color);
	}

	public void draw(Canvas g) {
		FrameStats.frame(); // called every frame: feeds the stutter detector
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) return; // (HUD elements are skipped entirely while F1 hides the GUI)
		FargroundConfig cfg = Farground.config();
		if (cfg == null || cfg.hud == FargroundConfig.HudMode.OFF) return;
		// Singleplayer: from the generator in this game. On a server: what the server sent.
		Generator gen = Farground.generator();
		ServerStatus st = gen != null ? gen.status(mc.player.getUUID()) : ServerStatus.fromServer();
		if (st == null) return;

		boolean done = st.state() == ServerStatus.DONE;
		if (cfg.hud == FargroundConfig.HudMode.WHILE_GENERATING && (done || st.toppingUp())) return;

		String text = switch (st.state()) {
			case ServerStatus.DONE -> Tr.str("farground.hud.done");
			case ServerStatus.PAUSED -> Tr.str("farground.hud.paused");
			case ServerStatus.BATTERY -> Tr.str("farground.hud.battery");
			case ServerStatus.MEMORY -> Tr.str("farground.hud.memory");
			case ServerStatus.DISK -> Tr.str("farground.hud.disk");
			case ServerStatus.AREA -> Tr.str("farground.hud.area", Tr.n(st.rate()));
			default -> {
				String extra = switch (st.extra()) {
					case ServerStatus.EXTRA_TUNING -> Tr.str("farground.hud.tuning");
					case ServerStatus.EXTRA_SLOWED -> Tr.str("farground.hud.slowed");
					case ServerStatus.EXTRA_TURBO -> Tr.str("farground.hud.turbo");
					default -> "";
				};
				String eta = st.secondsLeft() < 0 ? "" : Tr.str("farground.hud.eta", Tr.duration(st.secondsLeft()));
				yield Tr.str("farground.hud.progress", (int) Math.floor(st.progress() * 100), Tr.n(st.rate()), eta + extra);
			}
		};

		var font = mc.font;
		int w = font.width(text) + PAD * 2;
		int h = font.lineHeight + PAD * 2 - 1;
		int sw = g.width(), sh = g.height();
		int x = switch (cfg.hudCorner) {
			case TOP_LEFT, BOTTOM_LEFT -> MARGIN;
			case TOP_RIGHT, BOTTOM_RIGHT -> sw - w - MARGIN;
		};
		int y = switch (cfg.hudCorner) {
			case TOP_LEFT, TOP_RIGHT -> MARGIN;
			case BOTTOM_LEFT, BOTTOM_RIGHT -> sh - h - MARGIN;
		};
		g.fill(x, y, x + w, y + h, 0x80000000);
		g.text(font, text, x + PAD, y + PAD, 0xFFFFFFFF);
	}
}
