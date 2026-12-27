package com.Fishmod.fur.block;

import com.Fishmod.fur.entities.tameable.CactoidEntity;
import com.Fishmod.fur.init.FUREntityRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CactoidSproutBlock extends Block {
	private static final VoxelShape SPROUT_AABB = Block.box(3.0D, 0.0D, 3.0D, 12.0D, 7.0D, 12.0D);
	public static final IntegerProperty HATCH = BlockStateProperties.AGE_25;
	/** Hatches on the ninth random tick, about 10 minutes on average. */
	private static final int STAGES_PER_TICK = 3;
	
	public CactoidSproutBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(HATCH, Integer.valueOf(0)));
	}
	
	protected boolean mayPlaceOn(BlockState blockstate, BlockGetter getter, BlockPos pos) {
		return blockstate.is(BlockTags.SAND) || blockstate.getBlock().equals(Blocks.SOUL_SAND);
	}
	   
	@Override
	public boolean canSurvive(BlockState blockstate, LevelReader level, BlockPos pos) {
		return this.mayPlaceOn(level.getBlockState(pos.below()), level, pos.below());
	}

	@Override
	public BlockState updateShape(BlockState blockstate, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
		return direction == Direction.DOWN && !blockstate.canSurvive(level, pos)
				? Blocks.AIR.defaultBlockState()
				: super.updateShape(blockstate, direction, neighborState, level, pos, neighborPos);
	}

	/** Grows a few stages per random tick and hatches into a baby Cactoid once fully grown. */
	@Override
	public void randomTick(BlockState blockstate, ServerLevel worldIn, BlockPos pos, RandomSource rand) {
		if (!blockstate.canSurvive(worldIn, pos) || worldIn.getDifficulty() == Difficulty.PEACEFUL) {
			return;
		}

		int i = blockstate.getValue(HATCH) + STAGES_PER_TICK;
		if (i <= BlockStateProperties.MAX_AGE_25) {
			worldIn.setBlock(pos, blockstate.setValue(HATCH, Integer.valueOf(i)), 2);
			return;
		}

		CactoidEntity cactoidentity = FUREntityRegistry.CACTOID.get().create(worldIn);
		if (cactoidentity == null) {
			return;
		}

		boolean nether = worldIn.getBiome(pos).containsTag(BiomeTags.IS_NETHER) || worldIn.getBlockState(pos.below()).is(Blocks.SOUL_SAND);

		worldIn.removeBlock(pos, false);
		worldIn.levelEvent(2001, pos, Block.getId(blockstate));
		cactoidentity.moveTo((double)pos.getX() + 0.5D, (double)pos.getY(), (double)pos.getZ() + 0.5D, 0.0F, 0.0F);
		cactoidentity.finalizeSpawn(worldIn, worldIn.getCurrentDifficultyAt(pos), MobSpawnType.BREEDING, null, null);
		cactoidentity.setAge(-24000);
		if (nether) {
			cactoidentity.setSkin(3);
		}

		worldIn.addFreshEntity(cactoidentity);
		cactoidentity.playSound(SoundEvents.BEE_POLLINATE, 1.0F, 1.0F / (rand.nextFloat() * 0.4F + 0.8F));
	}
	
	@Override
	public VoxelShape getShape(BlockState blockstate, BlockGetter getter, BlockPos pos, CollisionContext context) {
		Vec3 vector3d = blockstate.getOffset(getter, pos);
		return SPROUT_AABB.move(vector3d.x(), vector3d.y(), vector3d.z());
	}
	
	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(HATCH);
	}
}
