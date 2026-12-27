package com.Fishmod.fur.entities;

import java.util.EnumSet;
import javax.annotation.Nullable;

import com.Fishmod.fur.config.FURConfig;
import com.Fishmod.fur.core.SpawnUtil;
import com.Fishmod.fur.data.providers.FURBiomeTagsProvider;
import com.Fishmod.fur.entities.ai.FURMeleeAttackGoal;
import com.Fishmod.fur.entities.tameable.unburied.UnburiedEntity;
import com.Fishmod.fur.init.FUREntityRegistry;
import com.Fishmod.fur.init.FURItemRegistry;
import com.Fishmod.fur.init.FURSoundRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FleeSunGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveThroughVillageGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class UndertakerEntity extends Monster implements GeoEntity {
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	
    private static final RawAnimation IDLE = RawAnimation.begin().thenPlay("undertaker.model.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenPlay("undertaker.model.walk");
    private static final RawAnimation ATTACK = RawAnimation.begin().thenPlay("undertaker.model.attack");
    private static final RawAnimation CAST = RawAnimation.begin().thenPlay("undertaker.model.summon");
    
	public static final int ATTACK_TIMER = 40;
	public static final int SPELL_TIMER = 40;
	/**
	 * How long after freshly acquiring a target (from no target -> a target) Undertaker must fight with
	 * melee alone before {@link AIUseSpell} is allowed to trigger its first cast. Without this, {@code
	 * spellCooldown} defaults to 0 and the very first target lock instantly wins the goal-priority race
	 * against {@link AttackGoal}, freezing Undertaker into a 2s cast animation - and its own attack swing
	 * needs another 1.5s to land after that - before it can deal any damage at all, often losing it fights
	 * against far weaker mobs that get several free hits in during that opening window. See {@link #setTarget}.
	 */
	public static final int OPENING_MELEE_GRACE_TICKS = 60;
	protected int spellTicks;
	/** tickCount at which the current target was freshly acquired (no target -> a target); see {@link #setTarget}. */
	private int combatStartTick = -1;

	public UndertakerEntity(EntityType<? extends UndertakerEntity> entityType, Level worldIn) {
		super(entityType, worldIn);
		this.xpReward = 10;
	}

	/**
	 * Marks when combat freshly starts (no target -> a target) so {@link AIUseSpell} can hold off its
	 * first cast for {@link #OPENING_MELEE_GRACE_TICKS} - see that field's javadoc for why.
	 */
	@Override
	public void setTarget(@Nullable LivingEntity target) {
		if (target != null && this.getTarget() == null) {
			this.combatStartTick = this.tickCount;
		}
		super.setTarget(target);
	}
	
    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new AICastingApell());
        this.goalSelector.addGoal(2, new UndertakerEntity.AIUseSpell());
        this.goalSelector.addGoal(3, new UndertakerEntity.AttackGoal(this));  
        if (!FURConfig.SunScreen_Mode.get())this.goalSelector.addGoal(4, new FleeSunGoal(this, 1.0D));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.applyEntityAI();
    }

    protected void applyEntityAI() {
    	this.goalSelector.addGoal(6, new MoveThroughVillageGoal(this, 1.0D, true, 4, () -> false));
    	this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    	this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMobAttributes()
        		.add(Attributes.MOVEMENT_SPEED, 0.21D)
        		.add(Attributes.FOLLOW_RANGE, 16.0D)
        		.add(Attributes.MAX_HEALTH, 40.0D)
        		.add(Attributes.ATTACK_DAMAGE, 6.0D)
        		.add(Attributes.ARMOR, 3.0D)
        		.add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }
    
    public static boolean checkUndertakerSpawnRules(EntityType<? extends UndertakerEntity> entityType, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return Monster.checkMonsterSpawnRules(entityType, level, spawnType, pos, random);
    }
    
    /**
     * Will return how many at most can spawn in a chunk at once.
     */
    @Override
    public int getMaxSpawnClusterSize() {
       return 1;
    }
    
    public boolean isSpellcasting() {
    	return this.spellTicks > 0;
    }
    
    public int getSpellTicks() {
        return this.spellTicks;
    }
    
    @Override
    public double getMyRidingOffset() {
        return -0.75D;
    }
    
    /**
     * Called to update the entity's position/logic.
     */
	@Override
    public void tick() {
        super.tick();
        
        if (this.spellTicks > 0) {
            --this.spellTicks;
        }
               
		if (!FURConfig.SunScreen_Mode.get() && this.isSunBurnTick()) {
			this.setSecondsOnFire(40);
		}   	   	        
    }
	
    public boolean doHurtTarget(Entity entityIn) {
    	boolean flag = super.doHurtTarget(entityIn);
    			
    	if (flag) {
    		float f = this.level().getCurrentDifficultyAt(this.blockPosition()).getEffectiveDifficulty();
    		
    		this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 1.0F);
    		
            if (this.getMainHandItem().isEmpty() && this.isOnFire() && this.random.nextFloat() < f * 0.3F) {
            	entityIn.setSecondsOnFire(2 * (int)f);
            }
    	}

        return flag;
    }
	
    /**
     * Gives armor or weapon for entity based on given DifficultyInstance
     */
    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
    	this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(FURItemRegistry.UNDERTAKER_SHOVEL.get()));
    	this.getMainHandItem().setDamageValue(this.getRandom().nextInt(this.getMainHandItem().getMaxDamage()));
    }
    
	@Override
    public float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        return dimensions.height * 0.75F;
    }
    
    /**
     * (abstract) Protected helper method to read subclass entity data from NBT.
     */
    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.spellTicks = compound.getInt("SpellTicks");
    }

    /**
     * (abstract) Protected helper method to write subclass entity data to NBT.
     */
	@Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("SpellTicks", this.spellTicks);
    }
    
    /**
     * Called only once on an entity when first time spawned, via egg, mob spawner, natural spawning etc, but not called
     * when entity is reloaded from nbt. Mainly used for initializing attributes and inventory
     */
	@Nullable
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {    	
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(FURConfig.Undertaker_Health.get());
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(FURConfig.Undertaker_Attack.get());
    	this.setHealth(this.getMaxHealth());
    	
		this.populateDefaultEquipmentSlots(this.random, difficulty);
        this.populateDefaultEquipmentEnchantments(this.random, difficulty);
               
        return super.finalizeSpawn(level, difficulty, spawnType, livingdata, tag);
    }

    /**
     * Handler for {@link World#setEntityState}
     */
	@Override
    @OnlyIn(Dist.CLIENT)
    public void handleEntityEvent(byte id) {
    	if (id == 4) {
    		this.triggerAnim("trigger_controller", "attack");
        } else if (id == 10) {
        	this.triggerAnim("trigger_controller", "cast");
        	this.spellTicks = SPELL_TIMER;
        } else {
            super.handleEntityEvent(id);
        }
    }
    
    public class AICastingApell extends Goal {
    	
        public AICastingApell() {
        	this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        /**
         * Returns whether the EntityAIBase should begin execution.
         */
        public boolean canUse() {
            return UndertakerEntity.this.getSpellTicks() > 0;
        }

        /**
         * Execute a one shot task or start executing a continuous task
         */
        public void start() {
            super.start();
            UndertakerEntity.this.getNavigation().stop();
        }

        /**
         * Reset the task's internal state. Called when this task is interrupted by another one
         */
        public void stop() {
            super.stop();
        }

        /**
         * Keep ticking a continuous task that has already been started
         */
        public void tick() {
            if (UndertakerEntity.this.getTarget() != null) {
                UndertakerEntity.this.getLookControl().setLookAt(UndertakerEntity.this.getTarget(), (float)UndertakerEntity.this.getMaxHeadYRot(), (float)UndertakerEntity.this.getMaxHeadXRot());
            }
        }
    }
    
    public class AIUseSpell extends Goal {
        protected int spellWarmup;
        protected int spellCooldown;

        /** Keeps the warmup in real ticks (goals otherwise only tick every other game tick). */
        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }


        /**
         * Returns whether the EntityAIBase should begin execution.
         */
        public boolean canUse() {
            if (!UndertakerEntity.this.getMainHandItem().getItem().equals(FURItemRegistry.UNDERTAKER_SHOVEL.get()))
            	return false;
            else if (UndertakerEntity.this.getTarget() == null)
                return false;
            else if (UndertakerEntity.this.isSpellcasting() || !UndertakerEntity.this.hasLineOfSight(UndertakerEntity.this.getTarget()))
                return false;
            else if (UndertakerEntity.this.tickCount - UndertakerEntity.this.combatStartTick < OPENING_MELEE_GRACE_TICKS)
            	return false;
            else {
                int i = UndertakerEntity.this.level().getEntitiesOfClass(UnburiedEntity.class, UndertakerEntity.this.getBoundingBox().inflate(16.0D)).size();
            	return UndertakerEntity.this.tickCount >= this.spellCooldown && i < FURConfig.Undertaker_Ability_Max.get();
            }
        }

        /**
         * Returns whether an in-progress EntityAIBase should continue executing
         */
        public boolean canContinueToUse() {
            return UndertakerEntity.this.getTarget() != null && this.spellWarmup > 0;
        }

        /**
         * Execute a one shot task or start executing a continuous task
         */
        public void start() {
            this.spellWarmup = this.getCastWarmupTime();
            UndertakerEntity.this.spellTicks = this.getCastingTime();
            this.spellCooldown = UndertakerEntity.this.tickCount + this.getCastingInterval();
            SoundEvent soundevent = this.getSpellPrepareSound();
            UndertakerEntity.this.level().broadcastEntityEvent(UndertakerEntity.this, (byte)10);
            if (soundevent != null) {
                UndertakerEntity.this.playSound(soundevent, 1.0F, 1.0F);
            }
        }

        /**
         * Keep ticking a continuous task that has already been started
         */
        public void tick() {
            --this.spellWarmup;

            if (this.spellWarmup == 0) {
                this.castSpell();
                UndertakerEntity.this.playSound(UndertakerEntity.this.getSpellSound(), 1.0F, 1.0F);
            }
        }

        protected void castSpell() {
            for (int i = 0; i < FURConfig.Undertaker_Ability_Num.get(); ++i) {
            	if (UndertakerEntity.this.level() instanceof ServerLevel server) {
	                BlockPos blockpos = UndertakerEntity.this.blockPosition().offset(-6 + UndertakerEntity.this.getRandom().nextInt(12), 0, -6 + UndertakerEntity.this.getRandom().nextInt(12));
	                UnburiedEntity entity;
	                Holder<Biome> Biome = UndertakerEntity.this.level().getBiome(UndertakerEntity.this.blockPosition());
	                
	                if (Biome.containsTag(BiomeTags.HAS_DESERT_PYRAMID)) {
	                	entity = SpawnUtil.trySpawnEntity(FUREntityRegistry.MUMMY.get(), server, blockpos);
	                } else if (Biome.containsTag(BiomeTags.SPAWNS_SNOW_FOXES)) {
	                	entity = SpawnUtil.trySpawnEntity(FUREntityRegistry.FRIGID.get(), server, blockpos);
	                } else if (Biome.containsTag(FURBiomeTagsProvider.HAS_MYCOSIS)) {
	                	entity = SpawnUtil.trySpawnEntity(FUREntityRegistry.MYCOSIS.get(), server, blockpos);
	                } else {
	                	entity = SpawnUtil.trySpawnEntity(FUREntityRegistry.UNBURIED.get(), server, blockpos);
	                }
	
	                if (entity != null) {
		                entity.setOwnerUUID(UndertakerEntity.this.getUUID());
		                entity.setPendingBirth();
		                
		                if (UndertakerEntity.this.getTarget() != null) {
		                	entity.setTarget(UndertakerEntity.this.getTarget());
		                }
	                }
            	}                          
            }
        }

        protected int getCastWarmupTime() {
            return 20;
        }

        protected int getCastingTime() {
            return SPELL_TIMER;
        }

        protected int getCastingInterval() {
            return FURConfig.Undertaker_Ability_Cooldown.get() * 20;
        }

        @Nullable
        protected SoundEvent getSpellPrepareSound() {
            return SoundEvents.EVOKER_PREPARE_ATTACK;
        }
    }
    
    @Override
    protected SoundEvent getAmbientSound() {
        return FURSoundRegistry.UNDERTAKER_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return FURSoundRegistry.UNDERTAKER_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return FURSoundRegistry.UNDERTAKER_DEATH.get();
    }
    
    protected SoundEvent getSpellSound() {
        return SoundEvents.EVOKER_CAST_SPELL;
    }

	@Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    	this.playSound(SoundEvents.ZOMBIE_STEP, 0.15F, 1.0F);
	}

    /**
     * Get this Entity's CreatureAttribute
     */
    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }
    
    /**
     * Entity won't drop items or experience points if this returns false
     */
    @Override
    protected boolean shouldDropLoot() {
       return !this.isOnFire() || this.lastHurtByPlayer != null;
    }
    
    static class AttackGoal extends FURMeleeAttackGoal {
        public AttackGoal(PathfinderMob mob) {
           super(mob, 1.25D, false, 32);
        }

    	protected int atkTimerMax() {
    		return ATTACK_TIMER;
    	}
    	
    	protected int atkTimerHit() {
    		return 10;
    	}
    	
    	protected byte atkTimerEvent() {
    		return (byte) 4;
    	}
	}
    
    private <E extends GeoAnimatable> PlayState predicate(AnimationState<E> state) {
    	if ((state.isMoving() || !this.getNavigation().isDone()) && !this.isInWater()) {
            state.getController().setAnimation(WALK);
        } else {
            state.getController().setAnimation(IDLE);
        }
        
        return PlayState.CONTINUE;
    }

	@Override
	public void registerControllers(ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, "controller", 5, this::predicate));
		controllers.add(new AnimationController<>(this, "trigger_controller", 5, state -> PlayState.STOP)
				.triggerableAnim("attack", ATTACK)
				.triggerableAnim("cast", CAST));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}
}
