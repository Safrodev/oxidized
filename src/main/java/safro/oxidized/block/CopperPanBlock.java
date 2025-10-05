package safro.oxidized.block;

import net.minecraft.block.*;
import net.minecraft.entity.ItemEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.tick.ScheduledTickView;
import org.jetbrains.annotations.NotNull;
import safro.oxidized.Oxidized;

public class CopperPanBlock extends Block implements Waterloggable {
    public static final IntProperty PANNED = Properties.HATCH;
    public static final BooleanProperty WATERLOGGED = Properties.WATERLOGGED;
    private static final VoxelShape SHAPE = createCuboidShape(0.0D, 0.0D, 0.0D, 16.0D, 5.0D, 16.0D);

    public CopperPanBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(PANNED, 0).with(WATERLOGGED, false));
    }

    @Override
    public void randomTick(@NotNull BlockState state, ServerWorld world, BlockPos pos, Random random) {
        int panned = state.get(PANNED);
        var range = 0.55F;
        if (!state.getFluidState().isIn(FluidTags.WATER) || !isSpecialBlockBelow(world, pos)) return;
        if (panned < 2) {
            world.setBlockState(pos, state.with(PANNED, panned + 1), 2);
        } else {
            if (Oxidized.CONFIG.enable_copper_pan_sound) world.playSound(null, pos, SoundEvents.ENTITY_FISHING_BOBBER_SPLASH, SoundCategory.BLOCKS, 0.4F, 0.9F + random.nextFloat() * 0.2F);
            var d = (double)(world.random.nextFloat() * range) + (1-range)/2;
            var e = 0.66000000238418579D;
            var g = (double)(world.random.nextFloat() * range) + (1-range)/2;
            var itemEntity = new ItemEntity(world, (double)pos.getX() + d, (double)pos.getY() + e, (double)pos.getZ() + g, new ItemStack(getPannedItem(random)));
            itemEntity.setToDefaultPickupDelay();
            world.spawnEntity(itemEntity);
        }
    }

    public Item getPannedItem(@NotNull Random random) {
        if (random.nextFloat() <= Oxidized.CONFIG.iron_nugget_chance) {
            return Items.IRON_NUGGET;
        } else if (random.nextFloat() <= Oxidized.CONFIG.gold_nugget_chance) {
            return Items.GOLD_NUGGET;
        } else if (random.nextFloat() <= Oxidized.CONFIG.sand_chance) {
            return Items.SAND;
        } else if (random.nextFloat() <= Oxidized.CONFIG.emerald_chance) {
            return Items.EMERALD;
        } else if (random.nextFloat() <= Oxidized.CONFIG.gravel_chance) {
            return Items.GRAVEL;
        } else {
            return Items.CLAY_BALL;
        }
    }

    public static boolean isSpecialBlockBelow(BlockView world, @NotNull BlockPos pos) {
        return isBlock(world, pos.down());
    }

    public static boolean isBlock(@NotNull BlockView world, BlockPos pos) {
        return world.getBlockState(pos).isIn(BlockTags.SAND) || world.getBlockState(pos).isOf(Blocks.GRAVEL);
    }

    @Override
    public FluidState getFluidState(@NotNull BlockState state) {
        return state.get(WATERLOGGED) ? Fluids.WATER.getStill(false) : super.getFluidState(state);
    }

    @Override
    public BlockState getPlacementState(@NotNull ItemPlacementContext ctx) {
        var fluidState = ctx.getWorld().getFluidState(ctx.getBlockPos());
        return this.getDefaultState().with(WATERLOGGED, fluidState.getFluid() == Fluids.WATER);
    }

    @Override
    protected BlockState getStateForNeighborUpdate(BlockState state, WorldView world, ScheduledTickView tickView, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, Random random) {
        if (world instanceof ServerWorld serverWorld && state.get(WATERLOGGED)) serverWorld.scheduleFluidTick(pos, Fluids.WATER, Fluids.WATER.getTickRate(world));
        return super.getStateForNeighborUpdate(state, world, tickView, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    @Override
    public void appendProperties(StateManager.@NotNull Builder<Block, BlockState> builder) {
        builder.add(PANNED);
        builder.add(WATERLOGGED);
        super.appendProperties(builder);
    }
}