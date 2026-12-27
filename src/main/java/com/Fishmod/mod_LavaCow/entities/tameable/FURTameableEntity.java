package com.Fishmod.mod_LavaCow.entities.tameable;

import java.util.Random;
import java.util.UUID;

import javax.annotation.Nullable;

import com.Fishmod.mod_LavaCow.config.FURConfig;
import com.Fishmod.mod_LavaCow.core.SpawnUtil;
import com.Fishmod.mod_LavaCow.item.NetherStewItem;

import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.SitGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.monster.CreeperEntity;
import net.minecraft.entity.monster.GhastEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.BucketItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

public class FURTameableEntity extends TameableEntity {
	protected FURTameableEntity.State state;
	protected Goal wander;
	protected Goal follow;
	protected SitGoal aiSit;
	
	public FURTameableEntity(EntityType<? extends FURTameableEntity> p_i50240_1_, World worldIn) {
		super(p_i50240_1_, worldIn);
		this.setTame(false);
		this.xpReward = 5;
	}
	
	@Override
    protected void defineSynchedData() {
		super.defineSynchedData();
		this.state = FURTameableEntity.State.WANDERING;
	}
	
	@Override
	protected void registerGoals() {
    	this.wander = this.wanderGoal();
    	this.follow = this.followGoal();
    	this.aiSit = new SitGoal(this);
    	this.goalSelector.addGoal(1, this.aiSit);
    	this.goalSelector.addGoal(7, this.wander);
	}
	
	@Override
	public float getWalkTargetValue(BlockPos pos, IWorldReader p_205022_2_) {
		return 10.0F;
	}
	
	public static boolean isDarkEnoughToSpawn(IServerWorld p_223323_0_, BlockPos pos, Random p_223323_2_) {
		if (p_223323_0_.getBrightness(LightType.SKY, pos) > p_223323_2_.nextInt(32)) {
			return false;
		} else {
			int i = p_223323_0_.getLevel().isThundering() ? p_223323_0_.getMaxLocalRawBrightness(pos, 10) : p_223323_0_.getMaxLocalRawBrightness(pos);
			return i <= p_223323_2_.nextInt(8);
		}
	}

	public static boolean checkMonsterSpawnRules(EntityType<? extends FURTameableEntity> p_223325_0_, IServerWorld p_223325_1_, SpawnReason p_223325_2_, BlockPos p_223325_3_, Random p_223325_4_) {
		return checkMonsterSpawnRules(p_223325_0_, p_223325_1_, p_223325_2_, p_223325_3_, p_223325_4_, false);
	}

	// ignoreLight skips the darkness requirement (e.g. Nether Fortress chests sit over lava and are brightly lit)
	public static boolean checkMonsterSpawnRules(EntityType<? extends FURTameableEntity> p_223325_0_, IServerWorld p_223325_1_, SpawnReason p_223325_2_, BlockPos p_223325_3_, Random p_223325_4_, boolean ignoreLight) {
		return p_223325_1_.getDifficulty() != Difficulty.PEACEFUL && (ignoreLight || isDarkEnoughToSpawn(p_223325_1_, p_223325_3_, p_223325_4_)) && checkMobSpawnRules(p_223325_0_, p_223325_1_, p_223325_2_, p_223325_3_, p_223325_4_);
	}

	@Override
	public boolean removeWhenFarAway(double p_213397_1_) {
		return !this.isTame();
	}

	@Override
    protected boolean shouldDespawnInPeaceful() {
	    return !this.isTame();
    }   
	
	@Override
	public boolean requiresCustomPersistence() {
		return this.isTame() || super.requiresCustomPersistence();
	}
	
	public void setLimitedLife(int limitedLifeTicksIn) {    	
    }
    
    protected boolean isCommandable() {
    	return true;
    }
    
    protected boolean canSitCondition() {
    	return true;
    }
    
    public void doSitCommand(PlayerEntity playerIn) {    	
    	this.goalSelector.removeGoal(this.wander);
    	this.goalSelector.removeGoal(this.follow);
        this.jumping = false;
        this.getNavigation().stop();
		this.state = FURTameableEntity.State.SITTING;		
		this.setInSittingPose(true);
		if (playerIn != null)
			playerIn.displayClientMessage(new TranslationTextComponent("command.mod_lavacow.sitting", this.getName()), true);
    }
    
    public void doFollowCommand(PlayerEntity playerIn) {
    	this.goalSelector.removeGoal(this.wander);
    	this.goalSelector.removeGoal(this.follow);
		this.follow = this.followGoal();
		this.goalSelector.addGoal(6, this.follow);
		this.getNavigation().stop();
		this.state = FURTameableEntity.State.FOLLOWING;
		this.setInSittingPose(false);
		if (playerIn != null)
			playerIn.displayClientMessage(new TranslationTextComponent("command.mod_lavacow.following", this.getName()), true);
    }
    
