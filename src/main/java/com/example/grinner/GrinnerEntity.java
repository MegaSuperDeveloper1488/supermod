package com.example.grinner;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class GrinnerEntity extends Monster {
    public static final int STAND = 0, ROAR = 1, DROP = 2, CHASE = 3, ATTACK = 4, RISE = 5;
    private static final EntityDataAccessor<Integer> STATE =
            SynchedEntityData.defineId(GrinnerEntity.class, EntityDataSerializers.INT);

    private int stateTicks, lostTicks, cooldown, chaseSoundTicks;

    // только для клиента: нужно для плавных переходов между анимациями
    public int previousState = STAND, stateStart, previousStateStart;
    private int clientState = STAND;

    public GrinnerEntity(EntityType<? extends GrinnerEntity> type, Level level) {
        super(type, level);
        this.xpReward = 30;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 80)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 12)      // 3 удара по железной броне (средняя сложность)
                .add(Attributes.FOLLOW_RANGE, 32)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    public static boolean canSpawn(EntityType<GrinnerEntity> type, ServerLevelAccessor level,
                                   MobSpawnType reason, BlockPos pos, RandomSource random) {
        if (!Monster.checkMonsterSpawnRules(type, level, reason, pos, random)) return false;
        if (reason != MobSpawnType.NATURAL) return true;
        return pos.getY() < 50 && !level.canSeeSky(pos) && random.nextInt(3) == 0
                && level.getLevel().getEntitiesOfClass(GrinnerEntity.class, new AABB(pos).inflate(64)).isEmpty();
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7) {
            @Override
            public boolean canUse() {
                return getTarget() == null && (getState() == STAND || getState() == CHASE) && super.canUse();
            }
        });
        goalSelector.addGoal(6, new RandomLookAroundGoal(this) {
            @Override
            public boolean canUse() {
                return getState() == STAND && super.canUse();
            }
        });
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 0, true, false, null));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STATE, STAND);
    }

    public int getState() {
        return entityData.get(STATE);
    }

    private void setState(int state) {
        entityData.set(STATE, state);
        stateTicks = 0;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (STATE.equals(key)) {
            if (level().isClientSide) {
                previousState = clientState;
                clientState = getState();
                previousStateStart = stateStart;
                stateStart = tickCount;
            }
            refreshDimensions();
        }
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        int s = getState();
        if (s == DROP || s == CHASE || s == ATTACK || s == RISE) {
            return EntityDimensions.scalable(0.8F, 1.4F).withEyeHeight(1.2F);
        }
        return EntityDimensions.scalable(0.8F, 2.95F).withEyeHeight(2.7F);
    }

    private boolean canStand() {
        double r = 0.4;
        return level().noCollision(this, new AABB(getX() - r, getY() + 0.01, getZ() - r,
                getX() + r, getY() + 2.95, getZ() + r));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        stateTicks++;
        if (cooldown > 0) cooldown--;

        LivingEntity target = getTarget();
        if (target != null && (!target.isAlive() || !canAttack(target))) {
            setTarget(null);
            target = null;
        }

        int state = getState();
        if (state == CHASE || state == ATTACK) {
            if (--chaseSoundTicks <= 0 && target != null) {
                playSound(GrinnerMod.CHASE.get(), 2.0F, 0.95F + random.nextFloat() * 0.1F);
                chaseSoundTicks = 72;
            }
        }

        switch (state) {
            case STAND -> {
                if (target != null) {
                    setState(ROAR);
                    playSound(GrinnerMod.ROAR.get(), 3.5F, 1.0F);
                } else if (!canStand()) {
                    setState(CHASE); // тесное место: остаётся на четвереньках
                }
            }
            case ROAR -> {
                getNavigation().stop();
                if (target != null) getLookControl().setLookAt(target, 30, 30);
                if (stateTicks >= 60) setState(DROP);
            }
            case DROP -> {
                getNavigation().stop();
                if (stateTicks >= 14) {
                    lostTicks = 0;
                    chaseSoundTicks = 0;
                    setState(CHASE);
                }
            }
            case CHASE -> {
                if (target == null) {
                    if (++lostTicks > 80 && canStand()) {
                        getNavigation().stop();
                        setState(RISE);
                    }
                    return;
                }
                lostTicks = 0;
                follow(target);
                if (cooldown == 0 && inReach(target, 2.4)) {
                    cooldown = 24;
                    setState(ATTACK);
                }
            }
            case ATTACK -> {
                if (target != null) {
                    follow(target);
                    if (stateTicks == 6 && inReach(target, 2.8)) doHurtTarget(target);
                }
                if (stateTicks >= 14) setState(CHASE);
            }
            case RISE -> {
                getNavigation().stop();
                if (stateTicks >= 20) setState(STAND);
            }
        }
    }

    private void follow(LivingEntity target) {
        getLookControl().setLookAt(target, 60, 60);
        getNavigation().moveTo(target, 1.45);
    }

    private boolean inReach(LivingEntity target, double range) {
        return distanceTo(target) <= range && hasLineOfSight(target);
    }

    @Override
    public boolean doHurtTarget(Entity entity) {
        boolean hit = super.doHurtTarget(entity);
        if (hit && entity instanceof LivingEntity living) {
            // эффекты без урона, чтобы убивало ровно с трёх ударов
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), this);
            living.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 120, 0), this);
            living.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 140, 0), this);
            living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0), this);
        }
        return hit;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(2.0, 0.6, 2.0);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return getState() == STAND ? GrinnerMod.AMBIENT.get() : null;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 100;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return GrinnerMod.HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return GrinnerMod.DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return 1.3F;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(SoundEvents.SLIME_SQUISH_SMALL, 0.35F, 0.6F + random.nextFloat() * 0.2F);
    }
}
