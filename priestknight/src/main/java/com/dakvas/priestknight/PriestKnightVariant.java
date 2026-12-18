package com.dakvas.priestknight;

/**
 * The four amethyst-themed Priest Knight variants. Each variant is a separate
 * entity type with its own spawn egg, model geometry, texture pair and sounds.
 */
public enum PriestKnightVariant {
	AMETHYST_PRIEST("amethyst_priest", 0xE4C8FF, 0x8A45D6),
	PURPUR_PALADIN("purpur_paladin", 0xD8B8F0, 0xB56BFF),
	VOID_BISHOP("void_bishop", 0x2A1B36, 0xA65CFF),
	AMETHYST_SPELLBLADE("amethyst_spellblade", 0xD9C2F2, 0xB06CFF);

	public final String id;
	public final int eggPrimary;
	public final int eggSecondary;

	PriestKnightVariant(String id, int eggPrimary, int eggSecondary) {
		this.id = id;
		this.eggPrimary = eggPrimary;
		this.eggSecondary = eggSecondary;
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
