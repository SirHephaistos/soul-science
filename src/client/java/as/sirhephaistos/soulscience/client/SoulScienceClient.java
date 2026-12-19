package as.sirhephaistos.soulscience.client;

import as.sirhephaistos.soulscience.item.FilledPhialItem;
import as.sirhephaistos.soulscience.registry.ModBlockEntities;
import as.sirhephaistos.soulscience.registry.ModBlocks;
import as.sirhephaistos.soulscience.registry.ModItems;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

public class SoulScienceClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.RESONANT_SPAWNER, RenderType.cutout());
		BlockEntityRenderers.register(ModBlockEntities.RESONANT_SPAWNER, ResonantSpawnerRenderer::new);
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.RESTRUCTURATOR, RenderType.cutout());
		RestructuratorRenderer.initPartials();
		BlockEntityRenderers.register(ModBlockEntities.RESTRUCTURATOR, RestructuratorRenderer::new);
		ColorProviderRegistry.ITEM.register((stack, layer) -> layer == 1 ? FilledPhialItem.color(stack, layer) : 0xFFFFFF,
				ModItems.FILLED_ARN_PHIAL);
	}
}
