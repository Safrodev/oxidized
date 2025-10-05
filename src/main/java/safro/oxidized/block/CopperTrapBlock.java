package safro.oxidized.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCollisionHandler;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.block.WireOrientation;
import net.minecraft.world.event.GameEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import safro.oxidized.Oxidized;

public class CopperTrapBlock extends Block {
    public static final RegistryKey<DamageType> TRAP = RegistryKey.of(RegistryKeys.DAMAGE_TYPE, Oxidized.id("trap"));
    public static final BooleanProperty CLOSED = BooleanProperty.of("closed");
    protected static final VoxelShape SHAPE = createCuboidShape(2, 0, 1, 14, 2, 15);

    public CopperTrapBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(CLOSED, false));
    }

    @Override
    public ActionResult onUse(BlockState state, @NotNull World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient()) {
            if (state.get(CLOSED)) {
                world.setBlockState(pos, state.with(CLOSED, false), 3);
            } else {
                world.setBlockState(pos, state.with(CLOSED, true), 3);
            }
        }
        world.playSound(null, pos, SoundEvents.BLOCK_COPPER_HIT, SoundCategory.BLOCKS, 1.0F, 1.0F);
        world.emitGameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        return ActionResult.SUCCESS;
    }

    @Override
    protected void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity, EntityCollisionHandler handler) {
        if (!(entity instanceof LivingEntity) || entity.canAvoidTraps()) return;
        if (state.get(CLOSED)) return;
        if (world.isClient() || (entity.lastRenderX == entity.getX() && entity.lastRenderZ == entity.getZ())) return;
        var d = Math.abs(entity.getX() - entity.lastRenderX);
        var e = Math.abs(entity.getZ() - entity.lastRenderZ);
        if (d >= 0.003000000026077032D || e >= 0.003000000026077032D) entity.damage((ServerWorld) world, world.getDamageSources().create(TRAP), 5.0F);
        this.schedule(state, world, pos);
    }

    @Override
    protected void appendProperties(StateManager.@NotNull Builder<Block, BlockState> builder) {
        builder.add(CLOSED);
        super.appendProperties(builder);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    public void schedule(@NotNull BlockState state, @NotNull World world, BlockPos pos) {
        world.setBlockState(pos, state.with(CLOSED, true), 3);
        world.scheduleBlockTick(pos, this, 60);
        world.updateNeighbors(pos, this);
    }

    @Override
    public void scheduledTick(@NotNull BlockState state, ServerWorld world, BlockPos pos, Random random) {
        if (state.get(CLOSED)) {
            world.setBlockState(pos, state.with(CLOSED, false));
            world.updateNeighbors(pos, this);
        }
    }

    @Override
    public BlockState getPlacementState(@NotNull ItemPlacementContext ctx) {
        return this.getDefaultState().with(CLOSED, ctx.getWorld().isReceivingRedstonePower(ctx.getBlockPos()));
    }

    @Override
    protected void neighborUpdate(BlockState state, @NotNull World world, BlockPos pos, Block sourceBlock, @Nullable WireOrientation wireOrientation, boolean notify) {
        if (!world.isClient()) world.setBlockState(pos, state.with(CLOSED, world.isReceivingRedstonePower(pos)));
    }

    public static boolean isClosed(@NotNull BlockState state) {
        return state.get(CLOSED);
    }
}