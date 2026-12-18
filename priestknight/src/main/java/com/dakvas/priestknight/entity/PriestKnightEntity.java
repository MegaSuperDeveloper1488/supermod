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
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Hostile amethyst knight: deep-voiced, muffled, resonant magic combatant.
 * The visible body is exactly 2 blocks tall (crests/horns/halos/wings protrude above the 2-block hitbox).
 * Melee variants wield a custom amethyst sword (Void Bishop — battleaxe); the
 * four ranged variants use a vanilla bow with vanilla arrows.
 */
public class PriestKnightEntity extends Monster implements RangedAttackMob {
	/** Extra horizontal melee reach for the Void Bishop's long battleaxe. */
	private static final double VOID_BISHOP_EXTRA_REACH = 0.4D;

	private final PriestKnightVariant variant;

	public PriestKnightEntity(EntityType<? extends PriestKnightEntity> type, Level level,
			PriestKnightVariant variant) {
		super(type, level);
		this.variant = variant;
		this.xpReward = 12;
		ItemStack mainHandItem;
		if (variant.ranged) {
			mainHandItem = new ItemStack(Items.BOW);
		} else if (variant == PriestKnightVariant.VOID_BISHOP) {
			mainHandItem = new ItemStack(PriestKnightMod.VOID_BATTLEAXE.get());
		} else {
			mainHandItem = new ItemStack(PriestKnightMod.AMETHYST_SWORD.get());
		}
		this.setItemSlot(EquipmentSlot.MAINHAND, mainHandItem);
		this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
	}

	public static EntityType.EntityFactory<PriestKnightEntity> factory(PriestKnightVariant variant) {
		return (type, level) -> new PriestKnightEntity(type, level, variant);
	}

	public PriestKnightVariant getVariant() {
		return this.variant;
	}

	/**
	 * Null-safe because {@link #registerGoals()} is invoked from the superclass
	 * constructor before {@code this.variant} is assigned.
	 */
	private boolean isRanged() {
		return this.variant != null && this.variant.ranged;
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
		// registerGoals() runs inside the Mob superclass constructor, before
		// this.variant is assigned, so pick melee/ranged lazily via canUse().
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true) {
			@Override
			public boolean canUse() {
				return !isRanged() && super.canUse();
			}

			@Override
			public boolean canContinueToUse() {
				return !isRanged() && super.canContinueToUse();
			}
		});
		// RangedBowAttackGoal checks isHoldingBow(), so melee variants (sword /
		// battleaxe) ignore it and ranged variants (bow) use it.
		this.goalSelector.addGoal(2, new RangedBowAttackGoal<>(this, 1.0D, 30, 15.0F));
		this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.85));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0F));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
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
	public void performRangedAttack(LivingEntity target, float velocity) {
		ItemStack weapon = this.getMainHandItem();
		AbstractArrow arrow = ProjectileUtil.getMobArrow(
				this, new ItemStack(Items.ARROW), velocity, weapon);
		double dx = target.getX() - this.getX();
		double dy = target.getY(0.3333333333333333D) - arrow.getY();
		double dz = target.getZ() - this.getZ();
		double horizontal = Math.sqrt(dx * dx + dz * dz);
		arrow.shoot(dx, dy + horizontal * 0.2F, dz, 1.6F,
				(float) (14 - this.level().getDifficulty().getId() * 4));
		this.playSound(SoundEvents.SKELETON_SHOOT, 1.0F,
				1.0F / (this.random.nextFloat() * 0.4F + 0.8F));
		this.level().addFreshEntity(arrow);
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
		// Subtle, deep crystal chime compatible with amethyst block sounds.
		if (!this.level().isClientSide && this.tickCount > 20
				&& (this.tickCount + Math.abs(this.getId()) % 61) % 170 == 0) {
			this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.24F, 0.5F + this.random.nextFloat() * 0.15F);
		}
	}
}
