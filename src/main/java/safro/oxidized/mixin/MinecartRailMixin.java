package safro.oxidized.mixin;


import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import safro.oxidized.block.CopperRailBlock;

@Mixin(AbstractMinecartEntity.class)
public abstract class MinecartRailMixin extends Entity {
    public MinecartRailMixin(EntityType<?> type, World world) {
        super(type, world);
    }

    @Inject(method = "moveOnRail", at = @At("HEAD"), cancellable = true)
    protected void moveOnRail(ServerWorld world, CallbackInfo ci) {
        var state = this.getEntityWorld().getBlockState(this.getBlockPos());
        if (state.getBlock() instanceof CopperRailBlock rail) rail.onMoveOnRail(world, this.getBlockPos(), state, (AbstractMinecartEntity) (Object) this);
    }
}