package as.sirhephaistos.soulscience;

import as.sirhephaistos.soulscience.config.SoulConfig;
import as.sirhephaistos.soulscience.event.SiphonKillHandler;
import as.sirhephaistos.soulscience.event.SpawnerBreakHandler;
import as.sirhephaistos.soulscience.network.ModNetworking;
import as.sirhephaistos.soulscience.registry.ModBlockEntities;
import as.sirhephaistos.soulscience.registry.ModBlocks;
import as.sirhephaistos.soulscience.registry.ModItems;
import as.sirhephaistos.soulscience.registry.ModRecipes;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SoulScience implements ModInitializer {
	public static final String MOD_ID = "soulscience";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static ResourceLocation id(String path) {
		return new ResourceLocation(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		SoulConfig.load();
		ModBlocks.register();
		ModItems.register();
		ModBlockEntities.register();
		ModRecipes.register();
		SiphonKillHandler.register();
		SpawnerBreakHandler.register();
		ModNetworking.register();
		LOGGER.info("Soul Science: the Choir's instruments are awake.");
	}
}
