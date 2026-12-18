package com.dakvas.priestknight.entity;

import com.dakvas.priestknight.PriestKnightMod;
import com.dakvas.priestknight.item.AmethystPoisonStrike;

import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Amethyst crystal bolt fired by the ranged knight variants. Rendered as a
 * glowing flying amethyst shard, deals magic projectile damage and can apply
 * Amethyst Poison with the same 50% chance as the melee weapons.
 */
public class AmethystBoltEntity extends ThrowableItemProjectile {
	public static final float DAMAGE = 4.0F;

	public AmethystBoltEntity(EntityType<? extends AmethystBoltEntity> type, Level level) {
		super(type, level);
	}

	public AmethystBoltEntity(Level level, LivingEntity shooter) {
		super(PriestKnightMod.AMETHYST_BOLT.get(), shooter, level);
	}

	public AmethystBoltEntity(EntityType<? extends AmethystBoltEntity> type, LivingEntity shooter, Level level) {
		super(type, shooter, level);
	}

	@Override
	protected Item getDefaultItem() {
		return Items.AMETHYST_SHARD;
	}

	@Override
	protected double getDefaultGravity() {
		return 0.02D;
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide) {
			this.level().addParticle(ParticleTypes.ELECTRIC_SPARK,
					this.getX(), this.getY(), this.getZ(),
					(this.random.nextDouble() - 0.5D) * 0.04D,
					(this.random.nextDouble() - 0.5D) * 0.04D,
					(this.random.nextDouble() - 0.5D) * 0.04D);
			if (this.random.nextInt(3) == 0) {
				this.level().addParticle(ParticleTypes.WITCH,
						this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
			}
		}
	}

	@Override
	protected void onHitEntity(EntityHitResult result) {
		super.onHitEntity(result);
		if (this.level().isClientSide) {
			return;
		}
		Entity entity = result.getEntity();
		if (!(entity instanceof LivingEntity target)) {
			return;
		}
		Entity owner = this.getOwner();
		LivingEntity livingOwner = owner instanceof LivingEntity living ? living : null;
		boolean hurt = target.hurt(this.damageSources().mobProjectile(this, livingOwner), DAMAGE);
		if (hurt && !target.isDeadOrDying() && livingOwner != null) {
			AmethystPoisonStrike.tryApplyPoison(target, livingOwner);
		}
	}

	@Override
	protected void onHit(HitResult result) {
		super.onHit(result);
		if (!this.level().isClientSide) {
			this.level().broadcastEntityEvent(this, (byte) 3);
			this.discard();
		}
	}

	@Override
	public void handleEntityEvent(byte id) {
		if (id == 3) {
			for (int i = 0; i < 12; i++) {
				double dx = (this.random.nextDouble() - 0.5D) * 0.3D;
				double dy = (this.random.nextDouble() - 0.5D) * 0.3D;
				double dz = (this.random.nextDouble() - 0.5D) * 0.3D;
				this.level().addParticle(
						new ItemParticleOption(ParticleTypes.ITEM, this.getItem()),
						this.getX(), this.getY(), this.getZ(), dx, dy, dz);
				this.level().addParticle(ParticleTypes.ELECTRIC_SPARK,
						this.getX(), this.getY(), this.getZ(), dx, dy, dz);
			}
		}
	}
}
