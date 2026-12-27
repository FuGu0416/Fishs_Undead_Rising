package com.Fishmod.mod_LavaCow.entities.ai;

import java.util.Comparator;
import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;

/** Walks to a nearby dropped meat item, eats one of it and heals 10% of max health. */
public class EntityAIPickupMeat extends EntityAITarget {
    private static final int TARGET_CHANCE = 10;

    private EntityItem meat;
    private boolean eaten;

    public EntityAIPickupMeat(EntityCreature creature, boolean checkSight) {
        super(creature, checkSight, false);
        this.setMutexBits(1);
    }

    private static boolean isMeat(@Nullable EntityItem item) {
        if (item == null || !item.isEntityAlive()) {
            return false;
        }

        ItemStack stack = item.getItem();
        return !stack.isEmpty() && stack.getItem() instanceof ItemFood && ((ItemFood) stack.getItem()).isWolfsFavoriteMeat();
    }

    @Override
    public boolean shouldExecute() {
        if (this.taskOwner.getRNG().nextInt(TARGET_CHANCE) != 0) {
            return false;
        }

        double range = this.getTargetDistance();
        List<EntityItem> list = this.taskOwner.world.getEntitiesWithinAABB(EntityItem.class, this.taskOwner.getEntityBoundingBox().grow(range, 4.0D, range), EntityAIPickupMeat::isMeat);

        this.meat = list.stream().min(Comparator.comparingDouble(this.taskOwner::getDistanceSq)).orElse(null);

        return this.meat != null;
    }

    @Override
    public boolean shouldContinueExecuting() {
        return !this.eaten && this.meat != null && this.meat.isEntityAlive() && !this.taskOwner.getNavigator().noPath();
    }

    @Override
    public void startExecuting() {
        this.eaten = false;
        this.taskOwner.getNavigator().tryMoveToXYZ(this.meat.posX, this.meat.posY, this.meat.posZ, 1.0D);
        super.startExecuting();
    }

    @Override
    public void resetTask() {
        this.meat = null;
        super.resetTask();
    }

    @Override
    public void updateTask() {
        if (!this.eaten && this.meat != null && this.meat.isEntityAlive() && this.taskOwner.getDistanceSq(this.meat) < 1.5D) {
            this.meat.getItem().shrink(1);
            this.taskOwner.playSound(SoundEvents.ENTITY_GENERIC_EAT, 1.0F, 1.0F);
            this.taskOwner.heal(this.taskOwner.getMaxHealth() * 0.1F);
            // shouldContinueExecuting() ends the task from here.
            this.eaten = true;
        }
    }
}
