package dev.farground;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * What the corner display shows. In singleplayer it is read straight from the generator; on a
 * server, the server sends it once a second to players who have Farground installed, so their
 * corner display works there too. Players without it (vanilla, Bedrock through Geyser) get nothing.
 *
 * @param state       what Farground is doing (one of the constants below)
 * @param progress    0..1 of the area around this player
 * @param rate        chunks per second over the last few seconds
 * @param secondsLeft time left for this player's area at the average speed, -1 if unknown
 * @param extra       why the speed is what it is (one of the EXTRA_ constants)
 * @param toppingUp   just adding the strips that come into range as you move (not worth showing)
 */
public record ServerStatus(byte state, float progress, float rate, int secondsLeft, byte extra, boolean toppingUp)
		implements CustomPacketPayload {
	public static final byte WORKING = 0, DONE = 1, PAUSED = 2, BATTERY = 3, MEMORY = 4, AREA = 5, DISK = 6;
	public static final byte EXTRA_NONE = 0, EXTRA_TUNING = 1, EXTRA_SLOWED = 2, EXTRA_TURBO = 3;

	public static final Type<ServerStatus> TYPE = GameCompat.payloadType("status");

	public static final StreamCodec<FriendlyByteBuf, ServerStatus> CODEC = StreamCodec.of(
			(buf, s) -> {
				// (int): NeoForge adds a writeByte(byte), and this has to compile the same on both loaders.
				buf.writeByte((int) s.state);
				buf.writeFloat(s.progress);
				buf.writeFloat(s.rate);
				buf.writeInt(s.secondsLeft);
				buf.writeByte((int) s.extra);
				buf.writeBoolean(s.toppingUp);
			},
			buf -> new ServerStatus(buf.readByte(), buf.readFloat(), buf.readFloat(), buf.readInt(), buf.readByte(), buf.readBoolean()));

	@Override
	public Type<ServerStatus> type() {
		return TYPE;
	}

	/** The latest status from the server, and when it arrived (client side). */
	private static volatile ServerStatus received;
	private static volatile long receivedAt;

	/** Called on the client when the server sends a status. */
	public static void receive(ServerStatus s) {
		received = s;
		receivedAt = System.nanoTime();
	}

	/** The server's status if one arrived in the last few seconds (so it disappears after you leave), else null. */
	public static ServerStatus fromServer() {
		ServerStatus s = received;
		return s != null && System.nanoTime() - receivedAt < 5_000_000_000L ? s : null;
	}
}
