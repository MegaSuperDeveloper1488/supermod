package com.dakvas.priestknight;

/**
 * All Priest Knight model variants. Each variant is a separate entity type with
 * its own spawn egg, model geometry and texture pair.
 */
public enum PriestKnightVariant {
	PRIEST_KNIGHT("priest_knight", 0xF1ECDE, 0x7EDCFF, true),
	CRUSADER("crusader", 0xF4EFE3, 0xC9343C, false),
	FROST_BISHOP("frost_bishop", 0xE8F5FF, 0x5FD4FF, false),
	SERAPH("seraph", 0xFFF7E3, 0xF2C45C, false),
	CARDINAL("cardinal", 0xF4EBDD, 0x8E1F2B, false),
	DAWN_PALADIN("dawn_paladin", 0xF0F4F8, 0x4A8FDB, false),
	AMETHYST_PRIEST("amethyst_priest", 0xE4C8FF, 0x8A45D6, false),
	PURPUR_PALADIN("purpur_paladin", 0xD8B8F0, 0xB56BFF, false),
	VOID_BISHOP("void_bishop", 0x2A1B36, 0xA65CFF, false),
	AMETHYST_SPELLBLADE("amethyst_spellblade", 0xD9C2F2, 0xB06CFF, false);

	public final String id;
	public final int eggPrimary;
	public final int eggSecondary;
	/** True only for the original base variant. */
	public final boolean original;

	PriestKnightVariant(String id, int eggPrimary, int eggSecondary, boolean original) {
		this.id = id;
		this.eggPrimary = eggPrimary;
		this.eggSecondary = eggSecondary;
		this.original = original;
	}

	public String spawnEggId() {
		return id + "_spawn_egg";
	}

	public String texturePath() {
		return "textures/entity/" + id + ".png";
	}

	public String glowTexturePath() {
		return "textures/entity/" + id + "_glow.png";
	}
}
