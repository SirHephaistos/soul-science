package as.sirhephaistos.soulscience.network;

import as.sirhephaistos.soulscience.SoulScience;
import as.sirhephaistos.soulscience.block.ResonantSpawnerBlockEntity;
import as.sirhephaistos.soulscience.block.SpawnerSettings;
import as.sirhephaistos.soulscience.item.ConfiguratorItem;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/** Client to server packets of the Resonance Configurator screen. */
public final class ModNetworking {
	/** BlockPos + SpawnerSettings: apply settings. */
	public static final ResourceLocation APPLY = SoulScience.id("configurator_apply");
	/** BlockPos: copy the spawner's settings into the held configurator. */
	public static final ResourceLocation COPY = SoulScience.id("configurator_copy");

	private ModNetworking() {}

	public static void register() {
		ServerPlayNetworking.registerGlobalReceiver(APPLY, (server, player, handler, buf, sender) -> {
			BlockPos pos = buf.readBlockPos();
			SpawnerSettings settings = SpawnerSettings.read(buf);
			server.execute(() -> withSpawner(player, pos, be -> {
				be.applySettings(settings);
				player.displayClientMessage(Component.translatable("message.soulscience.configured"), true);
			}));
		});
		ServerPlayNetworking.registerGlobalReceiver(COPY, (server, player, handler, buf, sender) -> {
			BlockPos pos = buf.readBlockPos();
			server.execute(() -> withSpawner(player, pos, be -> {
				ConfiguratorItem.setClipboard(heldConfigurator(player), be.getSettings());
				player.displayClientMessage(Component.translatable("message.soulscience.copied"), true);
			}));
		});
	}

	private static ItemStack heldConfigurator(ServerPlayer player) {
		for (InteractionHand hand : InteractionHand.values()) {
			ItemStack stack = player.getItemInHand(hand);
			if (stack.getItem() instanceof ConfiguratorItem) return stack;
		}
		return ItemStack.EMPTY;
	}

	private static void withSpawner(ServerPlayer player, BlockPos pos, java.util.function.Consumer<ResonantSpawnerBlockEntity> action) {
		if (heldConfigurator(player).isEmpty()) return;
		if (player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > 64) return;
		if (!player.level().isLoaded(pos)) return;
		if (player.level().getBlockEntity(pos) instanceof ResonantSpawnerBlockEntity be) action.accept(be);
	}
}
