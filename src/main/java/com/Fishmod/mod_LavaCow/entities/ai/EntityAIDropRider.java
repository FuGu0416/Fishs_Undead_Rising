package com.Fishmod.mod_LavaCow.entities.ai;

import java.util.EnumSet;

import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.Difficulty;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;

public class EntityAIDropRider extends Goal {

    protected CreatureEntity attacker;
	
	public EntityAIDropRider(CreatureEntity creature) {
		super();
		this.attacker = creature;
		// Shares MOVE with the melee goal, which would otherwise keep steering back down to the target.
		this.setFlags(EnumSet.of(Goal.Flag.MOVE));
	}
	
    /**
     * Returns whether the EntityAIBase should begin execution.
     */
    public boolean canUse() {
    	LivingEntity target = this.attacker.getTarget();

    	return target != null
    			&& this.attacker.level.getDifficulty() == Difficulty.HARD
    			&& !this.attacker.getPassengers().isEmpty()
    			&& this.attacker.getPassengers().get(0) instanceof LivingEntity;
    }
    
    /**
     * Execute a one shot task or start executing a continuous task
     */
    public void start()
    {
        LivingEntity target = this.attacker.getTarget();

        if (target != null) {
        	this.attacker.getNavigation().moveTo(target, 1.0D);
        }
    }
    
    /**
     * Reset the task's internal state. Called when this task is interrupted by another one
     */
    public void stop()
    {
        LivingEntity LivingEntity = this.attacker.getTarget();

        if (LivingEntity instanceof PlayerEntity && (((PlayerEntity)LivingEntity).isSpectator() || ((PlayerEntity)LivingEntity).isCreative()))
        {
            this.attacker.setTarget((LivingEntity)null);
        }

        this.attacker.getNavigation().stop();
    }
    
    /**
     * Keep ticking a continuous task that has already been started
     */
    public void tick()
    {
    	LivingEntity target = this.attacker.getTarget();

    	if (target == null || this.attacker.getPassengers().isEmpty() || !(this.attacker.getPassengers().get(0) instanceof LivingEntity)) {
    		return;
    	}

    	if (this.isOnTop(this.attacker, target)) {
    		LivingEntity passenger = (LivingEntity) this.attacker.getPassengers().get(0);

    		if (passenger instanceof MobEntity) {
    			((MobEntity) passenger).setTarget(target);
    		}

    		passenger.addEffect(new EffectInstance(Effects.ABSORPTION, 3 * 20, 1));
    		this.attacker.ejectPassengers();
    	} else {
    		this.attacker.getNavigation().moveTo(target.getX(), target.getY() + 16.0D, target.getZ(), 1.0D);
    	}
    }
    
    private boolean isOnTop(CreatureEntity flyerIn, LivingEntity targetIn) {
    	return targetIn.distanceToSqr(flyerIn.getX(), targetIn.getY(), flyerIn.getZ()) < 2.0D;
    }

}
