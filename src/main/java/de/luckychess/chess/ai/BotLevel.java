package de.luckychess.chess.ai;

/**
 * Die Spielstärken der Bots – jede gehört zu einem Minecraft-Monster.
 * Reiner Java-Code (ohne Minecraft), damit die KI auch in Unit-Tests läuft.
 *
 * @param maxDepth     maximale Suchtiefe in Halbzügen
 * @param timeMs       Zeitlimit pro Zug (harte Grenze)
 * @param noise        zufälliger Fehler auf die Bewertung jedes Zuges (Centipawns, ±)
 * @param randomChance Wahrscheinlichkeit für einen komplett zufälligen Zug
 * @param quiescence   Schlagabtausch am Ende der Suche zu Ende rechnen?
 */
public enum BotLevel {
	/** Anfänger: schaut nur einen Zug voraus, sieht keine Rückschläge, spielt oft zufällig. */
	ZOMBIE("zombie", 1, 500, 160, 0.25, false),
	/** Leicht: zwei Halbzüge, noch deutliche Fehler. */
	SKELETON("skeleton", 2, 800, 70, 0.07, true),
	/** Mittel: drei Halbzüge, kleine Ungenauigkeiten. */
	CREEPER("creeper", 3, 1200, 30, 0.0, true),
	/** Schwer: rechnet tief, fast fehlerfrei. */
	ENDERMAN("enderman", 6, 2000, 8, 0.0, true),
	/** Boss: so tief, wie die Zeit erlaubt. */
	WITHER("wither", 64, 3000, 0, 0.0, true);

	private final String id;
	private final int maxDepth;
	private final long timeMs;
	private final int noise;
	private final double randomChance;
	private final boolean quiescence;

	BotLevel(String id, int maxDepth, long timeMs, int noise, double randomChance, boolean quiescence) {
		this.id = id;
		this.maxDepth = maxDepth;
		this.timeMs = timeMs;
		this.noise = noise;
		this.randomChance = randomChance;
		this.quiescence = quiescence;
	}

	public String id() {
		return id;
	}

	public int maxDepth() {
		return maxDepth;
	}

	public long timeMs() {
		return timeMs;
	}

	public int noise() {
		return noise;
	}

	public double randomChance() {
		return randomChance;
	}

	public boolean quiescence() {
		return quiescence;
	}

	/** Stufe 0..4, ungültige Werte -> null. */
	public static BotLevel byIndex(int i) {
		BotLevel[] all = values();
		return i >= 0 && i < all.length ? all[i] : null;
	}
}
