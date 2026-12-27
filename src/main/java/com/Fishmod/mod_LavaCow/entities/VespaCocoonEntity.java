package com.Fishmod.mod_LavaCow.entities;

import javax.annotation.Nullable;

import net.minecraft.entity.EntityType;
import com.Fishmod.mod_LavaCow.core.SpawnUtil;
import com.Fishmod.mod_LavaCow.entities.flying.EnigmothEntity;
import com.Fishmod.mod_LavaCow.entities.tameable.FURTameableEntity;
import com.Fishmod.mod_LavaCow.init.FUREntityRegistry;
import com.Fishmod.mod_LavaCow.init.FURSoundRegistry;
import net.minecraft.entity.CreatureAttribute;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

public class VespaCocoonEntity extends FURTameableEntity {
	private static final DataParameter<Integer> SKIN_TYPE = EntityDataManager.defineId(VespaCocoonEntity.class, DataSerializers.INT);
	private static final int HATCH_TIME = 8 * 20;
	/** How long to wait before trying again if the adult couldn't be placed. */
	private static final int HATCH_RETRY_TIME = 100;

	/** Ticks left until it hatches. */
	private int lifespan = HATCH_TIME;
	/** Pattern of the Enigmoth larva that spun this cocoon, handed on to the adult; see {@link EnigmothEntity#readTraits}. */
	@Nullable
	private CompoundNBT enigmothTraits;
	
	public VespaCocoonEntity(EntityType<? extends VespaCocoonEntity> p_i48549_1_, World worldIn) {
        super(p_i48549_1_, worldIn);
        this.xpReward = 1;
    }
	
    
    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MobEntity.createMobAttributes()
        		.add(Attributes.MAX_HEALTH, 20.0D)
        		.add(Attributes.ARMOR, 10.0D)
        		.add(Attributes.MOVEMENT_SPEED, 0.0D)
        		.add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }
    
    @Override
    protected void defineSynchedData() {
    	super.defineSynchedData();
    	this.getEntityData().define(SKIN_TYPE, Integer.valueOf(0));
    }
    
    protected boolean isCommandable() {
    	return false;
    }
    
    /**
     * Called to update the entity's position/logic.
     */
	@Override
    public void aiStep() {
        super.aiStep();
        
        if (this.level instanceof ServerWorld && this.isAlive() && --this.lifespan <= 0) {
        	this.hatch((ServerWorld) this.level);
        }
    }

	private void hatch(ServerWorld server) {
		EntityType<? extends FURTameableEntity> adultType;

		if (this.getType().equals(FUREntityRegistry.BEELZEBUBPUPA)) {
			adultType = FUREntityRegistry.BEELZEBUB;
		} else if (this.getSkin() == 1) {
			adultType = FUREntityRegistry.ENIGMOTH;
		} else {
			adultType = FUREntityRegistry.VESPA;
		}

		FURTameableEntity adult = SpawnUtil.spawnEntityNearOrAt(adultType, server, this.blockPosition());

		if (adult == null) {
			this.lifespan = HATCH_RETRY_TIME;
			return;
		}

		adult.setCustomName(this.getCustomName());

		if (this.isTame()) {
			adult.inheritOwner(this.getOwnerUUID());
			adult.setHealth(adult.getMaxHealth());
		}

		if (adult instanceof EnigmothEntity && this.enigmothTraits != null) {
			((EnigmothEntity) adult).readTraits(this.enigmothTraits);
		}

		this.playSound(SoundEvents.SLIME_SQUISH, 1.0F, 1.0F);
		this.remove();
	}

	public void setEnigmothTraits(CompoundNBT traits) {
		this.enigmothTraits = traits;
	}
    
    /**
     * Called frequently so the entity can update its state every tick as required. For example, zombies and skeletons
     * use this to react to sunlight and start to burn.
     */
    @Override
    public void tick() {   	
        super.tick();
        this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
    }
    
    public int getSkin() {
    	return this.getEntityData().get(SKIN_TYPE).intValue();
    }

    public void setSkin(int skinType) {
    	this.getEntityData().set(SKIN_TYPE, Integer.valueOf(skinType));
    }
    
    /**
     * Called when the entity is attacked.
     */
    @Override
    public boolean hurt(DamageSource source, float amount) {
		if (source.equals(DamageSource.IN_WALL) || source.equals(DamageSource.DROWN))
			return false;
		return super.hurt(source, amount);
    }
    
    /**
     * (abstract) Protected helper method to write subclass entity data to NBT.
     */
	@Override
    public void addAdditionalSaveData(CompoundNBT compound) {
		super.addAdditionalSaveData(compound);
		compound.putInt("lifespan", this.lifespan);

		if (this.enigmothTraits != null) {
			compound.put("EnigmothData", this.enigmothTraits.copy());
		}
		compound.putInt("Variant", this.getSkin());
	}

    /**
     * (abstract) Protected helper method to read subclass entity data from NBT.
     */
    @Override
    public void readAdditionalSaveData(CompoundNBT compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("lifespan", 99)) {
			this.lifespan = compound.getInt("lifespan");
		}

		if (compound.contains("EnigmothData", 10)) {
			this.enigmothTraits = compound.getCompound("EnigmothData").copy();
		}
		this.setSkin(compound.getInt("Variant"));
	}
    
    @Override
    public boolean isImmobile() {
        return true;
    }
    
    /**
     * Applies a velocity to the entities, to push them away from eachother.
     */
    @Override
    public void push(Entity entityIn) {
    }

    protected float getStandingEyeHeight(Pose p_213348_1_, EntitySize p_213348_2_) {
        return 0.8F;
    }
    
    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return SoundEvents.WOOL_BREAK;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return FURSoundRegistry.PARASITE_DEATH;
    }

    public CreatureAttribute getMobType() {
	    return CreatureAttribute.ARTHROPOD;
	}
}
