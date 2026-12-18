package com.dakvas.priestknight.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.UUID;

/**
 * Villager behavior handler.
 */
public final class VillagerBehaviorHandler {
	/** Baby zombie speed: zombie base 0.23 + 50% baby modifier = 0.345. */
	private static final double RUN_SPEED = 0.345D;
	private static final double SIGHT_RANGE = 16.0D;
	private static final double EXPLODE_RANGE = 0.5D;
	private static final float EXPLOSION_RADIUS = 3.0F;
	private static final int MOO_INTERVAL = 20;

	private static final String KEY_ACTIVE = "pk_villager_active";
	private static final String KEY_TARGET = "pk_villager_target";
	private static final String KEY_MOO = "pk_villager_moo";

	private VillagerBehaviorHandler() {
	}

	public static void onEntityTick(EntityTickEvent.Post event) {
		if (!(event.getEntity() instanceof Villager villager)) {
			return;
		}
		if (villager.level().isClientSide || !(villager.level() instanceof ServerLevel level)) {
			return;
		}
		if (!villager.isAlive() || villager.isRemoved() || villager.isNoAi()) {
			return;
		}

		CompoundTag data = villager.getPersistentData();
		boolean active = data.getBoolean(KEY_ACTIVE);

		if (!active) {
			ServerPlayer seen = findSeenPlayer(villager, level, SIGHT_RANGE);
			if (seen == null) {
				return;
			}
			data.putBoolean(KEY_ACTIVE, true);
			data.putUUID(KEY_TARGET, seen.getUUID());
			data.putInt(KEY_MOO, 0);
			applyRunSpeed(villager);
			active = true;
		}

		ServerPlayer target = null;
		if (data.hasUUID(KEY_TARGET)) {
			UUID targetId = data.getUUID(KEY_TARGET);
			for (ServerPlayer player : level.players()) {
				if (player.getUUID().equals(targetId)
						&& player.isAlive() && !player.isSpectator()) {
					target = player;
					break;
				}
			}
		}
		if (target == null) {
			target = findSeenPlayer(villager, level, SIGHT_RANGE);
			if (target != null) {
				data.putUUID(KEY_TARGET, target.getUUID());
			}
		}
		if (target == null) {
			return;
		}

		applyRunSpeed(villager);

		if (edgeDistanceSqr(villager, target) <= EXPLODE_RANGE * EXPLODE_RANGE) {
			data.putBoolean(KEY_ACTIVE, false);
			level.explode(villager, villager.getX(), villager.getY() + 0.5D, villager.getZ(),
					EXPLOSION_RADIUS, Level.ExplosionInteraction.MOB);
			villager.discard();
			return;
		}

		villager.getNavigation().moveTo(target, 1.0D);
		villager.getLookControl().setLookAt(target, 30.0F, 30.0F);

		int moo = data.getInt(KEY_MOO) - 1;
		if (moo <= 0) {
			villager.playSound(SoundEvents.COW_AMBIENT, 1.25F,
					0.8F + villager.getRandom().nextFloat() * 0.3F);
			moo = MOO_INTERVAL;
		}
		data.putInt(KEY_MOO, moo);
	}

	private static ServerPlayer findSeenPlayer(Villager villager, ServerLevel level, double range) {
		ServerPlayer best = null;
		double bestDist = range * range;
		for (ServerPlayer player : level.players()) {
			if (!player.isAlive() || player.isSpectator()) {
				continue;
			}
			double dist = villager.distanceToSqr(player);
			if (dist <= bestDist && villager.getSensing().hasLineOfSight(player)) {
				best = player;
				bestDist = dist;
			}
		}
		return best;
	}

	/** Squared distance between the hitboxes (0 when touching), so the villager can actually reach 0.5 blocks. */
	private static double edgeDistanceSqr(Villager villager, ServerPlayer target) {
		net.minecraft.world.phys.AABB a = villager.getBoundingBox();
		net.minecraft.world.phys.AABB b = target.getBoundingBox();
		double dx = Math.max(0.0D, Math.max(a.minX - b.maxX, b.minX - a.maxX));
		double dy = Math.max(0.0D, Math.max(a.minY - b.maxY, b.minY - a.maxY));
		double dz = Math.max(0.0D, Math.max(a.minZ - b.maxZ, b.minZ - a.maxZ));
		return dx * dx + dy * dy + dz * dz;
	}

	private static void applyRunSpeed(Villager villager) {
		AttributeInstance speed = villager.getAttribute(Attributes.MOVEMENT_SPEED);
		if (speed != null && Math.abs(speed.getBaseValue() - RUN_SPEED) > 1.0E-4D) {
			speed.setBaseValue(RUN_SPEED);
		}
	}
}
