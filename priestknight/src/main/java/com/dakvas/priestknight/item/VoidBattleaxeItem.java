package com.dakvas.priestknight.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;

/**
 * Void Battleaxe: a massive double-bladed axe in the Void Bishop's obsidian and
 * amethyst style. Has vanilla diamond axe characteristics, but with the same
 * 50% chance on hit to inflict Amethyst Poison as the Amethyst Sword.
 */
public class VoidBattleaxeItem extends AxeItem {
	public VoidBattleaxeItem(Tier tier, Properties properties) {
		super(tier, properties);
	}

	@Override
	public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		super.postHurtEnemy(stack, target, attacker);
		AmethystPoisonStrike.tryApplyPoison(target, attacker);
	}
}
