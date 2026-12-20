package as.sirhephaistos.soulscience.client;

import as.sirhephaistos.soulscience.item.FilledPhialItem;
import as.sirhephaistos.soulscience.registry.ModBlockEntities;
import as.sirhephaistos.soulscience.registry.ModBlocks;
import as.sirhephaistos.soulscience.registry.ModItems;
import as.sirhephaistos.soulscience.SoulScience;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import as.sirhephaistos.soulscience.block.ResonantSpawnerBlockEntity;
import as.sirhephaistos.soulscience.item.ConfiguratorItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

public class SoulScienceClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback.EVENT.register((stack, context, lines) -> {
			if (stack.is(as.sirhephaistos.soulscience.registry.ModItems.RESONANT_SPAWNER)) {
				net.minecraft.nbt.CompoundTag be = stack.getTagElement("BlockEntityTag");
				if (be != null && be.getBoolean("SoulScienceUnbound"))
					lines.add(Component.translatable("tooltip.soulscience.spawner_unbound")
							.withStyle(net.minecraft.ChatFormatting.LIGHT_PURPLE));
			}
		});
		registerTexturePacks();
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.RESONANT_SPAWNER, RenderType.cutout());
		BlockEntityRenderers.register(ModBlockEntities.RESONANT_SPAWNER, ResonantSpawnerRenderer::new);
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.RESTRUCTURATOR, RenderType.cutout());
		RestructuratorRenderer.initPartials();
		net.createmod.ponder.foundation.PonderIndex.addPlugin(new as.sirhephaistos.soulscience.client.ponder.SoulSciencePonderPlugin());
		BlockEntityRenderers.register(ModBlockEntities.RESTRUCTURATOR, RestructuratorRenderer::new);
		ConfiguratorItem.screenOpener = pos -> {
			var mc = Minecraft.getInstance();
			if (mc.level != null && mc.level.getBlockEntity(pos) instanceof ResonantSpawnerBlockEntity be)
				mc.setScreen(new ConfiguratorScreen(pos, be.getSettings()));
		};
		ColorProviderRegistry.ITEM.register((stack, layer) -> layer == 1 ? FilledPhialItem.color(stack, layer) : 0xFFFFFF,
				ModItems.FILLED_ARN_PHIAL);
	}
	/** Optional art styles shipped inside the jar; players enable them in the Resource Packs menu. */
	private static void registerTexturePacks() {
		var mod = FabricLoader.getInstance().getModContainer(SoulScience.MOD_ID).orElseThrow();
		ResourceManagerHelper.registerBuiltinResourcePack(SoulScience.id("classic_16"), mod,
				Component.literal("Soul Science: Classic 16x"), ResourcePackActivationType.NORMAL);
		ResourceManagerHelper.registerBuiltinResourcePack(SoulScience.id("lowpoly"), mod,
				Component.literal("Soul Science: Low-poly"), ResourcePackActivationType.NORMAL);
		ResourceManagerHelper.registerBuiltinResourcePack(SoulScience.id("standard_32"), mod,
				Component.literal("Soul Science: Standard 32x"), ResourcePackActivationType.NORMAL);
		ResourceManagerHelper.registerBuiltinResourcePack(SoulScience.id("high_lowpoly"), mod,
				Component.literal("Soul Science: High low-poly"), ResourcePackActivationType.NORMAL);
	}
}
