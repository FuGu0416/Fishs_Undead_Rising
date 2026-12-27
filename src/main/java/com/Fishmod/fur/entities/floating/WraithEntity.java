package com.Fishmod.fur.entities.floating;

import javax.annotation.Nullable;

import com.Fishmod.fur.config.FURConfig;
import com.Fishmod.fur.entities.ICharging;
import com.Fishmod.fur.entities.ai.EntityChargeAttackGoal;
import com.Fishmod.fur.init.FUREffectRegistry;
import com.Fishmod.fur.init.FURSoundRegistry;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class WraithEntity extends FloatingMobEntity implements GeoEntity {
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	
    private static final RawAnimation IDLE = RawAnimation.begin().thenPlay("wraith.model.idle");
    private static final RawAnimation FLOAT = RawAnimation.begin().thenPlay("wraith.model.floating");
    private static final RawAnimation ATTACK = RawAnimation.begin().thenPlay("wraith.model.attacking");
    private static final RawAnimation CAST = RawAnimation.begin().thenPlay("wraith.model.casting");
    
	private static final EntityDataAccessor<Boolean> ISFADING = SynchedEntityData.defineId(WraithEntity.class, EntityDataSerializers.BOOLEAN);
	/** Cosmetic model variant rolled once at spawn (see {@link #finalizeSpawn}) — 0/1 50/50, no stat/AI difference. */
	private static final EntityDataAccessor<Integer> SKIN_TYPE = SynchedEntityData.defineId(WraithEntity.class, EntityDataSerializers.INT);
	public static final int SPELL_WARMUP_TIMER = 50;
	public static final int SPELL_TIMER = 30;
    private float fadeProgress = SPELL_WARMUP_TIMER;
    
	public WraithEntity(EntityType<? extends WraithEntity> entityType, Level worldIn) {
		super(entityType, worldIn);
	}
	
    @Override
    protected void registerGoals() {
    	super.registerGoals();      
    	this.goalSelector.addGoal(2, new WraithEntity.AIUseSpell());
		this.goalSelector.addGoal(3, new EntityChargeAttackGoal(this));
    }
    
    @Override
    protected void applyEntityAI() {
    	this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    	this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }
    
    @Override
    protected void defineSynchedData() {
    	super.defineSynchedData();
        this.getEntityData().define(ISFADING, false);
        this.getEntityData().define(SKIN_TYPE, Integer.valueOf(0));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
    	super.readAdditionalSaveData(compound);
    	this.setSkin(compound.getInt("Variant"));
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
    	super.addAdditionalSaveData(compound);
    	compound.putInt("Variant", this.getSkin());
    }
    
    @Nullable
    @Override
    protected SimpleParticleType ParticleType() {
    	return ParticleTypes.SOUL_FIRE_FLAME;
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMobAttributes()
        		.add(Attributes.MOVEMENT_SPEED, 0.25D)
        		.add(Attributes.FOLLOW_RANGE, 32.0D)
        		.add(Attributes.MAX_HEALTH, 20.0D)
        		.add(Attributes.ATTACK_DAMAGE, 5.0D);
    }
    
    public boolean isFading() {
        return this.entityData.get(ISFADING);
    }

    public void setFading(boolean bool) {
        this.entityData.set(ISFADING, bool);
    }

    public int getSkin() {
        return this.entityData.get(SKIN_TYPE).intValue();
    }

    public void setSkin(int skinType) {
        this.entityData.set(SKIN_TYPE, Integer.valueOf(skinType));
    }

    public float getFadeIn(float ageInTicks) {
        return Math.max(0.0F, (fadeProgress / SPELL_WARMUP_TIMER));
    }
    
    @Override
    public void tick() {
        super.tick();

        if (this.isFading() && fadeProgress > 0) {
        	fadeProgress--;
        }
        
        if (!this.isFading() && fadeProgress < SPELL_WARMUP_TIMER) {
        	fadeProgress++;
        }
    }
    
    /**
     * Called only once on an entity when first time spawned, via egg, mob spawner, natural spawning etc, but not called
     * when entity is reloaded from nbt. Mainly used for initializing attributes and inventory
     */
    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor worldIn, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(FURConfig.Wraith_Health.get());
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(FURConfig.Wraith_Attack.get());
    	this.setHealth(this.getMaxHealth());
    	this.setSkin(this.getRandom().nextInt(2));

    	return super.finalizeSpawn(worldIn, difficulty, spawnType, livingdata, tag);
    }
    
    /**
     * Handler for {@link World#setEntityState}
     */
    @OnlyIn(Dist.CLIENT)
    public void handleEntityEvent(byte id) {
        if (id == 10) {
        	this.triggerAnim("trigger_controller", "cast");
        	this.spellTicks = SPELL_TIMER;
        } else if (id == 4) {
        	this.triggerAnim("trigger_controller", "attack");
        } else {
            super.handleEntityEvent(id);
        }
    }
    
    public class AIUseSpell extends Goal {
        /** How long to wait before looking for a host again after finding none. */
        private static final int RETRY_INTERVAL = 40;

        protected int spellCooldown;
        /** Give up on reaching the host at this tick. */
        private int castDeadline;
        /** Longest a possession attempt may take. */
        private static final int CAST_TIMEOUT = 100;
        protected LivingEntity target;
        
        /**
         * Returns whether the EntityAIBase should begin execution.
         */
        public boolean canUse() {
            if (WraithEntity.this.isSpellcasting() || WraithEntity.this.isOnFire()
            		|| WraithEntity.this.tickCount < this.spellCooldown
            		|| WraithEntity.this.getHealth() >= WraithEntity.this.getMaxHealth() * 0.5F) {
                return false;
            }

            this.target = this.findHost();
            if (this.target == null) {
            	this.spellCooldown = WraithEntity.this.tickCount + RETRY_INTERVAL;
            }

            return this.target != null;
        }

        @Nullable
        private LivingEntity findHost() {
            for (Monster monster : WraithEntity.this.level().getEntitiesOfClass(Monster.class, WraithEntity.this.getBoundingBox().inflate(8.0D))) {
                if (!(monster instanceof ICharging) && monster.isAlive() && !monster.hasEffect(FUREffectRegistry.POSSESSED.get())) {
                	return monster;
                }
            }

            return null;
        }

        /**
         * Returns whether an in-progress EntityAIBase should continue executing
         */
        public boolean canContinueToUse() {
            return this.target != null && this.target.isAlive() && WraithEntity.this.tickCount < this.castDeadline;
        }

        /**
         * Execute a one shot task or start executing a continuous task
         */
        public void start() {
            this.spellCooldown = WraithEntity.this.tickCount + this.getCastingInterval();
            this.castDeadline = WraithEntity.this.tickCount + CAST_TIMEOUT;
            WraithEntity.this.spellTicks = this.getCastingTime();
            WraithEntity.this.level().broadcastEntityEvent(WraithEntity.this, (byte)10);
            // Dissolves on the way to the host; stop() brings it back if the host dies or gets away.
            WraithEntity.this.setFading(true);
        }

        public void stop() {
            this.target = null;
            WraithEntity.this.setFading(false);
        }
/**
         * Keep ticking a continuous task that has already been started
         */
        public void tick() {
        	if (this.target == null) return;

        	Vec3 aim = this.target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
        	WraithEntity.this.getMoveControl().setWantedPosition(aim.x(), aim.y(), aim.z(), 1.0D);

            if (WraithEntity.this.distanceTo(this.target) < 2.0D) {
                WraithEntity.this.playSound(WraithEntity.this.getSpellSound(), 4.0F, 1.2F);
                this.castSpell();                        
            }
        }

        protected void castSpell() {
        	if (this.target != null) {
    			this.target.addEffect(new MobEffectInstance(FUREffectRegistry.POSSESSED.get(), 10 * 20, 2));  
    			this.target.setHealth(Math.min(this.target.getHealth() + WraithEntity.this.getHealth(), this.target.getMaxHealth()));
       		
                if (WraithEntity.this.level() instanceof ServerLevel) {
	                for (int j = 0; j < 8; ++j) {
	                	double d0 = this.target.getX() + (double)(WraithEntity.this.getRandom().nextFloat() * this.target.getBbWidth() * 2.0F) - (double)this.target.getBbWidth();
	                	double d1 = this.target.getY() + (double)(WraithEntity.this.getRandom().nextFloat() * this.target.getBbHeight());
	                	double d2 = this.target.getZ() + (double)(WraithEntity.this.getRandom().nextFloat() * this.target.getBbWidth() * 2.0F) - (double)this.target.getBbWidth();
	                	((ServerLevel) WraithEntity.this.level()).sendParticles(ParticleTypes.SOUL, d0, d1, d2, 15, 0.0D, 0.0D, 0.0D, 0.0D);
	                }
                }
                
                WraithEntity.this.remove(Entity.RemovalReason.KILLED);
        	}
        	
        }

        protected int getCastingTime() {
            return SPELL_TIMER;
        }

        protected int getCastingInterval() {
            return 320;
        }

        
    }
    
    @Override
    protected SoundEvent getAmbientSound() {
        return this.getSkin() == 1 ? FURSoundRegistry.WRAITH_AMBIENT_VARIANT1.get() : FURSoundRegistry.WRAITH_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        // Same for both variants by design - only the ambient/attack voice differs.
        return FURSoundRegistry.BANSHEE_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        // Same for both variants by design - only the ambient/attack voice differs.
        return FURSoundRegistry.WRAITH_DEATH.get();
    }

    protected SoundEvent getSpellSound() {
        return this.getSkin() == 1 ? FURSoundRegistry.WRAITH_ATTACK_VARIANT1.get() : FURSoundRegistry.WRAITH_ATTACK.get();
    }

    /** skin 1's voice is pitched down to read as deeper/more ghostly; no change for the original. */
    @Override
    public float getVoicePitch() {
        if (this.getSkin() == 1) {
            return 0.55F + (this.random.nextFloat() - this.random.nextFloat()) * 0.05F;
        }

        return super.getVoicePitch();
    }
    
    /**
     * Get this Entity's EnumCreatureAttribute
     */
    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    private <E extends GeoAnimatable> PlayState predicate(AnimationState<E> state) {
    	if (state.isMoving() || !this.getNavigation().isDone()) {
            state.getController().setAnimation(FLOAT);
        } else {
            state.getController().setAnimation(IDLE);
        }
        
        return PlayState.CONTINUE;
    }
    
	@Override
	public void registerControllers(ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, "controller", 5, this::predicate));
		controllers.add(new AnimationController<>(this, "trigger_controller", 5, state -> PlayState.STOP).triggerableAnim("attack", ATTACK).triggerableAnim("cast", CAST));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}
}
