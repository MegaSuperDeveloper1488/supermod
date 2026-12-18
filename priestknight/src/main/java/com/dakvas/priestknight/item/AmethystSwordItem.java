package com.dakvas.priestknight.item;

import com.dakvas.priestknight.PriestKnightMod;
import com.dakvas.priestknight.effect.AmethystPoisonEffect;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;

/**
 * Amethyst Sword: same characteristics as a vanilla iron sword, but with a
 * 50% chance on hit to inflict Amethyst Poison.
 */
public class AmethystSwordItem extends SwordItem {
	public static final float POISON_CHANCE = 0.5F;

	public AmethystSwordItem(Tier tier, Properties properties) {
		super(tier, properties);
	}

	@Override
	public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		super.postHurtEnemy(stack, target, attacker);
		tryApplyPoison(target, attacker);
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
