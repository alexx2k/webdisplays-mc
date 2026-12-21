package net.montoyo.wd.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A one-pixel-thick screen. FACING points away from the supporting block.
 * Place all panels of a multiblock against the same surface.
 */
public class ScreenThinBlock extends ScreenBlock {
    public static final EnumProperty<Direction> FACING = EnumProperty.create("facing", Direction.class, Direction.values());

    private static final VoxelShape SHAPE_DOWN  = Block.box(0, 15, 0, 16, 16, 16); // mounted on ceiling
    private static final VoxelShape SHAPE_UP    = Block.box(0,  0, 0, 16,  1, 16); // mounted on floor
    private static final VoxelShape SHAPE_NORTH = Block.box(0, 0, 15, 16, 16, 16); // mounted on south wall (facing north)
    private static final VoxelShape SHAPE_SOUTH = Block.box(0, 0,  0, 16, 16,  1);
    private static final VoxelShape SHAPE_WEST  = Block.box(15, 0, 0, 16, 16, 16);
    private static final VoxelShape SHAPE_EAST  = Block.box(0,  0, 0,  1, 16, 16);


    public ScreenThinBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState()
                .setValue(hasTE, false)
                .setValue(emitting, false)
                .setValue(FACING, Direction.NORTH));
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getClickedFace());
    }

    @Override
    @NotNull
    public VoxelShape getShape(BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext ctx) {
        return switch (state.getValue(FACING)) {
            case DOWN -> SHAPE_DOWN;
            case UP -> SHAPE_UP;
            case NORTH -> SHAPE_NORTH;
            case SOUTH -> SHAPE_SOUTH;
            case WEST -> SHAPE_WEST;
            case EAST -> SHAPE_EAST;
        };
    }

    @Override
    @NotNull
    public VoxelShape getCollisionShape(BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext ctx) {
        return getShape(state, level, pos, ctx);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(hasTE, emitting, FACING);
    }
}
