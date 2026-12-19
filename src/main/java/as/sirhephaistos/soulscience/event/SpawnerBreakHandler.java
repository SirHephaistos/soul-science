package as.sirhephaistos.soulscience.event;

import as.sirhephaistos.soulscience.registry.ModItems;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * Silk Touch + diamond-tier (or better) pickaxe on a vanilla spawner drops a Shattered Spawner.
 * Runs before loot tables, so it also wins over packs that replace the spawner's loot table.
 */
public final class SpawnerBreakHandler {
	private static final int DIAMOND_LEVEL = 3;

	private SpawnerBreakHandler() {}

	public static void register() {
		PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) -> {
			if (level.isClientSide || !state.is(Blocks.SPAWNER) || player.isCreative()) return true;
			ItemStack tool = player.getMainHandItem();
			if (!qualifies(tool)) return true;

			level.destroyBlock(pos, false, player);
			Block.popResource(level, pos, new ItemStack(ModItems.SHATTERED_SPAWNER));
			tool.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(EquipmentSlot.MAINHAND));
			return false;
		});
	}

	private static boolean qualifies(ItemStack tool) {
		return tool.is(ItemTags.PICKAXES)
				&& tool.getItem() instanceof DiggerItem digger
				&& digger.getTier().getLevel() >= DIAMOND_LEVEL
				&& EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SILK_TOUCH, tool) > 0;
	}
}
