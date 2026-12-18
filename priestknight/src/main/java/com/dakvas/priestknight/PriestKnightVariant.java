package com.dakvas.priestknight;

/**
 * The eight amethyst-themed Priest Knight variants: four melee knights and
 * four ranged crystal casters with slightly shifted palettes. Each variant is
 * a separate entity type with its own spawn egg, model geometry, texture pair
 * and sounds.
 */
public enum PriestKnightVariant {
	AMETHYST_PRIEST("amethyst_priest", 0xE4C8FF, 0x8A45D6, false),
	PURPUR_PALADIN("purpur_paladin", 0xD8B8F0, 0xB56BFF, false),
	VOID_BISHOP("void_bishop", 0x2A1B36, 0xA65CFF, false),
	AMETHYST_SPELLBLADE("amethyst_spellblade", 0xD9C2F2, 0xB06CFF, false),
	AMETHYST_ORACLE("amethyst_oracle", 0xF0D2FF, 0xD05ADF, true),
	ROSE_PALADIN("rose_paladin", 0xFFD6F2, 0xE05AB8, true),
	STAR_BISHOP("star_bishop", 0x1E2248, 0x6F8CFF, true),
	PRISM_SPELLBLADE("prism_spellblade", 0xE0F6FF, 0x5AC8FF, true);

	public final String id;
	public final int eggPrimary;
	public final int eggSecondary;
	/** Ranged casters shoot amethyst bolts instead of using melee attacks. */
	public final boolean ranged;

	PriestKnightVariant(String id, int eggPrimary, int eggSecondary, boolean ranged) {
		this.id = id;
		this.eggPrimary = eggPrimary;
		this.eggSecondary = eggSecondary;
		this.ranged = ranged;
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
