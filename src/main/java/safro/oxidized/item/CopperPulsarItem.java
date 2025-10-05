package safro.oxidized.item;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import safro.oxidized.Oxidized;
import safro.oxidized.registry.ItemRegistry;

import java.util.List;

public class CopperPulsarItem extends Item {
    public CopperPulsarItem(Settings settings) {
        super(settings);
    }

    @Override
    public void inventoryTick(ItemStack stack, @NotNull ServerWorld world, Entity entity, @Nullable EquipmentSlot slot) {
        if (world.isClient() || !this.isActive(stack)) return;
        var player = (ServerPlayerEntity) entity;
        var box = player.getBoundingBox().expand(Oxidized.CONFIG.pulsar_reach);
        var entityItems = player.getEntityWorld().getEntitiesByClass(ItemEntity.class, box, EntityPredicates.VALID_ENTITY);
        for (var item : entityItems) item.onPlayerCollision(player);
        var entityXP = player.getEntityWorld().getEntitiesByClass(ExperienceOrbEntity.class, box, EntityPredicates.VALID_ENTITY);
        for (var xp : entityXP) xp.onPlayerCollision(player);
    }

    @Override
    public ActionResult use(@NotNull World world, @NotNull PlayerEntity user, Hand hand) {
        var pulsar = user.getStackInHand(hand);
        if (!world.isClient() && !user.isSneaking()) {
            this.toggle(pulsar);
            var status = this.isActive(pulsar) ? "Active" : "Inactive";
            user.sendMessage(Text.of("§6Pulsar is now: " + status), false);
        }
        return ActionResult.SUCCESS;
    }

    public boolean isActive(@NotNull ItemStack stack) {
        return Boolean.TRUE.equals(stack.get(ItemRegistry.POWERED));
    }

    public void toggle(@NotNull ItemStack stack) {
        stack.set(ItemRegistry.POWERED, !this.isActive(stack));
    }
}
