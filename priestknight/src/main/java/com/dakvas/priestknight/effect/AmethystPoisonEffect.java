package com.dakvas.priestknight.effect;

import com.dakvas.priestknight.PriestKnightMod;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * Amethyst Poison: every 1.5 seconds (30 ticks) deals 1 heart (2 HP) of magic
 * damage and slows movement. Also renders an amethyst overlay for the local player.
 */
public class AmethystPoisonEffect extends MobEffect {
	public static final int COLOR = 0xB46BFF;
	public static final int TICK_INTERVAL = 30;
	/** 119 ticks: first damage tick happens after 29 ticks, then every 30 (3 ticks of damage total). */
	public static final int DURATION = 119;

	public AmethystPoisonEffect() {
		super(MobEffectCategory.HARMFUL, COLOR);
		this.addAttributeModifier(Attributes.MOVEMENT_SPEED,
				ResourceLocation.fromNamespaceAndPath(PriestKnightMod.MOD_ID, "effect.amethyst_poison_slow"),
				-0.30D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
		return duration % TICK_INTERVAL == 0;
	}

	@Override
	public boolean applyEffectTick(LivingEntity entity, int amplifier) {
		if (!entity.level().isClientSide) {
			entity.hurt(entity.damageSources().magic(), 2.0F);
			if (entity.level() instanceof ServerLevel serverLevel) {
				serverLevel.sendParticles(ParticleTypes.WITCH,
						entity.getX(), entity.getY() + entity.getBbHeight() * 0.55, entity.getZ(),
						6, 0.35, 0.45, 0.35, 0.02);
				serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
						entity.getX(), entity.getY() + entity.getBbHeight() * 0.55, entity.getZ(),
						4, 0.30, 0.40, 0.30, 0.03);
			}
		}
		return true;
	}
}
