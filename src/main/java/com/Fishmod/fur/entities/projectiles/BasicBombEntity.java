package com.Fishmod.fur.entities.projectiles;

import com.Fishmod.fur.init.FUREntityRegistry;
import com.Fishmod.fur.init.FURItemRegistry;
import com.Fishmod.fur.init.FURSoundRegistry;

import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkHooks;

public class BasicBombEntity extends ThrowableItemProjectile {		
	@SuppressWarnings("unchecked")
	public BasicBombEntity(EntityType<?> entityType, Level worldIn) {
    	super((EntityType<? extends BasicBombEntity>) entityType, worldIn);
    }

    public BasicBombEntity(EntityType<? extends BasicBombEntity> entityType, LivingEntity throwerIn, Level worldIn) {
    	super(entityType, throwerIn, worldIn);
    }

    // Everything that differs between the bombs is derived from the entity type, so it also survives
    // a save/reload mid-flight.
    private boolean isBasicBomb() {
    	return this.getType().equals(FUREntityRegistry.BASIC_BOMB.get());
    }

    private float getExplosionRadius() {
    	return this.isBasicBomb() ? 2.0F : 4.0F;
    }

    private SoundEvent getExplosionSound() {
    	if (this.getType().equals(FUREntityRegistry.GHOST_BOMB.get())) {
    		return FURSoundRegistry.BANSHEE_HURT.get();
    	} else if (this.getType().equals(FUREntityRegistry.SONIC_BOMB.get())) {
    		return FURSoundRegistry.BANSHEE_ATTACK.get();
    	}

    	return SoundEvents.GENERIC_EXPLODE;
    }
    @OnlyIn(Dist.CLIENT)
    @Override
    public void handleEntityEvent(byte id) {
    	if (id == 3) {
    	   for(int i = 0; i < 8; ++i) {
    		   this.level().addParticle(new ItemParticleOption(ParticleTypes.ITEM, this.getItem()), this.getX(), this.getY(), this.getZ(), ((double)this.random.nextFloat() - 0.5D) * 0.08D, ((double)this.random.nextFloat() - 0.5D) * 0.08D, ((double)this.random.nextFloat() - 0.5D) * 0.08D);
    	   }
    	}
    }
    
    /**
     * Gets the amount of gravity to apply to the thrown entity with each tick.
     */
    @Override
    protected float getGravity() {
        return 0.075F;
    }
	
	@Override
	protected void onHit(HitResult result) {
		super.onHit(result);
        if (!this.level().isClientSide()) {
        	// Direct entity = this bomb (so FURServerEvents can tell bombs apart by type);
        	// causing entity = the thrower, so vanilla attributes kills to a player for XP drops.
        	DamageSource damageSource = this.damageSources().explosion(this, this.getOwner());
        	this.level().explode(this, damageSource, null, this.getX(), this.getY(), this.getZ(), this.getExplosionRadius(), false, Level.ExplosionInteraction.NONE);
        	this.level().playSound(null, this.blockPosition(), this.getExplosionSound(), SoundSource.BLOCKS, 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
        	this.discard();
        }
	}
	
	@Override
	protected Item getDefaultItem() {
		if (this.getType().equals(FUREntityRegistry.HOLY_GRENADE.get())) {
			return FURItemRegistry.HOLY_GRENADE.get();
		} else if (this.getType().equals(FUREntityRegistry.GHOST_BOMB.get())) {
			return FURItemRegistry.GHOST_BOMB.get();
		} else if (this.getType().equals(FUREntityRegistry.SONIC_BOMB.get())) {
			return FURItemRegistry.SONIC_BOMB.get();
		}

		return FURItemRegistry.BASIC_BOMB.get();
	}
		
    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
