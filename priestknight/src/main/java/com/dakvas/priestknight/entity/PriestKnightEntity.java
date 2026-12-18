package com.dakvas.priestknight.entity;

import com.dakvas.priestknight.PriestKnightMod;
import com.dakvas.priestknight.PriestKnightVariant;
import com.dakvas.priestknight.item.AmethystPoisonStrike;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Hostile amethyst knight: deep-voiced, muffled, resonant magic combatant.
 * The visible body is exactly 2 blocks tall (crests/horns/halos/wings protrude above the 2-block hitbox).
 * Wields a custom amethyst sword with vanilla iron sword stats.
 */
public class PriestKnightEntity extends Monster {
	/** Extra horizontal melee reach for the Void Bishop's long battleaxe. */
	private static final double VOID_BISHOP_EXTRA_REACH = 0.4D;
	private static final float RETREAT_HEALTH_FRACTION = 0.3F;
	/** 10 seconds at 20 ticks per second. */
	private static final int RETREAT_HEAL_TICKS = 200;

	private final PriestKnightVariant variant;
	private boolean retreating;
	private int retreatHealTicks;
	private int retreatPathCooldown;
	private int retreatThreatCooldown;
	private LivingEntity retreatThreat;

	public PriestKnightEntity(EntityType<? extends PriestKnightEntity> type, Level level,
			PriestKnightVariant variant) {
		super(type, level);
		this.variant = variant;
		this.xpReward = 12;
		Item mainHandItem = variant == PriestKnightVariant.VOID_BISHOP
				? PriestKnightMod.VOID_BATTLEAXE.get()
				: PriestKnightMod.AMETHYST_SWORD.get();
		this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(mainHandItem));
		this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
	}

	public static EntityType.EntityFactory<PriestKnightEntity> factory(PriestKnightVariant variant) {
		return (type, level) -> new PriestKnightEntity(type, level, variant);
	}

	public PriestKnightVariant getVariant() {
		return this.variant;
	}

	public boolean isRetreating() {
		return this.retreating;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 32.0)
				.add(Attributes.MOVEMENT_SPEED, 0.27)
				.add(Attributes.ATTACK_DAMAGE, 8.0)
				.add(Attributes.FOLLOW_RANGE, 32.0)
				.add(Attributes.ARMOR, 6.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.35)
				.add(Attributes.STEP_HEIGHT, 0.6);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true) {
			@Override
			public boolean canUse() {
				return !isRetreating() && super.canUse();
			}

			@Override
			public boolean canContinueToUse() {
				return !isRetreating() && super.canContinueToUse();
			}
		});
		this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.85));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0F));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false,
				target -> target != this && target.isAlive()
						&& !(target instanceof PriestKnightEntity)
						&& !(target instanceof Player player && player.isSpectator())) {
			@Override
			public boolean canUse() {
				return !isRetreating() && super.canUse();
			}

			@Override
			public boolean canContinueToUse() {
				return !isRetreating() && super.canContinueToUse();
			}
		});
	}

	@Override
	public boolean canAttack(LivingEntity target) {
		return !(target instanceof PriestKnightEntity) && super.canAttack(target);
	}

	@Override
	public void setTarget(LivingEntity target) {
		if (target instanceof PriestKnightEntity) {
			super.setTarget(null);
		} else {
			super.setTarget(target);
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return PriestKnightMod.AMBIENT_SOUNDS.get(this.variant).get();
	}

	@Override
	public int getAmbientSoundInterval() {
		return 140;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return PriestKnightMod.HURT_SOUNDS.get(this.variant).get();
	}

	@Override
	protected SoundEvent getDeathSound() {
		return PriestKnightMod.DEATH_SOUNDS.get(this.variant).get();
	}

	@Override
	protected float getSoundVolume() {
		return 1.15F;
	}

	@Override
	public float getVoicePitch() {
		return 0.88F;
	}

	// --- Amethyst sound compatibility ---
	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		this.playSound(SoundEvents.AMETHYST_BLOCK_STEP, 0.45F, 0.5F + this.random.nextFloat() * 0.12F);
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		boolean damaged = super.hurt(source, amount);
		if (damaged && !this.level().isClientSide) {
			this.playSound(SoundEvents.AMETHYST_CLUSTER_HIT, 0.6F, 0.55F + this.random.nextFloat() * 0.15F);
			if (this.retreating && source.getEntity() instanceof LivingEntity attacker
					&& !(attacker instanceof PriestKnightEntity) && attacker.isAlive()) {
				this.retreatThreat = attacker;
			}
		}
		return damaged;
	}

	@Override
	public void die(DamageSource source) {
		if (!this.level().isClientSide) {
			this.playSound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.0F, 0.5F + this.random.nextFloat() * 0.1F);
		}
		super.die(source);
	}

	@Override
	protected AABB getAttackBoundingBox() {
		AABB box = super.getAttackBoundingBox();
		if (this.variant == PriestKnightVariant.VOID_BISHOP) {
			box = box.inflate(VOID_BISHOP_EXTRA_REACH, 0.0D, VOID_BISHOP_EXTRA_REACH);
		}
		return box;
	}

	@Override
	public boolean doHurtTarget(Entity entity) {
		boolean hit = super.doHurtTarget(entity);
		if (hit && !this.level().isClientSide) {
			this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.42F, 0.6F + this.random.nextFloat() * 0.15F);
			if (entity instanceof net.minecraft.world.entity.LivingEntity living) {
				AmethystPoisonStrike.tryApplyPoison(living, this);
			}
		}
		return hit;
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.level().isClientSide) {
			this.handleRetreatTick();
		}
		// Subtle, deep crystal chime compatible with amethyst block sounds.
		if (!this.level().isClientSide && this.tickCount > 20
				&& (this.tickCount + Math.abs(this.getId()) % 61) % 170 == 0) {
			this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.24F, 0.5F + this.random.nextFloat() * 0.15F);
		}
	}

	private void handleRetreatTick() {
		if (!this.isAlive()) {
			return;
		}
		if (!this.retreating && this.getHealth() <= this.getMaxHealth() * RETREAT_HEALTH_FRACTION) {
			this.startRetreat();
		}
		if (!this.retreating) {
			return;
		}

		this.setTarget(null);
		this.retreatHealTicks++;
		if (this.retreatHealTicks >= RETREAT_HEAL_TICKS) {
			this.setHealth(this.getMaxHealth());
			this.retreating = false;
			this.retreatHealTicks = 0;
			this.retreatThreat = null;
			this.getNavigation().stop();
			return;
		}

		if (--this.retreatThreatCooldown <= 0 || this.retreatThreat == null
				|| !this.retreatThreat.isAlive() || this.retreatThreat.isRemoved()) {
			this.retreatThreat = this.findRetreatThreat();
			this.retreatThreatCooldown = 20;
		}
		if (--this.retreatPathCooldown <= 0) {
			this.moveToSafety();
			this.retreatPathCooldown = 5;
		}
		if (this.retreatThreat != null && this.retreatThreat.isAlive()) {
			this.getLookControl().setLookAt(this.retreatThreat, 30.0F, 30.0F);
		}
	}

	private void startRetreat() {
		LivingEntity currentTarget = this.getTarget();
		this.retreating = true;
		this.retreatHealTicks = 0;
		this.retreatThreatCooldown = 20;
		this.retreatPathCooldown = 0;
		this.retreatThreat = (currentTarget != null && !(currentTarget instanceof PriestKnightEntity)
				&& currentTarget.isAlive()) ? currentTarget : this.findRetreatThreat();
		this.setTarget(null);
		this.getNavigation().stop();
	}

	private LivingEntity findRetreatThreat() {
		LivingEntity lastAttacker = this.getLastHurtByMob();
		if (lastAttacker != null && !(lastAttacker instanceof PriestKnightEntity) && lastAttacker.isAlive()) {
			return lastAttacker;
		}
		LivingEntity best = null;
		double bestDist = 16.0D * 16.0D;
		for (LivingEntity candidate : this.level().getEntitiesOfClass(LivingEntity.class,
				this.getBoundingBox().inflate(16.0D),
				e -> e != this && e.isAlive() && !(e instanceof PriestKnightEntity)
						&& !(e instanceof Player player && player.isSpectator()))) {
			double dist = this.distanceToSqr(candidate);
			if (dist < bestDist) {
				best = candidate;
				bestDist = dist;
			}
		}
		return best;
	}

	private PriestKnightEntity findRetreatAlly() {
		PriestKnightEntity best = null;
		PriestKnightEntity bestAny = null;
		double bestDist = 24.0D * 24.0D;
		double bestAnyDist = 24.0D * 24.0D;
		for (PriestKnightEntity ally : this.level().getEntitiesOfClass(PriestKnightEntity.class,
				this.getBoundingBox().inflate(24.0D),
				e -> e != this && e.isAlive() && !e.isRemoved())) {
			double dist = this.distanceToSqr(ally);
			if (dist < bestAnyDist) {
				bestAny = ally;
				bestAnyDist = dist;
			}
			if (!ally.isRetreating() && dist < bestDist) {
				best = ally;
				bestDist = dist;
			}
		}
		return best != null ? best : bestAny;
	}

	private void moveToSafety() {
		PriestKnightEntity ally = this.findRetreatAlly();
		double tx;
		double ty;
		double tz;
		if (ally != null) {
			double awayX;
			double awayZ;
			if (this.retreatThreat != null && this.retreatThreat.isAlive()) {
				awayX = ally.getX() - this.retreatThreat.getX();
				awayZ = ally.getZ() - this.retreatThreat.getZ();
			} else {
				awayX = this.getX() - ally.getX();
				awayZ = this.getZ() - ally.getZ();
			}
			double len = Math.sqrt(awayX * awayX + awayZ * awayZ);
			if (len < 1.0E-4D) {
				awayX = this.getX() - ally.getX();
				awayZ = this.getZ() - ally.getZ();
				len = Math.sqrt(awayX * awayX + awayZ * awayZ);
			}
			if (len < 1.0E-4D) {
				awayX = 1.0D;
				awayZ = 0.0D;
				len = 1.0D;
			}
			// 1.8 blocks behind the ally, on the side opposite the threat.
			tx = ally.getX() + (awayX / len) * 1.8D;
			ty = ally.getY();
			tz = ally.getZ() + (awayZ / len) * 1.8D;
		} else if (this.retreatThreat != null && this.retreatThreat.isAlive()) {
			double awayX = this.getX() - this.retreatThreat.getX();
			double awayZ = this.getZ() - this.retreatThreat.getZ();
			double len = Math.sqrt(awayX * awayX + awayZ * awayZ);
			if (len < 1.0E-4D) {
				awayX = 1.0D;
				awayZ = 0.0D;
				len = 1.0D;
			}
			tx = this.getX() + (awayX / len) * 4.0D;
			ty = this.getY();
			tz = this.getZ() + (awayZ / len) * 4.0D;
		} else {
			this.getNavigation().stop();
			return;
		}
		this.getNavigation().moveTo(tx, ty, tz, 1.25D);
	}
}
