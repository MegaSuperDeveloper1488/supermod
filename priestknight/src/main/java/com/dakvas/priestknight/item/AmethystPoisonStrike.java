package com.dakvas.priestknight.item;

import com.dakvas.priestknight.PriestKnightMod;
import com.dakvas.priestknight.effect.AmethystPoisonEffect;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

/**
 * Shared melee-hit Amethyst Poison roll used by all weapons of the mod
 * (sword, battle axe) and by knight mob attacks.
 */
public final class AmethystPoisonStrike {
	public static final float POISON_CHANCE = 0.5F;

	private AmethystPoisonStrike() {
	}

	/** Rolls the 50% amethyst poison chance for a successful melee hit. */
	public static void tryApplyPoison(LivingEntity target, LivingEntity attacker) {
		if (target.level().isClientSide) {
			return;
		}
		if (target.getRandom().nextFloat() < POISON_CHANCE) {
			target.addEffect(new MobEffectInstance(
					PriestKnightMod.AMETHYST_POISON,
					AmethystPoisonEffect.DURATION,
					0), attacker);
			attacker.playSound(SoundEvents.AMETHYST_CLUSTER_HIT, 0.55F,
					0.6F + target.getRandom().nextFloat() * 0.1F);
		}
	}
}
