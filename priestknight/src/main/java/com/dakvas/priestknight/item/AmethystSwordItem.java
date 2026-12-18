package com.dakvas.priestknight.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;

/**
 * Amethyst Sword: same characteristics as a vanilla iron sword, but with a
 * 50% chance on hit to inflict Amethyst Poison.
 */
public class AmethystSwordItem extends SwordItem {
	public AmethystSwordItem(Tier tier, Properties properties) {
		super(tier, properties);
	}

	@Override
	public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		super.postHurtEnemy(stack, target, attacker);
		AmethystPoisonStrike.tryApplyPoison(target, attacker);
	}
}
