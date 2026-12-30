package com.Fishmod.fur.block;

import javax.annotation.Nullable;

import org.joml.Vector3f;

import com.Fishmod.fur.entities.ShroomLordEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * Carpet that lights up in an outward-rippling wave when stepped on. Each lit tile gives a redstone signal,
 * 15 where the wave started and 1 less per tile travelled, so the strength tells how far away the step was.
 * The wave ends where the strength runs out. It also carries whether a player caused it, which Shroom Lords
 * follow (see TrackVeilRippleGoal).
 */
public class MycelialVeinBlock extends CarpetBlock {
    /** 0 = idle, 1 = lighting up, 2 = fully lit, 3 = fading, 4 = resting (dark, and can't be woken). */
    public static final IntegerProperty PHASE = IntegerProperty.create("phase", 0, 4);
    /** Signal strength while lit, 0 otherwise. */
    public static final IntegerProperty POWER = BlockStateProperties.POWER;
    /** Whether the wave lighting this tile was started by a player. */
    public static final BooleanProperty PLAYER = BooleanProperty.create("player");
    private static final int MAX_POWER = 15;
    /** Ticks per tile. Constant, so that the wave always arrives by the shortest path and POWER matches the distance. */
    private static final int HOP_TICKS = 7;
    private static final int REST_TICKS = 40;
    private static final DustParticleOptions SPORE = new DustParticleOptions(new Vector3f(0.0F, 0.995F, 0.982F), 0.75F);

    public MycelialVeinBlock(BlockBehaviour.Properties properties) {
        super(properties.lightLevel(state -> {
                    int phase = state.getValue(PHASE);
                    return switch (phase) {
                        case 1 -> 3; 
                        case 2 -> 5;
                        default -> 0;
                    };
                })
        );

        this.registerDefaultState(this.stateDefinition.any().setValue(PHASE, 0).setValue(POWER, 0).setValue(PLAYER, false));
    }
    
    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!level.isClientSide && entity instanceof LivingEntity && state.getValue(PHASE) == 0 && disturbs(entity)) {
            activate((ServerLevel) level, pos, state, MAX_POWER, isHuntable(entity));
        }

        super.entityInside(state, level, pos, entity);
    }

    /** Sneaking players leave the carpet alone, and so do Shroom Lords: their own waves would drown out the ones they track. */
    private static boolean disturbs(Entity entity) {
        return !(entity instanceof ShroomLordEntity) && !(entity instanceof Player && entity.isSteppingCarefully());
    }

    /** A survival or adventure player, on foot or steering a mount. */
    private static boolean isHuntable(Entity entity) {
        Entity walker = entity.getControllingPassenger() instanceof Player rider ? rider : entity;
        return walker instanceof Player player && !player.isCreative() && !player.isSpectator();
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int phase = state.getValue(PHASE);

        if (phase == 0) {
            // Woken by a neighboring vein's wave (see activate()) rather than direct entity contact.
            BlockState source = strongestNeighbor(level, pos);
            if (source != null) {
                activate(level, pos, state, source.getValue(POWER) - 1, source.getValue(PLAYER));
            }
        } else if (phase == 1) {
            level.sendParticles(SPORE, pos.getX() + 0.5D, pos.getY() + 0.05D, pos.getZ() + 0.5D, 4, 0.2D, 0.0D, 0.2D, 0.01D);
            level.setBlock(pos, state.setValue(PHASE, 2), Block.UPDATE_CLIENTS);
            level.scheduleTick(pos, this, 30);
        } else if (phase == 2) {
            level.setBlock(pos, state.setValue(PHASE, 3).setValue(POWER, 0).setValue(PLAYER, false), Block.UPDATE_ALL);
            level.updateNeighborsAt(pos.below(), this);
            level.scheduleTick(pos, this, 10);
        } else if (phase == 3) {
            level.setBlock(pos, state.setValue(PHASE, 4), Block.UPDATE_CLIENTS);
            level.scheduleTick(pos, this, REST_TICKS);
        } else {
            level.setBlock(pos, state.setValue(PHASE, 0), Block.UPDATE_CLIENTS);
            // A wave that reached this tile while it was resting still gets through.
            if (strongestNeighbor(level, pos) != null) {
                level.scheduleTick(pos, this, HOP_TICKS);
            }
        }
    }

    /**
     * Lights this vein up and nudges any idle neighboring vein to catch the wave a few ticks later. Always
     * terminates, since every hop costs one point of power.
     */
    private void activate(ServerLevel level, BlockPos pos, BlockState state, int power, boolean player) {
        level.setBlock(pos, state.setValue(PHASE, 1).setValue(POWER, power).setValue(PLAYER, player), Block.UPDATE_ALL);
        level.updateNeighborsAt(pos.below(), this);
        level.scheduleTick(pos, this, 10);

        if (power > 1) {
            for (BlockPos neighborPos : neighbors(pos)) {
                BlockState neighborState = level.getBlockState(neighborPos);
                if (neighborState.is(this) && neighborState.getValue(PHASE) == 0) {
                    level.scheduleTick(neighborPos.immutable(), this, HOP_TICKS);
                }
            }
        }
    }

    /** The strongest lit neighbor that can still pass its wave on, player-made ones first; null if there is none. */
    @Nullable
    private BlockState strongestNeighbor(ServerLevel level, BlockPos pos) {
        BlockState strongest = null;
        int best = 0;
        for (BlockPos neighborPos : neighbors(pos)) {
            BlockState neighborState = level.getBlockState(neighborPos);
            if (neighborState.is(this) && neighborState.getValue(POWER) > 1) {
                int score = neighborState.getValue(POWER) * 2 + (neighborState.getValue(PLAYER) ? 1 : 0);
                if (score > best) {
                    best = score;
                    strongest = neighborState;
                }
            }
        }
        return strongest;
    }

    /** The surrounding tiles, diagonals included, up to one block higher or lower so the wave can follow stairs. */
    private static Iterable<BlockPos> neighbors(BlockPos pos) {
        return BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1));
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(POWER);
    }

    /** Strongly powers the block underneath, so redstone can be hidden below the carpet. */
    @Override
    public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return direction == Direction.UP ? this.getSignal(state, level, pos, direction) : 0;
    }

    /** Vanilla only updates the direct neighbors of a removed block, not those of the powered block below. */
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!isMoving && !state.is(newState.getBlock()) && state.getValue(POWER) > 0) {
            level.updateNeighborsAt(pos, this);
            level.updateNeighborsAt(pos.below(), this);
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PHASE, POWER, PLAYER);
    }
}
