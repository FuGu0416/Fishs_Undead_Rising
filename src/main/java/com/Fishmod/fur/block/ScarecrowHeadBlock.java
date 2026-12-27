package com.Fishmod.fur.block;

import com.Fishmod.fur.init.FURBlockEntityRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ScarecrowHeadBlock extends BaseEntityBlock implements Equipable {
	public final ScarecrowHeadBlock.Types type;
	public static final int MAX = RotationSegment.getMaxSegmentIndex();
	private static final int ROTATIONS = MAX + 1;
	public static final IntegerProperty ROTATION = BlockStateProperties.ROTATION_16;
	protected static final VoxelShape SHAPE = Block.box(4.0D, 0.0D, 4.0D, 12.0D, 8.0D, 12.0D);
	   
    public ScarecrowHeadBlock(ScarecrowHeadBlock.Types typeIn, BlockBehaviour.Properties propertiesIn) {
        super(propertiesIn);
        this.type = typeIn;
        this.registerDefaultState(this.stateDefinition.any().setValue(ROTATION, Integer.valueOf(0)));
    }

    public VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
        return SHAPE;
	}

	public VoxelShape getOcclusionShape(BlockState state, BlockGetter getter, BlockPos pos) {
		return Shapes.empty();
	}

	public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(ROTATION, Integer.valueOf(RotationSegment.convertToSegment(context.getRotation())));
	}

	public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(ROTATION, Integer.valueOf(rotation.rotate(state.getValue(ROTATION), ROTATIONS)));
	}

	public BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(ROTATION, Integer.valueOf(mirror.mirror(state.getValue(ROTATION), ROTATIONS)));
	}

	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ROTATION);
	}
     
	@Override
	public BlockEntity newBlockEntity(BlockPos Pos, BlockState State) {
		return switch (this.type) {
			case SCARECROW_STRAW -> FURBlockEntityRegistry.SCARECROWHEAD_STRAW.get().create(Pos, State);
			case SCARECROW_PLAGUE -> FURBlockEntityRegistry.SCARECROWHEAD_PLAGUE.get().create(Pos, State);
			default -> FURBlockEntityRegistry.SCARECROWHEAD_COMMON.get().create(Pos, State);
		};
	}
	
	public boolean isPathfindable(BlockState state, BlockGetter getter, BlockPos pos, PathComputationType type) {
		return false;
	}

	public EquipmentSlot getEquipmentSlot() {
		return EquipmentSlot.HEAD;
	}
   
    public interface Type {
    }
    
    public static enum Types implements ScarecrowHeadBlock.Type {
    	SCARECROW_COMMON,
    	SCARECROW_STRAW,
    	SCARECROW_PLAGUE;
	}
}
