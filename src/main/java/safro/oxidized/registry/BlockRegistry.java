package safro.oxidized.registry;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.registry.OxidizableBlocksRegistry;
import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.recipe.AbstractCookingRecipe;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.RecipeType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;
import safro.oxidized.Oxidized;
import safro.oxidized.block.*;
import safro.oxidized.block.entity.CopperKilnBlockEntity;
import safro.oxidized.block.screen.CopperKilnScreenHandler;
import safro.oxidized.recipe.CopperKilnRecipe;

import java.util.function.Function;

public class BlockRegistry {
    public static final Block COPPER_RAIL = register(Oxidized.id("copper_rail"), CopperRailBlock::new, AbstractBlock.Settings.create().mapColor(MapColor.CLEAR).nonOpaque().pistonBehavior(PistonBehavior.DESTROY).noCollision().strength(0.7F).sounds(BlockSoundGroup.METAL));
    public static final Block VERTICAL_CUT_COPPER = register(Oxidized.id("vertical_cut_copper"), (settings) -> new OxidizableBlock(Oxidizable.OxidationLevel.UNAFFECTED, settings), AbstractBlock.Settings.create().mapColor(MapColor.ORANGE).sounds(BlockSoundGroup.COPPER).requiresTool().strength(3.0F, 6.0F));
    public static final Block VERTICAL_EXPOSED_CUT_COPPER = register(Oxidized.id("vertical_exposed_cut_copper"), (settings) -> new OxidizableBlock(Oxidizable.OxidationLevel.EXPOSED, settings), AbstractBlock.Settings.copy(VERTICAL_CUT_COPPER));
    public static final Block VERTICAL_WEATHERED_CUT_COPPER = register(Oxidized.id("vertical_weathered_cut_copper"), (settings) -> new OxidizableBlock(Oxidizable.OxidationLevel.WEATHERED, settings), AbstractBlock.Settings.copy(VERTICAL_CUT_COPPER));
    public static final Block VERTICAL_OXIDIZED_CUT_COPPER = register(Oxidized.id("vertical_oxidized_cut_copper"), (settings) -> new OxidizableBlock(Oxidizable.OxidationLevel.OXIDIZED, settings), AbstractBlock.Settings.copy(VERTICAL_CUT_COPPER));
    public static final Block WAXED_VERTICAL_CUT_COPPER = register(Oxidized.id("waxed_vertical_cut_copper"), Block::new, AbstractBlock.Settings.copy(VERTICAL_CUT_COPPER));
    public static final Block WAXED_VERTICAL_EXPOSED_CUT_COPPER = register(Oxidized.id("waxed_vertical_exposed_cut_copper"), Block::new, AbstractBlock.Settings.copy(VERTICAL_CUT_COPPER));
    public static final Block WAXED_VERTICAL_WEATHERED_CUT_COPPER = register(Oxidized.id("waxed_vertical_weathered_cut_copper"), Block::new, AbstractBlock.Settings.copy(VERTICAL_CUT_COPPER));
    public static final Block WAXED_VERTICAL_OXIDIZED_CUT_COPPER = register(Oxidized.id("waxed_vertical_oxidized_cut_copper"), Block::new, AbstractBlock.Settings.copy(VERTICAL_CUT_COPPER));
    public static final Block COPPER_PAN = register(Oxidized.id("copper_pan"), CopperPanBlock::new, blockWithStrength(3.0F, 6.0F).ticksRandomly());
    public static final Block COPPER_BUTTON = register(Oxidized.id("copper_button"), CopperButtonBlock::new, AbstractBlock.Settings.create().mapColor(MapColor.CLEAR).nonOpaque().pistonBehavior(PistonBehavior.DESTROY).noCollision().strength(0.5F).sounds(BlockSoundGroup.COPPER));

    public static final Block COPPER_KILN = register(Oxidized.id("copper_kiln"), CopperKilnBlock::new, blockWithStrength(3.5F, 6.0F).luminance((state) -> state.get(Properties.LIT) ? 13 : 0).nonOpaque());
    public static BlockEntityType<CopperKilnBlockEntity> COPPER_KILN_BLOCK_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, Oxidized.id("copper_kiln"), FabricBlockEntityTypeBuilder.create(CopperKilnBlockEntity::new, COPPER_KILN).build());
    public static final ScreenHandlerType<CopperKilnScreenHandler> COPPER_KILN_SCREEN_HANDLER = Registry.register(Registries.SCREEN_HANDLER, Identifier.of("oxidized", "copper_kiln_screen_handler"), new ScreenHandlerType<>(CopperKilnScreenHandler::new, FeatureFlags.VANILLA_FEATURES));
    public static final RecipeType<CopperKilnRecipe> COPPER_KILN_RECIPE_TYPE = Registry.register(Registries.RECIPE_TYPE, Identifier.of("oxidized", "kiln_smelting"), new RecipeType<>() {
        public String toString() {
            return "oxidized:kiln_smelting";
        }
    });
    public static final RecipeSerializer<CopperKilnRecipe> COPPER_KILN_RECIPE_SERIALIZER = Registry.register(Registries.RECIPE_SERIALIZER, Identifier.of("oxidized", "kiln_smelting"), new AbstractCookingRecipe.Serializer<>(CopperKilnRecipe::new, 100));

    public static final Block COPPER_TRAP = register(Oxidized.id("copper_trap"), CopperTrapBlock::new, blockWithStrength(2.0F, 3.0F).noCollision());

    public static void init() {
        OxidizableBlocksRegistry.registerOxidizableBlockPair(VERTICAL_CUT_COPPER, VERTICAL_EXPOSED_CUT_COPPER);
        OxidizableBlocksRegistry.registerOxidizableBlockPair(VERTICAL_EXPOSED_CUT_COPPER, VERTICAL_WEATHERED_CUT_COPPER);
        OxidizableBlocksRegistry.registerOxidizableBlockPair(VERTICAL_WEATHERED_CUT_COPPER, VERTICAL_OXIDIZED_CUT_COPPER);

        OxidizableBlocksRegistry.registerWaxableBlockPair(VERTICAL_CUT_COPPER, WAXED_VERTICAL_CUT_COPPER);
        OxidizableBlocksRegistry.registerWaxableBlockPair(VERTICAL_EXPOSED_CUT_COPPER, WAXED_VERTICAL_EXPOSED_CUT_COPPER);
        OxidizableBlocksRegistry.registerWaxableBlockPair(VERTICAL_WEATHERED_CUT_COPPER, WAXED_VERTICAL_WEATHERED_CUT_COPPER);
        OxidizableBlocksRegistry.registerWaxableBlockPair(VERTICAL_OXIDIZED_CUT_COPPER, WAXED_VERTICAL_OXIDIZED_CUT_COPPER);
    }

    private static AbstractBlock.Settings blockWithStrength(float hardness, float resistance) {
        return AbstractBlock.Settings.create().mapColor(MapColor.ORANGE).strength(hardness, resistance).requiresTool().sounds(BlockSoundGroup.COPPER);
    }

    public static Block register(Identifier id, @NotNull Function<AbstractBlock.Settings, Block> factory, AbstractBlock.@NotNull Settings settings) {
        var key = RegistryKey.of(Registries.BLOCK.getKey(), id);
        var block = factory.apply(settings.registryKey(key));
        return Registry.register(Registries.BLOCK, key, block);
    }
}