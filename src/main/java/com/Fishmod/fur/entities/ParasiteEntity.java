package com.Fishmod.fur.entities;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import javax.annotation.Nullable;

import com.Fishmod.fur.config.FURConfig;
import com.Fishmod.fur.core.SpawnUtil;
import com.Fishmod.fur.data.providers.FUREntityTypeTagsProvider;
import com.Fishmod.fur.entities.tameable.CocoonEntity;
import com.Fishmod.fur.init.FUREffectRegistry;
import com.Fishmod.fur.init.FUREntityRegistry;
import com.Fishmod.fur.init.FURItemRegistry;
import com.Fishmod.fur.init.FURSoundRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.players.OldUsersConverter;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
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
import net.minecraft.world.damagesource.DamageSource;

public class ParasiteEntity extends Spider implements GeoEntity {
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	
    private static final RawAnimation IDLE = RawAnimation.begin().thenPlay("parasite.model.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenPlay("parasite.model.walking");
    private static final RawAnimation LEECH = RawAnimation.begin().thenPlay("parasite.model.leeching");
    private static final RawAnimation ATTACK = RawAnimation.begin().thenPlay("parasite.model.attacking_blend");
    
	private static final EntityDataAccessor<Integer> SKIN_TYPE = SynchedEntityData.defineId(ParasiteEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Direction> ATTACHED_BLK = SynchedEntityData.defineId(ParasiteEntity.class, EntityDataSerializers.DIRECTION);
	protected static final EntityDataAccessor<Byte> DATA_FLAGS_ID = SynchedEntityData.defineId(ParasiteEntity.class, EntityDataSerializers.BYTE);
	protected static final EntityDataAccessor<Optional<UUID>> DATA_OWNERUUID_ID = SynchedEntityData.defineId(ParasiteEntity.class, EntityDataSerializers.OPTIONAL_UUID);
	private static final Direction[] DIRECTIONS = new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
	/** How long (ticks) a resolved wall direction is held when a tick momentarily fails to find a face, so the model doesn't snap upright mid-climb. */
	private static final int WALL_STICKY_TICKS = 6;
	private Direction lastWallDir = Direction.DOWN;
	private int wallStickyTicks = 0;
	/** Brief grace after spawning so a parasite doesn't latch onto a host the instant it appears. */
	private static final int SPAWN_ATTACH_GRACE = 20;
	private int attachCooldown = SPAWN_ATTACH_GRACE;
	public int lifespawn;
	
	public ParasiteEntity(EntityType<? extends ParasiteEntity> entityType, Level worldIn) {
        super(entityType, worldIn);
        this.lifespawn = FURConfig.Parasite_Lifespan.get() * 20; // Can live for 16s only, poor little one :(
        this.xpReward = 1;
    }
	
	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new FloatGoal(this));
		this.goalSelector.addGoal(3, new LeapAtTargetGoal(this, 0.4F));
		this.goalSelector.addGoal(4, new ParasiteEntity.AttackGoal(this));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.applyEntityAI();
    }
	
