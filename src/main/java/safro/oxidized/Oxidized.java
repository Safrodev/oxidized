package safro.oxidized;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.item.ItemGroup;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;
import safro.oxidized.config.OxidizedConfig;
import safro.oxidized.registry.BlockRegistry;
import safro.oxidized.registry.ItemRegistry;

import java.io.File;

public class Oxidized implements ModInitializer {
	public static String MOD_ID = "oxidized";
	public static RegistryKey<ItemGroup> ITEMGROUP = SafLib.createGroup(MOD_ID);
	public static OxidizedConfig CONFIG;

	@Override
	public void onInitialize() {
		CONFIG = OxidizedConfig.loadConfig(new File(FabricLoader.getInstance().getConfigDir() + "/oxidized_config.json"));
		BlockRegistry.init();
		ItemRegistry.init();
		SafLib.registerAll(ITEMGROUP, BlockRegistry.COPPER_KILN);
	}

	public static @NotNull Identifier id(String path) {
		return Identifier.of(MOD_ID, path);
	}
}
