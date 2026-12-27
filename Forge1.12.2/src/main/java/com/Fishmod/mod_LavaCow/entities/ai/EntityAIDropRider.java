package com.Fishmod.mod_LavaCow.entities.ai;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.pathfinding.Path;
import net.minecraft.potion.PotionEffect;

public class EntityAIDropRider extends EntityAIBase {
    protected EntityCreature attacker;
    /** The PathEntity of our entity. */
    Path path;
	
	public EntityAIDropRider(EntityCreature creature) {
		super();
		this.attacker = creature;
		// Shares the movement bit with the melee task, which would otherwise keep steering back down to the target.
		this.setMutexBits(1);
	}
	
    /**
     * Returns whether the EntityAIBase should begin execution.
     */
    public boolean shouldExecute() {
    	EntityLivingBase entitylivingbase = this.attacker.getAttackTarget();
    	
    	if(entitylivingbase == null) {
    		return false;
    	}
    	else if (!attacker.getPassengers().isEmpty() && attacker.getPassengers().get(0) instanceof EntityLiving) {
    		this.path = this.attacker.getNavigator().getPathToEntityLiving((Entity)entitylivingbase);
    		
    		return true;
    	}
    	
    	return false;
    }
    
    /**
     * Execute a one shot task or start executing a continuous task
     */
    public void startExecuting() {
        this.attacker.getNavigator().setPath(this.path, 1.0D);
    }
    
    /**
     * Reset the task's internal state. Called when this task is interrupted by another one
     */
    public void resetTask() {
        EntityLivingBase entitylivingbase = this.attacker.getAttackTarget();

        if (entitylivingbase instanceof EntityPlayer && (((EntityPlayer)entitylivingbase).isSpectator() || ((EntityPlayer)entitylivingbase).isCreative())) {
            this.attacker.setAttackTarget((EntityLivingBase)null);
        }

        this.attacker.getNavigator().clearPath();
    }
    
    /**
     * Keep ticking a continuous task that has already been started
     */
    public void updateTask() {
    	EntityLivingBase entitylivingbase = this.attacker.getAttackTarget();
    	
    	if (entitylivingbase != null && !attacker.getPassengers().isEmpty() && attacker.getPassengers().get(0) instanceof EntityLiving) {
    		if (this.isOnTop(attacker, entitylivingbase)) {
	    		((EntityLiving) attacker.getPassengers().get(0)).setAttackTarget(entitylivingbase);
	    		((EntityLivingBase)attacker.getPassengers().get(0)).addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 3 * 20, 4));
	    		attacker.removePassengers();
    		}
    		else {
    			this.path = this.attacker.getNavigator().getPathToXYZ(entitylivingbase.posX, entitylivingbase.posY + 16.0D, entitylivingbase.posZ);
    			attacker.getNavigator().setPath(this.path, 1.0D);
    		}
    	}
    }
    
    private boolean isOnTop(EntityCreature flyerIn, EntityLivingBase targetIn) {
    	return targetIn.getDistance(flyerIn.posX, targetIn.posY, flyerIn.posZ) < 2.0D;
    }
}
