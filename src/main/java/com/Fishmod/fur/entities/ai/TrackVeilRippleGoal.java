package com.Fishmod.fur.entities.ai;

import java.util.EnumSet;

import com.Fishmod.fur.block.MycelialVeinBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Walks towards the strongest player-made ripple in the Mycelial Veil around the mob's feet. Tiles near the
 * source go dark before the ripple has run its course, so the mob closes in a few blocks at a time and loses
 * the trail once the player stops making ripples.
 */
public class TrackVeilRippleGoal extends Goal {
	private static final int SENSE_RANGE = 4;
	private static final int SENSE_INTERVAL = 10;
	/** While a ripple fades, its far end stays lit longest; ignore weaker tiles for this long or the mob would turn back. */
	private static final int RIPPLE_MEMORY = 70;
	private static final int GIVE_UP_TIME = 120;

	private final PathfinderMob mob;
	private final double speed;
	private int nextSense;
	private int sensedAt;
	private int sensedPower;
	private BlockPos destination = BlockPos.ZERO;

	public TrackVeilRippleGoal(PathfinderMob mob, double speed) {
		this.mob = mob;
		this.speed = speed;
		this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
	}

	@Override
	public boolean canUse() {
		return this.mob.getTarget() == null && this.sense();
	}

	@Override
	public boolean canContinueToUse() {
		return this.mob.getTarget() == null && this.mob.tickCount - this.sensedAt < GIVE_UP_TIME;
	}

	@Override
	public void start() {
		this.walk();
	}

	@Override
	public void tick() {
		if (this.sense()) {
			this.walk();
		}
		this.mob.getLookControl().setLookAt(this.destination.getX() + 0.5D, this.mob.getEyeY(), this.destination.getZ() + 0.5D);
	}

	@Override
	public void stop() {
		this.mob.getNavigation().stop();
		this.sensedPower = 0;
	}

	private void walk() {
		this.mob.getNavigation().moveTo(this.destination.getX() + 0.5D, this.destination.getY(), this.destination.getZ() + 0.5D, this.speed);
	}

	/** Looks for a stronger tile than the one being followed; true if there is a new destination. */
	private boolean sense() {
		if (this.mob.tickCount < this.nextSense) {
			return false;
		}
		this.nextSense = this.mob.tickCount + SENSE_INTERVAL;

		int strongest = this.mob.tickCount - this.sensedAt < RIPPLE_MEMORY ? this.sensedPower : 0;
		BlockPos found = null;
		BlockPos feet = this.mob.blockPosition();
		for (BlockPos pos : BlockPos.betweenClosed(feet.offset(-SENSE_RANGE, -1, -SENSE_RANGE), feet.offset(SENSE_RANGE, 1, SENSE_RANGE))) {
			BlockState state = this.mob.level().getBlockState(pos);
			if (state.getBlock() instanceof MycelialVeinBlock && state.getValue(MycelialVeinBlock.PLAYER)
					&& state.getValue(MycelialVeinBlock.POWER) > strongest) {
				strongest = state.getValue(MycelialVeinBlock.POWER);
				found = pos.immutable();
			}
		}
		if (found == null) {
			return false;
		}
		this.destination = found;
		this.sensedPower = strongest;
		this.sensedAt = this.mob.tickCount;
		return true;
	}
}
