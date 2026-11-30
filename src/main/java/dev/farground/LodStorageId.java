package dev.farground;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.List;
import java.util.UUID;

/**
 * Tells whether a LOD mod's storage is still the one Farground's progress file was filled for.
 *
 * Farground's DoneIndex remembers which chunks were already sent, so they aren't generated again.
 * If the LOD storage is deleted, renamed or recreated (say, after a corrupt cache was moved
 * aside), the index would still say "done" and the distance would stay empty. So Farground keeps
 * two things in step:
 * <ul>
 *   <li>a marker file with a random id inside the LOD mod's folder for this dimension. A
 *       replaced or renamed folder doesn't have it (or has a different one);</li>
 *   <li>a record next to Farground's progress file with that id and the creation time of the
 *       storage folder, which catches the storage folder alone being recreated.</li>
 * </ul>
 * The creation time is only trusted once it has been seen to differ from the folder's last
 * change time: on file systems that don't keep creation times, Java reports the last change time
 * instead, which moves every time the LOD mod writes and would look like a new folder each time.
 *
 * No Minecraft classes here, so it can be tested on its own.
 */
final class LodStorageId {
	private LodStorageId() {}

	static final String MARKER = "farground-id.txt";

	enum Result {
		/** The storage folder doesn't exist yet; ask again later. */
		NOT_YET,
		/** Same storage as before (or first time seen, with nothing to compare to). */
		SAME,
		/** The storage was replaced or emptied: the progress record no longer applies. */
		REPLACED
	}

	/**
	 * Compares the LOD storage with the record and brings both up to date.
	 *
	 * @param lodDir  the LOD mod's folder for this world and dimension (where the marker goes)
	 * @param storage the folder holding the LOD data itself (inside lodDir or lodDir itself)
	 * @param record  Farground's record file, next to its progress file
	 */
	static Result check(Path lodDir, Path storage, Path record) throws IOException {
		if (!Files.isDirectory(storage)) return Result.NOT_YET;

		BasicFileAttributes attrs = Files.readAttributes(storage, BasicFileAttributes.class);
		long created = attrs.creationTime().toMillis();
		boolean createdTrusted = created != attrs.lastModifiedTime().toMillis();

		Path markerFile = lodDir.resolve(MARKER);
		String marker = Files.isRegularFile(markerFile) ? Files.readString(markerFile, StandardCharsets.UTF_8).strip() : null;
		Rec rec = Rec.read(record);

		Result result;
		if (rec == null) {
			// First run with this check (or the record was lost): nothing to compare with, so
			// trust the progress file as before and start keeping the record from here.
			result = Result.SAME;
		} else if (marker == null || !marker.equals(rec.id)) {
			result = Result.REPLACED;
		} else if (rec.createdTrusted && createdTrusted && rec.created != created) {
			result = Result.REPLACED;
		} else {
			result = Result.SAME;
		}

		String id = marker;
		if (id == null || id.isEmpty() || result == Result.REPLACED) {
			id = UUID.randomUUID().toString();
			writeAtomically(markerFile, id + "\n");
		}
		// Keep a trusted creation time once seen, even if the folder looks untouched later on.
		boolean keepOld = result == Result.SAME && rec != null && rec.createdTrusted && !createdTrusted;
		Rec now = keepOld ? new Rec(id, rec.created, true) : new Rec(id, created, createdTrusted);
		if (!now.equals(rec)) writeAtomically(record, now.text());
		return result;
	}

	private record Rec(String id, long created, boolean createdTrusted) {
		String text() {
			return "id=" + id + "\ncreated=" + created + "\ncreatedTrusted=" + createdTrusted + "\n";
		}

		static Rec read(Path file) throws IOException {
			if (!Files.isRegularFile(file)) return null;
			String id = null;
			long created = 0;
			boolean trusted = false;
			List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
			for (String line : lines) {
				int eq = line.indexOf('=');
				if (eq < 0) continue;
				String k = line.substring(0, eq).strip(), v = line.substring(eq + 1).strip();
				try {
					switch (k) {
						case "id" -> id = v;
						case "created" -> created = Long.parseLong(v);
						case "createdTrusted" -> trusted = Boolean.parseBoolean(v);
						default -> {}
					}
				} catch (NumberFormatException e) {
					return null;
				}
			}
			return id == null || id.isEmpty() ? null : new Rec(id, created, trusted);
		}
	}

	private static void writeAtomically(Path file, String text) throws IOException {
		Files.createDirectories(file.getParent());
		Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
		Files.writeString(tmp, text, StandardCharsets.UTF_8);
		try {
			Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
		} catch (java.nio.file.AtomicMoveNotSupportedException e) {
			Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
		}
	}
}
