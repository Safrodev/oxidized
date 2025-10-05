package safro.oxidized;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.render.BlockRenderLayer;
import net.minecraft.client.render.RenderLayer;
import safro.oxidized.block.screen.CopperKilnScreen;
import safro.oxidized.registry.BlockRegistry;

public class OxidizedClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockRenderLayerMap.putBlocks(BlockRenderLayer.CUTOUT, BlockRegistry.COPPER_RAIL, BlockRegistry.COPPER_KILN, BlockRegistry.COPPER_TRAP);
        HandledScreens.register(BlockRegistry.COPPER_KILN_SCREEN_HANDLER, CopperKilnScreen::new);
    }
}