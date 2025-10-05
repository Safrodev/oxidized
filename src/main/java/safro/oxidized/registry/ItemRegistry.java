package safro.oxidized.registry;

import com.mojang.serialization.Codec;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.item.*;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.text.Text;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;
import safro.oxidized.Oxidized;
import safro.oxidized.item.BarometerItem;
import safro.oxidized.item.CopperPulsarItem;

import java.util.List;
import java.util.function.Function;
import java.util.function.UnaryOperator;

public class ItemRegistry {
    public static final TagKey<Item> ROSE_GOLD_TOOL_MATERIALS = TagKey.of(RegistryKeys.ITEM, Oxidized.id("wooden_tool_materials"));
    public static final ToolMaterial ROSE_GOLD = new ToolMaterial(BlockTags.INCORRECT_FOR_GOLD_TOOL, 250, 12f, 0f, 22, ROSE_GOLD_TOOL_MATERIALS);
    public static final ComponentType<Boolean> POWERED = registerComponent(Oxidized.id("powered"), builder -> builder.codec(Codec.BOOL).packetCodec(PacketCodecs.BOOLEAN));

    public static void init() {
        if (Oxidized.CONFIG.enable_copper_pulsar) registerItem(Oxidized.id("copper_pulsar"), CopperPulsarItem::new, new Item.Settings().maxCount(1));
        registerItem(Oxidized.id("copper_barometer"), BarometerItem::new, new Item.Settings().maxCount(1));
        if (Oxidized.CONFIG.enable_rose_gold_tools) {
            registerItem(Oxidized.id("rose_gold_upgrade_template"), ItemRegistry::createRoseGoldTemplate, new Item.Settings());
            registerItem(Oxidized.id("rose_gold_axe"), (settings) -> new AxeItem(ROSE_GOLD, 6f, -3f, settings), new Item.Settings());
            registerItem(Oxidized.id("rose_gold_hoe"), (settings) -> new HoeItem(ROSE_GOLD, 0, -3f, settings), new Item.Settings());
            registerItem(Oxidized.id("rose_gold_pickaxe"), (settings) -> new Item(settings.pickaxe(ROSE_GOLD, 1, -2.8f)), new Item.Settings());
            registerItem(Oxidized.id("rose_gold_shovel"), (settings) -> new ShovelItem(ROSE_GOLD, 1.5f, -3.0f, settings), new Item.Settings().maxCount(1));
            registerItem(Oxidized.id("rose_gold_sword"), (settings) -> new Item(settings.sword(ROSE_GOLD, 4, -2.4f)), new Item.Settings().maxCount(1));
        }
    }

    private static @NotNull SmithingTemplateItem createRoseGoldTemplate(Item.Settings settings) {
        return new SmithingTemplateItem(
                Text.translatable("text.oxidized.rose_gold_template_applies").formatted(Formatting.BLUE),
                Text.translatable("text.oxidized.rose_gold_template_ingredient").formatted(Formatting.BLUE),
                Text.translatable("text.oxidized.rose_gold_template.base_desc"),
                Text.translatable("text.oxidized.rose_gold_template.ing_desc"),
                List.of(Identifier.of("item/empty_slot_ingot")), List.of(Identifier.of("item/empty_slot_hoe"), Identifier.of("item/empty_slot_axe"), Identifier.of("item/empty_slot_sword"), Identifier.of("item/empty_slot_shovel"), Identifier.of("item/empty_slot_pickaxe")),
                settings);
    }

    public static Item registerItem(Identifier id, @NotNull Function<Item.Settings, Item> factory, Item.@NotNull Settings settings) {
        var key = RegistryKey.of(RegistryKeys.ITEM, id);
        var item = factory.apply(settings.registryKey(key));
        if (item instanceof BlockItem blockItem) blockItem.appendBlocks(Item.BLOCK_ITEMS, item);
        return Registry.register(Registries.ITEM, key, item);
    }

    private static <T> ComponentType<T> registerComponent(Identifier id, @NotNull UnaryOperator<ComponentType.Builder<T>> builderOperator) {
        return Registry.register(Registries.DATA_COMPONENT_TYPE, id, builderOperator.apply(ComponentType.builder()).build());
    }
}