    public void doWanderCommand(PlayerEntity playerIn) {
		this.goalSelector.removeGoal(this.wander);
		this.goalSelector.removeGoal(this.follow);
		this.wander = this.wanderGoal();
		this.goalSelector.addGoal(7, this.wander);
		this.getNavigation().stop();
		this.state = FURTameableEntity.State.WANDERING;
		this.setInSittingPose(false);
		if (playerIn != null)
			playerIn.displayClientMessage(new TranslationTextComponent("command.mod_lavacow.wandering", this.getName()), true);
    }
    
    protected Goal wanderGoal() {
    	return new WaterAvoidingRandomWalkingGoal(this, 1.0D, 0.0F);
    }
    
    protected Goal followGoal() {
    	return new FollowOwnerGoal(this, 1.0D, 10.0F, 2.0F, false);
    }
    
    protected int TameRate(ItemStack stack) {
    	return 3;
    }
    
    public boolean isWandering() {
    	return this.state.equals(FURTameableEntity.State.WANDERING);
    }
    
    @Override
    public ActionResultType mobInteract(PlayerEntity player, Hand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        
        if (!itemstack.isEmpty()) {
        	ActionResultType actionresulttype = itemstack.interactLivingEntity(player, this, hand);
        	if (actionresulttype.equals(ActionResultType.SUCCESS)) {
        		return actionresulttype;
        	}
        }
        
        if (!this.level.isClientSide) {             
	    	if (this.isFood(itemstack) && canTameCondition()) {
	            if (!player.abilities.instabuild) {	               
	               if (itemstack.getItem() instanceof BucketItem) {
	            	   itemstack.shrink(1);
	            	   player.setItemInHand(hand, new ItemStack(Items.BUCKET));
	               } else if (itemstack.getItem() instanceof NetherStewItem) {
	            	   itemstack.shrink(1);
	            	   if (itemstack.isEmpty()) {
	            		   player.setItemInHand(hand, new ItemStack(Items.BOWL));
	            	   } else if (!player.inventory.add(new ItemStack(Items.BOWL))) {
	            		   player.spawnAtLocation(new ItemStack(Items.BOWL));
	                   }
	               } else {
	            	   itemstack.shrink(1);
	               }
	            }
	
	            if (this.random.nextInt(this.TameRate(itemstack)) == 0 && !net.minecraftforge.event.ForgeEventFactory.onAnimalTame(this, player)) {
	               this.tame(player);
	               this.navigation.stop();
	               this.setTarget((LivingEntity)null);
	               this.setHealth(this.getMaxHealth());
	               this.level.broadcastEntityEvent(this, (byte)7);
	            } else {
	               this.level.broadcastEntityEvent(this, (byte)6);
	            }
	
	            return ActionResultType.CONSUME;
	    	} else if (this.isTame() && this.isOwnedBy(player) && this.isCommandable() && hand == Hand.MAIN_HAND) {
	    		if (!this.isFood(itemstack) && this.getPassengers().isEmpty()) {
	    			if (this.state.equals(FURTameableEntity.State.WANDERING)) {
	    				if (this.canSitCondition()) {
	    					this.doSitCommand(player);
	    				}
	    			} else if (this.state.equals(FURTameableEntity.State.SITTING)) {
	    				this.doFollowCommand(player);
	    			} else if (this.state.equals(FURTameableEntity.State.FOLLOWING)) {
	    				this.doWanderCommand(player);
	    			}
			    		
	    			return ActionResultType.SUCCESS;
	    		}
	    	}
        }

        return super.mobInteract(player, hand);
    }
    
    /**
     * Hands a pet over to its next life stage. Works from the UUID, so the animal isn't turned wild when it
     * metamorphoses while its owner is offline or in another dimension. Does nothing for {@code null}.
     */
    public void inheritOwner(@Nullable UUID ownerUUID) {
    	if (ownerUUID == null) {
    		return;
    	}

    	PlayerEntity owner = this.level.getPlayerByUUID(ownerUUID);

    	if (owner != null) {
    		this.tame(owner);
    	} else {
    		this.setTame(true);
    		this.setOwnerUUID(ownerUUID);
    		this.setPersistenceRequired();
    		this.doFollowCommand(null);
    	}
    }

