package de.luckychess.bot;

import de.luckychess.chess.ai.BotLevel;
import de.luckychess.text.Texts;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

/** Minecraft-Seite der Bots: Name, Farbe, Stimme, Größe und Partikel je Monster. */
public final class BotMonsters {
	private BotMonsters() {}

	/** "Zombie" / "Creeper" … (übersetzt). */
	public static MutableComponent name(BotLevel level) {
		return Texts.t("bot." + level.id());
	}

	/** "Anfänger" / "Boss" … (übersetzt). */
	public static MutableComponent levelName(BotLevel level) {
		return Texts.t("bot.level." + level.ordinal());
	}

	/** "Creeper (Mittel)". */
	public static MutableComponent title(BotLevel level) {
		return Texts.t("bot.title", name(level), levelName(level));
	}

	public static ChatFormatting color(BotLevel level) {
		return switch (level) {
			case ZOMBIE -> ChatFormatting.DARK_GREEN;
			case SKELETON -> ChatFormatting.WHITE;
			case CREEPER -> ChatFormatting.GREEN;
			case ENDERMAN -> ChatFormatting.LIGHT_PURPLE;
			case WITHER -> ChatFormatting.DARK_RED;
		};
	}

	/** Typisches Geräusch, wenn das Monster etwas sagt. */
	public static SoundEvent voice(BotLevel level) {
		return switch (level) {
			case ZOMBIE -> SoundEvents.ZOMBIE_AMBIENT;
			case SKELETON -> SoundEvents.SKELETON_AMBIENT;
			case CREEPER -> SoundEvents.CREEPER_PRIMED;
			case ENDERMAN -> SoundEvents.ENDERMAN_AMBIENT;
			case WITHER -> SoundEvents.WITHER_AMBIENT;
		};
	}

	/** Partikel über dem Kopf, während das Monster nachdenkt. */
	public static ParticleOptions thinkParticle(BotLevel level) {
		return switch (level) {
			case ENDERMAN -> ParticleTypes.PORTAL;
			case WITHER -> ParticleTypes.SMOKE;
			default -> ParticleTypes.ENCHANT;
		};
	}

	/**
	 * Vergrößerung am Brett: Die Figuren sind fast so groß wie ein Monster, deshalb
	 * sitzen die Gegner als Riesen hinter dem Brett – sonst wären sie verdeckt.
	 */
	public static float scale(BotLevel level) {
		return switch (level) {
			case ZOMBIE, SKELETON -> 1.6f;
			case CREEPER -> 1.75f;
			case ENDERMAN -> 1.25f;
			case WITHER -> 1.15f;
		};
	}

	/** Breite der Trefferbox (echtes Monster × Vergrößerung). */
	public static float width(BotLevel level) {
		return (level == BotLevel.WITHER ? 0.9f : 0.6f) * scale(level);
	}

	/** Höhe der Trefferbox (echtes Monster × Vergrößerung). */
	public static float height(BotLevel level) {
		return scale(level) * switch (level) {
			case ZOMBIE -> 1.95f;
			case SKELETON -> 1.99f;
			case CREEPER -> 1.7f;
			case ENDERMAN -> 2.9f;
			case WITHER -> 3.5f;
		};
	}
}
