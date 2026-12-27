package com.Fishmod.mod_LavaCow.core;

import java.util.UUID;

import com.Fishmod.mod_LavaCow.mod_LavaCow;
import com.Fishmod.mod_LavaCow.client.Modconfig;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.ChunkProviderServer;

public class SpawnUtil {
	
	public static boolean isDay(World worldIn) {
		return worldIn.getWorldTime() % 24000L <= 12000L;
	}
	
	public static boolean isAllowedDimension(int dimensionIn) {
		for(int i : Modconfig.Spawn_AllowList) {
			if(i == dimensionIn)
				return true;
		}
		
		return false;
	}
	
	public static boolean isAllowedDimensionCemetery(int dimensionIn) {
		for(int i : Modconfig.Spawn_Cemetery_AllowList) {
			if(i == dimensionIn)
				return true;
		}
		
		return false;
	}
	
	/* Used to determine the relative height */
    public static BlockPos getHeight(Entity entityIn) {
    	World worldIn = entityIn.getEntityWorld();
    	BlockPos pos = entityIn.getPosition();
    	Chunk chunk = worldIn.getChunk(pos);
    	BlockPos blockpos, blockpos1;

    	if (chunk == null) {
    		blockpos = new BlockPos(pos.getX(), pos.getY() + 16, pos.getZ());
    	} else {
    		blockpos = new BlockPos(pos.getX(), chunk.getTopFilledSegment() + 16, pos.getZ());
    	}
    	
        for (; blockpos.getY() >= 0; blockpos = blockpos1) {
            blockpos1 = blockpos.down();
            IBlockState state = chunk.getBlockState(blockpos1);

            if (state.getMaterial().blocksMovement() && !state.getBlock().isLeaves(state, worldIn, blockpos1) && !state.getBlock().isFoliage(worldIn, blockpos1)) {
                break;
            }
        }

    	return pos;
    }
    
    public static boolean isInsideStructure(World worldIn, String structureName, BlockPos pos) {
    	if(worldIn.getChunkProvider() instanceof ChunkProviderServer)
    		return ((ChunkProviderServer)worldIn.getChunkProvider()).isInsideStructure(worldIn, structureName, pos);
    	
    	return false;
    }
    
    /**
     * Whether a summoned minion has to vanish: its time is up, its summoner is gone (config), or a mob's minion is left on
     * peaceful. Checks the owner's UUID rather than isTamed(), which mobs never set on the minions they summon. Server only:
     * on the client an owner outside of the tracking range looks just like a dead one.
     */
    public static <T extends EntityLivingBase & IEntityOwnable> boolean isMinionExpired(T minion, int limitedLifeTicks) {
        if (minion.world.isRemote) {
            return false;
        } else if (limitedLifeTicks >= 0 && minion.ticksExisted >= limitedLifeTicks) {
            return true;
        } else if (minion.getOwnerId() == null) {
            return false;
        }

        Entity owner = minion.getOwner();

        if (owner == null && Modconfig.Suicidal_Minion) {
            return true;
        }

        return limitedLifeTicks >= 0 && minion.world.getDifficulty() == EnumDifficulty.PEACEFUL && !(owner instanceof EntityPlayer);
    }

    public static EntityLivingBase getEntityByUniqueId(UUID uniqueId, World worldIn){
        
    	for(Entity E : worldIn.loadedEntityList) {
    		if(E instanceof EntityLivingBase && E.getUniqueID().equals(uniqueId))
    			return (EntityLivingBase) E;
    	}

        return null;
    }
    
    public static BlockPos isNearBlock(World worldIn, Block BlockIn, BlockPos pos, int r) {
        int dx = MathHelper.floor(pos.getX());
        int dy = MathHelper.floor(pos.getY());
        int dz = MathHelper.floor(pos.getZ());
        
        for(int i = dx - r; i < dx + r; i++)
        	for(int j = dy - r; j < dy + r; j++)
        		for(int k = dz - r; k < dz + r; k++)
        			if(worldIn.getBlockState(new BlockPos(i, j, k)).getBlock().equals(BlockIn)) {
                		return new BlockPos(i, j, k);
        			}

    	return null;
    }
    
    public static TextComponentTranslation TimeupDeathMessage(Entity entityIn) {
    	return new TextComponentTranslation("death." + mod_LavaCow.MODID + ".timeup", new Object[] {entityIn.getDisplayName()});
    }
}
