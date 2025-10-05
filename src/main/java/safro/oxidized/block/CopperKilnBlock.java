package safro.oxidized.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.AbstractFurnaceBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import safro.oxidized.block.entity.CopperKilnBlockEntity;
import safro.oxidized.registry.BlockRegistry;

public class CopperKilnBlock extends AbstractFurnaceBlock {
    public static final MapCodec<CopperKilnBlock> CODEC = createCodec(CopperKilnBlock::new);

    public CopperKilnBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected MapCodec<? extends CopperKilnBlock> getCodec() {
        return CODEC;
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new CopperKilnBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return validateTicker(world, type, BlockRegistry.COPPER_KILN_BLOCK_ENTITY);
    }

    @Override
    public void openScreen(@NotNull World world, BlockPos pos, PlayerEntity player) {
        if (!(world.getBlockEntity(pos) instanceof CopperKilnBlockEntity kiln)) return;
        player.openHandledScreen(kiln);
        player.incrementStat(Stats.INTERACT_WITH_FURNACE);
    }

    @Override
    public void randomDisplayTick(@NotNull BlockState state, World world, BlockPos pos, Random random) {
        if (!state.get(LIT)) return;
        var x = pos.getX() + 0.5d;
        var y = pos.getY();
        var z = pos.getZ() + 0.5d;
        if (random.nextDouble() < 0.1D) world.playSoundClient(x, y, z, SoundEvents.BLOCK_SMOKER_SMOKE, SoundCategory.BLOCKS, 1.0F, 1.0F, false);
        world.addParticleClient(ParticleTypes.SMOKE, x, y + 1.1D, z, 0.0D, 0.0D, 0.0D);
    }
}