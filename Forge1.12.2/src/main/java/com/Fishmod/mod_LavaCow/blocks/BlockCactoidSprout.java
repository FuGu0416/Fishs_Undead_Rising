package com.Fishmod.mod_LavaCow.blocks;

import java.util.Random;

import javax.annotation.Nonnull;

import com.Fishmod.mod_LavaCow.mod_LavaCow;
import com.Fishmod.mod_LavaCow.entities.tameable.EntityCactoid;
import com.Fishmod.mod_LavaCow.init.FishItems;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSoulSand;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockCactoidSprout extends Block {
	private static final AxisAlignedBB SPROUT_AABB = new AxisAlignedBB(0.3D, 0.0D, 0.3D, 0.7D, 0.6D, 0.7D);
    public static final PropertyInteger HATCH = PropertyInteger.create("age", 0, 2);

	public BlockCactoidSprout() {
		super(Material.PLANTS);
		this.setCreativeTab(mod_LavaCow.TAB_ITEMS);
        this.setDefaultState(this.blockState.getBaseState().withProperty(HATCH, Integer.valueOf(0)));
		this.setHardness(0.4F);
        this.setSoundType(SoundType.CLOTH);
        this.setTickRandomly(true);
	}
	
	private static boolean isOnSand(World world, BlockPos pos) {
		IBlockState below = world.getBlockState(pos.down());
		return below.getMaterial() == Material.SAND || below.getBlock() instanceof BlockSoulSand;
	}

	@Override
	public boolean canPlaceBlockAt(World world, BlockPos pos) {
		return super.canPlaceBlockAt(world, pos) && isOnSand(world, pos);
	}

	@Override
	public void neighborChanged(IBlockState state, World world, BlockPos pos, Block blockIn, BlockPos fromPos) {
		if (!world.isRemote && !isOnSand(world, pos)) {
			world.destroyBlock(pos, true);
		}
	}

	/**
	 * Grows and finally hatches into a baby Cactoid. Metadata only has room for a few stages, so each
	 * takes several random ticks; the whole growth takes about as long as in the newer versions.
	 */
	@Override
	public void updateTick(World world, BlockPos pos, IBlockState state, Random rand) {
		if (world.isRemote || !isOnSand(world, pos) || world.getDifficulty() == EnumDifficulty.PEACEFUL || rand.nextInt(3) != 0) {
			return;
		}

		int age = this.getAge(state);
		if (age < 2) {
			world.setBlockState(pos, state.withProperty(HATCH, Integer.valueOf(age + 1)), 2);
			return;
		}

		// Nether (Basalt Deltas) Variant
		boolean nether = world.provider.isNether() || world.getBlockState(pos.down()).getBlock() instanceof BlockSoulSand;

		world.setBlockToAir(pos);
		world.playEvent(2001, pos, Block.getStateId(state));
		EntityCactoid cactoid = new EntityCactoid(world);
		cactoid.setGrowingAge(-24000);
		cactoid.setLocationAndAngles((double)pos.getX() + 0.5D, (double)pos.getY(), (double)pos.getZ() + 0.5D, 0.0F, 0.0F);
		if (nether) {
			cactoid.setSkin(3);
		}

		world.spawnEntity(cactoid);
		cactoid.playSound(FishItems.ENTITY_CACTYRANT_GROW, 1.0F, 1.0F / (rand.nextFloat() * 0.4F + 0.8F));
	}
	
	@Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }
	
	@Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }
	
    @Override
    public int quantityDropped(Random random) {
        return 0;
    }
    
    @Override
    protected boolean canSilkHarvest() {
        return true;
    }
	
	@Override
	public Block.EnumOffsetType getOffsetType() {
		return Block.EnumOffsetType.XZ;
	}
	
	@Nonnull
	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos) {
		return SPROUT_AABB.offset(state.getOffset(world, pos));
	}
	
    protected int getAge(IBlockState state) {
        return ((Integer)state.getValue(HATCH)).intValue();
    }
	
    @Override
    public int getMetaFromState(IBlockState state) {
        return this.getAge(state);
    }
    
    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(HATCH, Integer.valueOf(Math.min(meta, 2)));
    }
	
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, HATCH);
    }
}