    protected void applyEntityAI() {
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 0, true, true, (target) -> {
            	return !target.isPassenger() && !this.isTame();
        	}));
    	this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 0, true, true, (target) -> {
    		return ((LivingEntity)target).attackable() && target.getType().is(FUREntityTypeTagsProvider.PARASITE_TARGETS) && !this.isTame();
    	}));	
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMobAttributes()
        		.add(Attributes.MOVEMENT_SPEED, 0.2D)
        		.add(Attributes.FOLLOW_RANGE, 8.0D)
        		.add(Attributes.MAX_HEALTH, 6.0D)
        		.add(Attributes.ATTACK_DAMAGE, 1.0D);
    }
    
    @Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(SKIN_TYPE, 0);
		this.entityData.define(ATTACHED_BLK, Direction.DOWN);
		this.entityData.define(DATA_FLAGS_ID, (byte)0);
		this.entityData.define(DATA_OWNERUUID_ID, Optional.empty());
	}
    
	@Override
    protected boolean shouldDespawnInPeaceful() {
	    return !this.isTame();
    } 
	
	@Override
	public boolean removeWhenFarAway(double distance) {
		return !this.isTame();
	}
	
	@Override
	public boolean requiresCustomPersistence() {
		return (this.isTame() && this.getOwner() instanceof Player) || super.requiresCustomPersistence();
	}
    
    @Override
	public boolean canBeLeashed(Player player) {
    	return !this.isLeashed() && this.isTame();
	}
    
    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        if (effect.getEffect() == FUREffectRegistry.INFESTED.get()) {
        	return false;
        }
        
        return super.canBeAffected(effect);
	}
	
    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(FURConfig.Parasite_Health.get());
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(FURConfig.Parasite_Attack.get());
    	this.setHealth(this.getMaxHealth());    	
    	this.setSkin(this.random.nextInt(4));
    	
    	return super.finalizeSpawn(level, difficulty, spawnType, livingdata, tag);
    }
	
    @Override
    public void tick() {
        if (this.attachCooldown > 0) {
            this.attachCooldown--;
        }
        if (this.level() instanceof ServerLevel server && this.isAlive()) {
            this.handleLifespanAndEvolution(server);
        }
        this.handleRidingEffects();
        this.updateAttachedBlockDirection();
        super.tick();
    }

    private void handleLifespanAndEvolution(ServerLevel server) {
        if (this.lifespawn > 0) {
            if (this.getVehicle() == null) {
                this.lifespawn--;
            }
            return;
        }
        int skin = this.getSkin();
        boolean summoned = this.isSummoned();
        if (!summoned && skin == 2 && (this.random.nextInt(100) < FURConfig.pEvolveRate_Vespa.get() || this.isTame())) {
        	this.tryEvolveToCocoon(server, skin);
        } else if (!summoned && skin == 3 && this.isTame()) {
        	this.tryEvolveToCocoon(server, skin);
        } else {
            this.kill();
        }
    }

    private void tryEvolveToCocoon(ServerLevel server, int skinType) {
        double range = this.getAttributeValue(Attributes.FOLLOW_RANGE);
        List<Player> players = this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(range));

        if (!players.isEmpty() || this.isTame()) {
            EntityType<CocoonEntity> cocoonType = skinType == 2 ? FUREntityRegistry.COCOON.get() : FUREntityRegistry.BEELZEBUBPUPA.get();
            CocoonEntity pupa = SpawnUtil.spawnEntityNearOrAt(cocoonType, server, this.blockPosition());

            if (pupa == null) {
                this.lifespawn = 5 * 20; // try again later
                return;
            }

            pupa.setSkin(0);
            pupa.setCustomName(this.getCustomName());
            pupa.inheritOwner(this.getOwnerUUID());
            pupa.playSound(FURSoundRegistry.PARASITE_WEAVE.get(), 1.0F, 1.0F);
            this.discard();
        } else {
            this.kill();
        }
    }

    private void handleRidingEffects() {
        if (this.getVehicle() instanceof LivingEntity mount && !this.level().isClientSide()) {
            if (mount instanceof Player player && player.isCrouching()) {
                this.stopRiding();
            } else if (mount.isAlive() && mount.isOnFire()) {
                this.setRemainingFireTicks(20);
                this.stopRiding();
            } else if (mount.isAlive() && this.tickCount % 20 == 0) {
                this.doHurtTarget(mount);
            }
        }
    }

    private void updateAttachedBlockDirection() {
        if (this.level().isClientSide()) {
            return;
        }

        Direction result;
        if (this.onGround() || this.isInWaterOrBubble() || this.isInLava()) {
            result = Direction.DOWN;
            this.wallStickyTicks = 0;
        } else if (this.verticalCollision) {
            result = Direction.UP;
            this.wallStickyTicks = 0;
        } else {
            Direction found = findClosestAttachableDirection();
            if (found.getAxis().isHorizontal()) {
                // Latched onto a wall this tick — remember it and refresh the sticky window.
                this.lastWallDir = found;
                this.wallStickyTicks = WALL_STICKY_TICKS;
                result = found;
            } else if (this.wallStickyTicks > 0 && this.horizontalCollision) {
                // No face resolved this tick but we're still pressed against something while climbing;
                // keep hugging the last wall for a few ticks so the model doesn't flicker upright (DOWN).
                this.wallStickyTicks--;
                result = this.lastWallDir;
            } else {
                if (this.wallStickyTicks > 0) {
                    this.wallStickyTicks--;
                }
                result = found;
            }
        }

        this.entityData.set(ATTACHED_BLK, result);
    }

    private Direction findClosestAttachableDirection() {
        Direction closestDirection = Direction.DOWN;
        double closestDistanceSq = Double.MAX_VALUE;
        BlockPos antPos = this.blockPosition();
        Vec3 myPos = this.position();

        for (Direction dir : DIRECTIONS) {
            BlockPos offsetPos = antPos.relative(dir);
            double distanceSq = myPos.distanceToSqr(Vec3.atCenterOf(offsetPos));

            if (distanceSq < closestDistanceSq && this.level().loadedAndEntityCanStandOnFace(offsetPos, this, dir.getOpposite())) {
                closestDistanceSq = distanceSq;
                closestDirection = dir;
            }
        }

        return closestDirection;
    }
	
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);

        if (itemstack.isEmpty() && !this.isTame() && player.isCrouching() && FURConfig.Parasite_Pickup.get()) {
            ItemStack stack1 = new ItemStack(FURItemRegistry.PARASITE_RAW.get());
            stack1.getOrCreateTag().putInt("variant", this.getSkin());
            
        	player.playSound(SoundEvents.ITEM_PICKUP, 1.0F, 1.0F);
          
        	if (!player.getInventory().add(stack1)) {
                player.spawnAtLocation(stack1);
            }
        	
        	this.discard();
        	
        	return InteractionResult.SUCCESS;
        }

        return super.mobInteract(player, hand);
    }
	
	@Override
	public double getMyRidingOffset() {
		if (this.isPassenger()) {
			Entity vehicle = this.getVehicle();
			if ((vehicle instanceof Player || vehicle instanceof Zombie || vehicle instanceof AbstractVillager || vehicle instanceof AbstractIllager || vehicle instanceof AbstractSkeleton) && !((LivingEntity) vehicle).isBaby()) {
				return vehicle.getBbHeight() / 2 - 0.85F;
			} else {
				return vehicle.getBbHeight() * 0.65D - 1.0D;
			}
		} else {
			return super.getMyRidingOffset();
		}
	}
	
	@Override
	public boolean doHurtTarget(Entity entity) {
		this.level().broadcastEntityEvent(this, (byte)4);
		
		if (super.doHurtTarget(entity)) {
			if (entity instanceof LivingEntity le) {
				if (this.getSkin() == 2) {
					le.addEffect(new MobEffectInstance(MobEffects.POISON, 4*20, 0));
				}
			}
			return true;
		}
		
		return false;
	}
	
	@Override
    public void push(Entity entityIn) {		
		super.push(entityIn);
		
		if (this.attachCooldown <= 0 && FURConfig.Parasite_Attach.get() && entityIn instanceof LivingEntity && !(entityIn instanceof Player) && entityIn.getType().is(FUREntityTypeTagsProvider.PARASITE_TARGETS) && !this.isPassenger()) {
    		this.startRiding(entityIn);
        }
    }
	
	@Override
	public void playerTouch(Player playerIn) {
		super.playerTouch(playerIn);
		if (this.attachCooldown <= 0 && !playerIn.isCreative() && !playerIn.isCrouching() && FURConfig.Parasite_Attach.get() && !this.isPassenger()) {
    		this.startRiding(playerIn);
        }
	}
	
    public Direction getAttachedBlock() {
        return this.getEntityData().get(ATTACHED_BLK);
    }
	
    public int getSkin() {
        return this.getEntityData().get(SKIN_TYPE).intValue();
    }

    public void setSkin(int skinType) {
        this.getEntityData().set(SKIN_TYPE, Integer.valueOf(skinType));
    }
    
    public boolean isSummoned() {
    	return (this.entityData.get(DATA_FLAGS_ID) & 1) != 0;
    }

    public void setSummoned(boolean i) {
		byte b0 = this.entityData.get(DATA_FLAGS_ID);
		if (i) {
			this.entityData.set(DATA_FLAGS_ID, (byte)(b0 | 1));
		} else {
			this.entityData.set(DATA_FLAGS_ID, (byte)(b0 & -2));
		}        
    }

	public boolean isTame() {
		return (this.entityData.get(DATA_FLAGS_ID) & 4) != 0;
	}

	public void setTame(boolean i) {
		byte b0 = this.entityData.get(DATA_FLAGS_ID);
		if (i) {
			this.entityData.set(DATA_FLAGS_ID, (byte)(b0 | 4));
		} else {
			this.entityData.set(DATA_FLAGS_ID, (byte)(b0 & -5));
		}
	}
	
	public void tame(Player player) {
		this.setTame(true);
		this.setOwnerUUID(player.getUUID());
	}

	@Nullable
	public UUID getOwnerUUID() {
		return this.entityData.get(DATA_OWNERUUID_ID).orElse((UUID)null);
	}

	public void setOwnerUUID(@Nullable UUID uuid) {
		this.entityData.set(DATA_OWNERUUID_ID, Optional.ofNullable(uuid));
	}
	
	@Nullable
	public LivingEntity getOwner() {
		try {
			UUID uuid = this.getOwnerUUID();
			return uuid == null ? null : this.level().getPlayerByUUID(uuid);
		} catch (IllegalArgumentException illegalargumentexception) {
			return null;
		}
	}
	   
    /**
     * (abstract) Protected helper method to read subclass entity data from NBT.
     */
    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        UUID uuid;
        
        this.setSkin(compound.getInt("Variant"));
        this.setSummoned(compound.getBoolean("Summoned"));
        if (compound.contains("Lifespan", 99)) {
        	this.lifespawn = compound.getInt("Lifespan");
        }
        
        if (compound.hasUUID("Owner")) {
           uuid = compound.getUUID("Owner");
        } else {
           String s = compound.getString("Owner");
           uuid = OldUsersConverter.convertMobOwnerIfNecessary(this.getServer(), s);
        }

        if (uuid != null) {
           try {
              this.setOwnerUUID(uuid);
              this.setTame(true);
           } catch (Throwable throwable) {
              this.setTame(false);
           }
        }

    }

    /**
     * (abstract) Protected helper method to write subclass entity data to NBT.
     */
	@Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("Variant", getSkin());
        compound.putBoolean("Summoned", this.isSummoned());
        compound.putInt("Lifespan", this.lifespawn);
        
        UUID ownerUUID = this.getOwnerUUID();
        if (ownerUUID != null) {
        	compound.putUUID("Owner", ownerUUID);
        }
    }
    
	@Override
    public float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        return 0.1F;
    }
	
	@Override
	public boolean dampensVibrations() {
		return true;
	}
	
	@Override
    protected SoundEvent getAmbientSound() {
        return FURSoundRegistry.PARASITE_AMBIENT.get();
    }
	
	@Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return FURSoundRegistry.PARASITE_HURT.get();
    }

	@Override
    protected SoundEvent getDeathSound() {
        return FURSoundRegistry.PARASITE_DEATH.get();
    }
	
	@Override
    protected void playStepSound(BlockPos pos, BlockState state) {
		this.playSound(SoundEvents.SILVERFISH_STEP, 0.15F, 1.0F);
	}	
    
    @Override
	public boolean shouldDropExperience() {
        return !this.isSummoned();
	}

    @Override
	protected boolean shouldDropLoot() {
        return !this.isSummoned() && this.lifespawn > 0;
	}
    
    /**
     * Handler for {@link World#setEntityState}
     */
	@Override
    @OnlyIn(Dist.CLIENT)
    public void handleEntityEvent(byte id) {
    	if (id == 4) {
    		this.triggerAnim("trigger_controller", "attack");
        } else {
            super.handleEntityEvent(id);
        }
    }
    
    static class AttackGoal extends MeleeAttackGoal {
        public AttackGoal(ParasiteEntity mob) {
           super(mob, 1.0D, true);
        }

        public boolean canUse() {
           return super.canUse() && !this.mob.isPassenger();
        }

        public boolean canContinueToUse() {
           float f = this.mob.getLightLevelDependentMagicValue();
           if (f >= 0.5F && this.mob.getRandom().nextInt(100) == 0) {
              this.mob.setTarget((LivingEntity)null);
              return false;
           } else {
              return super.canContinueToUse();
           }
        }

        protected double getAttackReachSqr(LivingEntity target) {
           return (double)(0.1F + target.getBbWidth());
        }
     }

    private <E extends GeoAnimatable> PlayState predicate(AnimationState<E> state) {
    	if (this.isPassenger()) {
    		state.getController().setAnimation(LEECH);
    	} else if (state.isMoving() || !this.getNavigation().isDone()) {
            state.getController().setAnimation(WALK);
        } else {
            state.getController().setAnimation(IDLE);
        }

        return PlayState.CONTINUE;
    }

	@Override
	public void registerControllers(ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, "controller", 5, this::predicate));
		controllers.add(new AnimationController<>(this, "trigger_controller", 5, state -> PlayState.STOP).triggerableAnim("attack", ATTACK));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}
}
