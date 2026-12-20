package as.sirhephaistos.soulscience.item;

import as.sirhephaistos.soulscience.compat.PatchouliCompat;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** The guide book as a real item, so recipe viewers and the creative tab show it. */
public class CodexItem extends Item {
	public CodexItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (player instanceof ServerPlayer serverPlayer) {
			if (FabricLoader.getInstance().isModLoaded("patchouli")) {
				PatchouliCompat.openCodex(serverPlayer);
			} else {
				player.displayClientMessage(Component.translatable("message.soulscience.codex.no_patchouli"), true);
			}
		}
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
	}
}
