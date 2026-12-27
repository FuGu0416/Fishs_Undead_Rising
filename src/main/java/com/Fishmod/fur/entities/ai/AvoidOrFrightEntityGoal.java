package com.Fishmod.fur.entities.ai;

import java.util.function.Predicate;

import com.Fishmod.fur.entities.CactyrantEntity;
import com.Fishmod.fur.entities.tameable.CactoidEntity;
import com.Fishmod.fur.entities.tameable.FURTameableEntity;

import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;

public class AvoidOrFrightEntityGoal<T extends LivingEntity> extends AvoidEntityGoal<T> {
	private boolean frightened;
	public AvoidOrFrightEntityGoal(PathfinderMob mob, Class<T> entityClassToAvoid, float maxDistance, double walkSpeedModifier, double sprintSpeedModifier) {
		this(mob, entityClassToAvoid, (livingEntity) -> {
			return true;
		}, maxDistance, walkSpeedModifier, sprintSpeedModifier, EntitySelector.NO_CREATIVE_OR_SPECTATOR::test);
	}

	public AvoidOrFrightEntityGoal(PathfinderMob mob, Class<T> entityClassToAvoid, Predicate<LivingEntity> avoidPredicate, float maxDistance, double walkSpeedModifier, double sprintSpeedModifier, Predicate<LivingEntity> predicateOnAvoidEntity) {
		super(mob, entityClassToAvoid, avoidPredicate, maxDistance, walkSpeedModifier, sprintSpeedModifier, predicateOnAvoidEntity);
	}

	public AvoidOrFrightEntityGoal(PathfinderMob mob, Class<T> entityClassToAvoid, float maxDistance, double walkSpeedModifier, double sprintSpeedModifier, Predicate<LivingEntity> predicateOnAvoidEntity) {
		this(mob, entityClassToAvoid, (livingEntity) -> {
			return true;
		}, maxDistance, walkSpeedModifier, sprintSpeedModifier, predicateOnAvoidEntity);
	}
	
	public boolean canUse() {
		if (this.mob instanceof FURTameableEntity && ((FURTameableEntity)this.mob).isTame()) {
			return false;
		}
		
		return super.canUse();
	}
	
	public boolean canContinueToUse() {
		if (this.frightened) {
			// Disguised as a cactus: stands still and shakes for as long as the threat is around.
			return this.canFreeze() && this.toAvoid != null && this.toAvoid.isAlive() && this.mob.distanceToSqr(this.toAvoid) < this.maxDist * this.maxDist;
		}

		return super.canContinueToUse();
	}

	public void start() {
		this.frightened = this.canFreeze();

		if (this.frightened) {
			this.setShaking(true);
		} else {
			super.start();
		}
	}

	public void stop() {
		if (this.frightened) {
			this.frightened = false;
			this.setShaking(false);
		}

		super.stop();
	}

	public void tick() {
		if (!this.frightened) {
			super.tick();
		}
	}

	/** Both cacti go silent while they pose as a plant. */
	private boolean canFreeze() {
		return this.mob.isSilent() && (this.mob instanceof CactyrantEntity || this.mob instanceof CactoidEntity);
	}

	private void setShaking(boolean shaking) {
		if (this.mob instanceof CactyrantEntity cactyrant) {
			cactyrant.setShaking(shaking);
		} else if (this.mob instanceof CactoidEntity cactoid) {
			cactoid.setShaking(shaking);
		}
	}
}