    /** Changes base max health keeping the current health <i>fraction</i>, so repeating it (e.g. on every load) changes nothing. */
    protected void rescaleMaxHealth(double newBase) {
    	float ratio = this.getHealth() / this.getMaxHealth();
    	this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(newBase);
    	this.setHealth(this.getMaxHealth() * ratio);
    }

    protected boolean canTameCondition() {
    	return !this.isTame();
    }
    
    @Override
    public void tame(PlayerEntity player) {
    	super.tame(player);
    	this.setPersistenceRequired();
    	this.doFollowCommand(null);
    }

    /**
     * Called to update the entity's position/logic.
     */
    @Override
    public void tick() {
        super.tick();
        
        if (!this.level.isClientSide && FURConfig.Suicidal_Minion.get()) {
        	LivingEntity owner = this.getOwner();

        	if (owner != null && !(owner instanceof PlayerEntity) && !owner.isAlive()) {
        		// Tagged first: the loot is dropped while dying.
        		this.addTag("FUR_noLoot");
        		this.kill();
        	}
        }
    }      
    
    @Override
    public boolean hurt(DamageSource p_70097_1_, float p_70097_2_) {
        if (this.isInvulnerableTo(p_70097_1_)) {
           return false;
        } else {
           // The causing entity, so that a player's projectiles count as the player's.
           Entity entity = p_70097_1_.getEntity();
           this.setOrderedToSit(false);
           if (entity != null && !(entity instanceof PlayerEntity) && !(p_70097_1_.getDirectEntity() instanceof AbstractArrowEntity)) {
              p_70097_2_ = (p_70097_2_ + 1.0F) / 2.0F;
           }

           return super.hurt(p_70097_1_, p_70097_2_);
        }
	}
    
    @Override
    @Nullable
    public LivingEntity getOwner() {
    	try
        {
            UUID uuid = this.getOwnerUUID();
            LivingEntity owner = null;
            if(uuid == null) {
            	return null;
            } else {
            	owner = this.level.getPlayerByUUID(uuid);
            	if(owner == null)
                    if (this.level instanceof ServerWorld) {                 	
                    	owner = SpawnUtil.getEntityByUniqueId(uuid, (ServerWorld)this.level);
                    }
            }
            
            return owner;
        }
        catch (IllegalArgumentException var2)
        {
            return null;
        }
    }
    
    @Override
    public int getMaxHeadXRot() {
        return this.isInSittingPose() ? 20 : super.getMaxHeadXRot();
	}
    
    /**
     * Checks if the parameter is an item which this animal can be fed to breed it (wheat, carrots or seeds depending on
     * the animal type)
     */
    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }
    
	@Override
	public AgeableEntity getBreedOffspring(ServerWorld worldIn, AgeableEntity entity) {
		return null;
	}
	
	@Override
	public boolean wantsToAttack(LivingEntity target, LivingEntity owner) {
		if (!(target instanceof CreeperEntity) && !(target instanceof GhastEntity)) {
			if (target instanceof PlayerEntity && owner instanceof PlayerEntity && !((PlayerEntity)owner).canHarmPlayer((PlayerEntity)target)) {
				return false;
			} else {
				return !(target instanceof TameableEntity) || !((TameableEntity)target).isTame();
			}
		} else {
			return false;
		}
	}
	
    public int getSkin() {
    	return 0;
    }

    public void setSkin(int skinType) {
    }
	
    /**
     * Writes the extra NBT data specific to this type of entity. Should <em>not</em> be called from outside this class;
     * use {@link #writeUnlessPassenger} or {@link #writeWithoutTypeId} instead.
     */
	@Override
    public void addAdditionalSaveData(CompoundNBT compound) {
       super.addAdditionalSaveData(compound);
       if(this.state.equals(FURTameableEntity.State.WANDERING)) {
    	    compound.putByte("state", (byte)0);
		}
		else if(this.state.equals(FURTameableEntity.State.SITTING)) {
			compound.putByte("state", (byte)1);
		}
		else if(this.state.equals(FURTameableEntity.State.FOLLOWING)) {
			compound.putByte("state", (byte)2);
		}
    }

    /**
     * (abstract) Protected helper method to read subclass entity data from NBT.
     */
    @Override
    public void readAdditionalSaveData(CompoundNBT compound) {
       super.readAdditionalSaveData(compound);
       switch(compound.getByte("state")) {
	       case (byte)0:
	       		this.doWanderCommand(null);
	  			break;
	       case (byte)1:
	       		this.doSitCommand(null);
	    	   	break;
	       case (byte)2:
	       		this.doFollowCommand(null);
	       	   	break;
	   		default:
	   			break;
       }
    }
	
    static enum State
    {
        SITTING,
        WANDERING,
        FOLLOWING;
    }
}
