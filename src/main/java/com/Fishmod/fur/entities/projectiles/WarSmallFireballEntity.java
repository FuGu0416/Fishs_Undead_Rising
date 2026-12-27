package com.Fishmod.fur.entities.projectiles;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;


import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

import net.minecraftforge.network.NetworkHooks;

public class WarSmallFireballEntity extends EnchantableFireBallEntity {
	@SuppressWarnings("unchecked")
	public WarSmallFireballEntity(EntityType<?> entityType, Level worldIn) {
		super((EntityType<? extends WarSmallFireballEntity>) entityType, worldIn);
	}

	public WarSmallFireballEntity(EntityType<? extends WarSmallFireballEntity> entityType, LivingEntity shooter, double accelX, double accelY, double accelZ, Level worldIn) {
		super(entityType, shooter, accelX, accelY, accelZ, worldIn);
	}

	public WarSmallFireballEntity(EntityType<? extends WarSmallFireballEntity> entityType, double x, double y, double z, double accelX, double accelY, double accelZ, Level worldIn) {
		super(entityType, x, y, z, accelX, accelY, accelZ, worldIn);
	}
	    
	/**
	 * Called to update the entity's position/logic.
	 */
	@Override
	public void tick() {
		if (this.tickCount < 3) {
			this.level().addParticle(ParticleTypes.LAVA, this.getX(), this.getY() + 0.5D, this.getZ(), 0.0D, 0.0D, 0.0D);
			this.level().addParticle(ParticleTypes.FLAME, this.getX(), this.getY() + 0.5D, this.getZ(), 0.0D, 0.0D, 0.0D);
		}
	    	
		super.tick();
	}
	
	@Override
	protected void onHitEntity(EntityHitResult result) {
		super.onHitEntity(result);
		if (!this.level().isClientSide) {
			this.hitWithFire(result.getEntity(), 5);
		}
	}
	
	@Override
	protected void onHitBlock(BlockHitResult result) {
		super.onHitBlock(result);
		if (!this.level().isClientSide) {
			this.igniteHitBlock(result);
		}
	}
	
	@Override
	public boolean isPickable() {
		return false;
	}
	
	@Override
	protected ItemStack getItemRaw() {
		return new ItemStack(Items.FIRE_CHARGE);
	}
	
    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}