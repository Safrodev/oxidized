package safro.oxidized.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.RailShape;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.state.property.Property;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;
import safro.oxidized.Oxidized;
import safro.oxidized.mixin.MinecartEntityAccessor;
import safro.oxidized.util.MinecartHandler;

public class CopperRailBlock extends AbstractRailBlock {
    public static final MapCodec<CopperRailBlock> CODEC = createCodec(CopperRailBlock::new);
    public static final EnumProperty<RailShape> SHAPE = Properties.STRAIGHT_RAIL_SHAPE;
    public static final BooleanProperty POWERED = Properties.POWERED;

    public CopperRailBlock(AbstractBlock.Settings settings) {
        super(true, settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(SHAPE, RailShape.NORTH_SOUTH).with(POWERED, false).with(WATERLOGGED, false));
    }

    public void onMoveOnRail(ServerWorld world, BlockPos pos, @NotNull BlockState state, AbstractMinecartEntity minecart) {
        if (!state.get(POWERED)) {
            var slowDownScaler = 0.25D;
            minecart.setVelocity(minecart.getVelocity().multiply(slowDownScaler, 1.0D, slowDownScaler));
            return;
        }
        var railShape = state.get(this.getShapeProperty());
        var velocity = minecart.getVelocity();
        var speed = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
        if (speed > 0.01D) {
            minecart.setVelocity(velocity.normalize().multiply(((MinecartEntityAccessor) minecart).invokeGetMaxOffRailSpeed(world) * 10D));
        } else {
            MinecartHandler.handleBlockHit(pos, minecart, railShape);
        }
    }

    public boolean isPoweredByOtherRails(World world, BlockPos pos, BlockState state, boolean bl, int distance) {
        if (distance >= Oxidized.CONFIG.copper_rail_range) {
            return false;
        } else {
            var i = pos.getX();
            var j = pos.getY();
            var k = pos.getZ();
            var bl2 = true;
            var railShape = state.get(SHAPE);
            switch(railShape) {
                case NORTH_SOUTH:
                    if (bl) {
                        ++k;
                    } else {
                        --k;
                    }
                    break;
                case EAST_WEST:
                    if (bl) {
                        --i;
                    } else {
                        ++i;
                    }
                    break;
                case ASCENDING_EAST:
                    if (bl) {
                        --i;
                    } else {
                        ++i;
                        ++j;
                        bl2 = false;
                    }
                    railShape = RailShape.EAST_WEST;
                    break;
                case ASCENDING_WEST:
                    if (bl) {
                        --i;
                        ++j;
                        bl2 = false;
                    } else {
                        ++i;
                    }
                    railShape = RailShape.EAST_WEST;
                    break;
                case ASCENDING_NORTH:
                    if (bl) {
                        ++k;
                    } else {
                        --k;
                        ++j;
                        bl2 = false;
                    }
                    railShape = RailShape.NORTH_SOUTH;
                    break;
                case ASCENDING_SOUTH:
                    if (bl) {
                        ++k;
                        ++j;
                        bl2 = false;
                    } else {
                        --k;
                    }
                    railShape = RailShape.NORTH_SOUTH;
            }
            if (this.isPoweredByOtherRails(world, new BlockPos(i, j, k), bl, distance, railShape)) {
                return true;
            } else {
                return bl2 && this.isPoweredByOtherRails(world, new BlockPos(i, j - 1, k), bl, distance, railShape);
            }
        }
    }

    public boolean isPoweredByOtherRails(@NotNull World world, BlockPos pos, boolean bl, int distance, RailShape shape) {
        var blockState = world.getBlockState(pos);
        if (!blockState.isOf(this)) return false;
        var railShape = blockState.get(SHAPE);
        if (shape == RailShape.EAST_WEST && (railShape == RailShape.NORTH_SOUTH || railShape == RailShape.ASCENDING_NORTH || railShape == RailShape.ASCENDING_SOUTH)) return false;
        if (shape == RailShape.NORTH_SOUTH && (railShape == RailShape.EAST_WEST || railShape == RailShape.ASCENDING_EAST || railShape == RailShape.ASCENDING_WEST)) return false;
        if (blockState.get(POWERED)) return world.isReceivingRedstonePower(pos) || this.isPoweredByOtherRails(world, pos, blockState, bl, distance + 1);
        return false;
    }

    @Override
    protected MapCodec<? extends AbstractRailBlock> getCodec() {
        return CODEC;
    }

    @Override
    public void updateBlockState(@NotNull BlockState state, @NotNull World world, BlockPos pos, Block neighbor) {
        boolean bl = state.get(POWERED);
        var bl2 = world.isReceivingRedstonePower(pos) || this.isPoweredByOtherRails(world, pos, state, true, 0) || this.isPoweredByOtherRails(world, pos, state, false, 0);
        if (bl2 == bl) return;
        world.setBlockState(pos, state.with(POWERED, bl2), NOTIFY_ALL);
        world.updateNeighbors(pos.down(), this);
        if (state.get(SHAPE).isAscending()) world.updateNeighbors(pos.up(), this);
    }

    @Override
    public Property<RailShape> getShapeProperty() {
        return SHAPE;
    }

