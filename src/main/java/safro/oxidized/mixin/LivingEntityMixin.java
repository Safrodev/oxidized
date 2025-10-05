package safro.oxidized.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import safro.oxidized.block.CopperTrapBlock;
import safro.oxidized.registry.BlockRegistry;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void trapEntity(CallbackInfo ci) {
        var entity = (LivingEntity) (Object) this;
        if (!entity.getBlockStateAtPos().isOf(BlockRegistry.COPPER_TRAP)) return;
        if (!CopperTrapBlock.isClosed(entity.getBlockStateAtPos())) return;
        var v = entity.getEntityPos();
        entity.teleport(v.getX(), v.getY(), v.getZ(), false);
    }
}