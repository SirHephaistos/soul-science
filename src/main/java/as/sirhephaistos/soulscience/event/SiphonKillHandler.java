package as.sirhephaistos.soulscience.event;

import as.sirhephaistos.soulscience.config.SoulConfig;
import as.sirhephaistos.soulscience.item.SoulSiphonItem;
import dev.emi.trinkets.api.TrinketsApi;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Credits player kills to the first worn (then carried) Soul Siphon that can take the species. A kill counts when the
 * player dealt the killing blow, or when the mob dies of something else (fire, fall, lava, void...) within vanilla's
 * kill-credit window after the player last hurt it, the same rule vanilla uses for XP and player-kill loot.
 */
public final class SiphonKillHandler {
	private SiphonKillHandler() {}

	public static void register() {
		ServerLivingEntityEvents.AFTER_DEATH.register((victim, source) -> {
			ServerPlayer player = creditedPlayer(victim, source);
			if (player == null || !SoulSiphonItem.canSequence(victim)) return;
			var level = player.serverLevel();

			for (ItemStack stack : siphons(player)) {
				SoulSiphonItem siphon = (SoulSiphonItem) stack.getItem();
				int kills = siphon.credit(stack, victim.getType());
				if (kills < 0) continue;
				int needed = SoulConfig.killsFor(victim.getType());
				if (kills >= needed) {
					level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0F, 0.7F);
					player.displayClientMessage(Component.translatable("message.soulscience.strand_complete",
							victim.getType().getDescription()), true);
				} else {
					player.displayClientMessage(Component.translatable("message.soulscience.sequencing",
							victim.getType().getDescription(), kills, needed), true);
				}
				return;
			}
		});
	}

	private static ServerPlayer creditedPlayer(LivingEntity victim, net.minecraft.world.damagesource.DamageSource source) {
		if (source.getEntity() instanceof ServerPlayer direct) return direct;
		LivingEntity credit = victim.getKillCredit();
		return credit instanceof ServerPlayer player ? player : null;
	}

	private static List<ItemStack> siphons(ServerPlayer player) {
		List<ItemStack> out = new ArrayList<>();
		TrinketsApi.getTrinketComponent(player).ifPresent(component ->
				component.getEquipped(stack -> stack.getItem() instanceof SoulSiphonItem)
						.forEach(pair -> out.add(pair.getB())));
		if (SoulConfig.get().siphonWorksFromInventory) {
			for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
				ItemStack stack = player.getInventory().getItem(i);
				if (stack.getItem() instanceof SoulSiphonItem) out.add(stack);
			}
		}
		return out;
	}
}