    @Override
    public BlockState rotate(BlockState state, @NotNull BlockRotation rotation) {
        switch(rotation) {
            case CLOCKWISE_180:
                switch (state.get(SHAPE)) {
                    case ASCENDING_EAST -> state.with(SHAPE, RailShape.ASCENDING_WEST);
                    case ASCENDING_WEST -> state.with(SHAPE, RailShape.ASCENDING_EAST);
                    case ASCENDING_NORTH -> state.with(SHAPE, RailShape.ASCENDING_SOUTH);
                    case ASCENDING_SOUTH -> state.with(SHAPE, RailShape.ASCENDING_NORTH);
                    case SOUTH_EAST -> state.with(SHAPE, RailShape.NORTH_WEST);
                    case SOUTH_WEST -> state.with(SHAPE, RailShape.NORTH_EAST);
                    case NORTH_WEST -> state.with(SHAPE, RailShape.SOUTH_EAST);
                    case NORTH_EAST -> state.with(SHAPE, RailShape.SOUTH_WEST);
                }
            case COUNTERCLOCKWISE_90:
                return switch (state.get(SHAPE)) {
                    case NORTH_SOUTH -> state.with(SHAPE, RailShape.EAST_WEST);
                    case EAST_WEST -> state.with(SHAPE, RailShape.NORTH_SOUTH);
                    case ASCENDING_EAST -> state.with(SHAPE, RailShape.ASCENDING_NORTH);
                    case ASCENDING_WEST -> state.with(SHAPE, RailShape.ASCENDING_SOUTH);
                    case ASCENDING_NORTH -> state.with(SHAPE, RailShape.ASCENDING_WEST);
                    case ASCENDING_SOUTH -> state.with(SHAPE, RailShape.ASCENDING_EAST);
                    case SOUTH_EAST -> state.with(SHAPE, RailShape.NORTH_EAST);
                    case SOUTH_WEST -> state.with(SHAPE, RailShape.SOUTH_EAST);
                    case NORTH_WEST -> state.with(SHAPE, RailShape.SOUTH_WEST);
                    case NORTH_EAST -> state.with(SHAPE, RailShape.NORTH_WEST);
                };
            case CLOCKWISE_90:
                return switch (state.get(SHAPE)) {
                    case NORTH_SOUTH -> state.with(SHAPE, RailShape.EAST_WEST);
                    case EAST_WEST -> state.with(SHAPE, RailShape.NORTH_SOUTH);
                    case ASCENDING_EAST -> state.with(SHAPE, RailShape.ASCENDING_SOUTH);
                    case ASCENDING_WEST -> state.with(SHAPE, RailShape.ASCENDING_NORTH);
                    case ASCENDING_NORTH -> state.with(SHAPE, RailShape.ASCENDING_EAST);
                    case ASCENDING_SOUTH -> state.with(SHAPE, RailShape.ASCENDING_WEST);
                    case SOUTH_EAST -> state.with(SHAPE, RailShape.SOUTH_WEST);
                    case SOUTH_WEST -> state.with(SHAPE, RailShape.NORTH_WEST);
                    case NORTH_WEST -> state.with(SHAPE, RailShape.NORTH_EAST);
                    case NORTH_EAST -> state.with(SHAPE, RailShape.SOUTH_EAST);
                };
            default:
                return state;
        }
    }

    @Override
    public BlockState mirror(@NotNull BlockState state, @NotNull BlockMirror mirror) {
        var railShape = state.get(SHAPE);
        return switch (mirror) {
            case LEFT_RIGHT -> switch (railShape) {
                case ASCENDING_NORTH -> state.with(SHAPE, RailShape.ASCENDING_SOUTH);
                case ASCENDING_SOUTH -> state.with(SHAPE, RailShape.ASCENDING_NORTH);
                case SOUTH_EAST -> state.with(SHAPE, RailShape.NORTH_EAST);
                case SOUTH_WEST -> state.with(SHAPE, RailShape.NORTH_WEST);
                case NORTH_WEST -> state.with(SHAPE, RailShape.SOUTH_WEST);
                case NORTH_EAST -> state.with(SHAPE, RailShape.SOUTH_EAST);
                default -> super.mirror(state, mirror);
            };
            case FRONT_BACK -> switch (railShape) {
                case ASCENDING_EAST -> state.with(SHAPE, RailShape.ASCENDING_WEST);
                case ASCENDING_WEST -> state.with(SHAPE, RailShape.ASCENDING_EAST);
                case SOUTH_EAST -> state.with(SHAPE, RailShape.SOUTH_WEST);
                case SOUTH_WEST -> state.with(SHAPE, RailShape.SOUTH_EAST);
                case NORTH_WEST -> state.with(SHAPE, RailShape.NORTH_EAST);
                case NORTH_EAST -> state.with(SHAPE, RailShape.NORTH_WEST);
                default -> super.mirror(state, mirror);
            };
            default -> super.mirror(state, mirror);
        };
    }

    @Override
    public void appendProperties(StateManager.@NotNull Builder<Block, BlockState> builder) {
        builder.add(SHAPE, POWERED, WATERLOGGED);
    }
}