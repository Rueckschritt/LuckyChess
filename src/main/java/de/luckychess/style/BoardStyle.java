package de.luckychess.style;

import de.luckychess.text.Texts;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.StringRepresentable;

/**
 * Die Brett-Stile: für den Mini-Schachbrett-Block (Blockstate {@code style})
 * und für die Felder der 2D-Ansicht. Die Namen stecken in Texturen, Modellen und
 * Spielständen – nicht umbenennen (siehe auch tools/make_board_styles.py).
 */
public enum BoardStyle implements StringRepresentable {
	CLASSIC("classic"),
	WOOD("wood"),
	MARBLE("marble"),
	TOURNAMENT("tournament"),
	ICE("ice"),
	NETHER("nether"),
	END("end"),
	OCEAN("ocean");

	private static final BoardStyle[] VALUES = values();

	private final String id;

	BoardStyle(String id) {
		this.id = id;
	}

	public String id() {
		return id;
	}

	@Override
	public String getSerializedName() {
		return id;
	}

	/** Nächster Stil, nach dem letzten wieder der erste. */
	public BoardStyle next() {
		return VALUES[(ordinal() + 1) % VALUES.length];
	}

	/** Stil zu einem Namen; unbekannt → {@link #CLASSIC}. */
	public static BoardStyle byId(String id) {
		for (BoardStyle s : VALUES) if (s.id.equals(id)) return s;
		return CLASSIC;
	}

	/** Übersetzter Name, z. B. "Marmor". */
	public MutableComponent displayName() {
		return Texts.t("style." + id);
	}
}
