package com.Fishmod.mod_LavaCow.entities.projectiles;

import com.Fishmod.mod_LavaCow.init.FUREntityRegistry;
import com.Fishmod.mod_LavaCow.init.FURItemRegistry;
import com.Fishmod.mod_LavaCow.init.FURSoundRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ProjectileItemEntity;
import net.minecraft.item.Item;
import net.minecraft.network.IPacket;
import net.minecraft.particles.ItemParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IndirectEntityDamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.network.NetworkHooks;

public class BasicBombEntity extends ProjectileItemEntity {		
	// Item, sound and radius all follow from the entity type, so they survive a save/reload in flight.
	
    public BasicBombEntity(EntityType<? extends BasicBombEntity> p_i48540_1_, World worldIn) {
    	super(p_i48540_1_, worldIn);
    }

    public BasicBombEntity(EntityType<? extends BasicBombEntity> p_i48540_1_, LivingEntity throwerIn, World worldIn) {
    	super(p_i48540_1_, throwerIn, worldIn);
    }

    public BasicBombEntity(EntityType<? extends BasicBombEntity> p_i48540_1_, double x, double y, double z, World worldIn) {
    	super(p_i48540_1_, x, y, z, worldIn);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void handleEntityEvent(byte id) {
    	if (id == 3) {
    	   for(int i = 0; i < 8; ++i) {
    		   this.level.addParticle(new ItemParticleData(ParticleTypes.ITEM, this.getItem()), this.getX(), this.getY(), this.getZ(), ((double)this.random.nextFloat() - 0.5D) * 0.08D, ((double)this.random.nextFloat() - 0.5D) * 0.08D, ((double)this.random.nextFloat() - 0.5D) * 0.08D);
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
	protected void onHit(RayTraceResult result) {
		super.onHit(result);
        if (!this.level.isClientSide()) {
        	// Direct entity = this bomb (so EventHandler can tell bombs apart by type);
        	// owner entity = the thrower, so vanilla attributes kills to a player for XP drops.
        	DamageSource damageSource = (new IndirectEntityDamageSource("explosion.player", this, this.getOwner())).setScalesWithDifficulty().setExplosion();
        	this.level.explode(this, damageSource, null, this.getX(), this.getY(), this.getZ(), this.getRadius(), false, Explosion.Mode.NONE);
        	this.level.playSound(null, this.blockPosition(), this.getExplosionSound(), SoundCategory.BLOCKS, 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
        	this.remove();
        }
	}
	
	@Override
	protected Item getDefaultItem() {
		EntityType<?> type = this.getType();

		if (type.equals(FUREntityRegistry.HOLY_GRENADE)) {
			return FURItemRegistry.HOLY_GRENADE;
		} else if (type.equals(FUREntityRegistry.GHOSTBOMB)) {
			return FURItemRegistry.GHOSTBOMB;
		} else if (type.equals(FUREntityRegistry.SONICBOMB)) {
			return FURItemRegistry.SONICBOMB;
		}

		return FURItemRegistry.BASIC_BOMB;
	}

	private SoundEvent getExplosionSound() {
		if (this.getType().equals(FUREntityRegistry.GHOSTBOMB)) {
			return FURSoundRegistry.BANSHEE_HURT;
		} else if (this.getType().equals(FUREntityRegistry.SONICBOMB)) {
			return FURSoundRegistry.BANSHEE_ATTACK;
		}

		return SoundEvents.GENERIC_EXPLODE;
	}

	private float getRadius() {
		return this.getType().equals(FUREntityRegistry.BASIC_BOMB) ? 2.0F : 4.0F;
	}

    @Override
    public IPacket<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
    
}
