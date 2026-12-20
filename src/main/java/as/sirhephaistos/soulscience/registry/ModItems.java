package as.sirhephaistos.soulscience.registry;

import as.sirhephaistos.soulscience.SoulScience;
import as.sirhephaistos.soulscience.item.CodexItem;
import as.sirhephaistos.soulscience.item.ConfiguratorItem;
import as.sirhephaistos.soulscience.item.FilledPhialItem;
import as.sirhephaistos.soulscience.item.SoulSiphonItem;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

public final class ModItems {
	public static final Item SOUL_SIPHON = new SoulSiphonItem(false,
			new Item.Properties().stacksTo(1).rarity(Rarity.RARE));
	public static final Item ADVANCED_SOUL_SIPHON = new SoulSiphonItem(true,
			new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());
	public static final Item ARN_PHIAL = new Item(new Item.Properties().stacksTo(64));
	public static final Item FILLED_ARN_PHIAL = new FilledPhialItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON));
	public static final Item SHATTERED_SPAWNER = new Item(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON));
	public static final Item RESONANT_SPAWNER = new BlockItem(ModBlocks.RESONANT_SPAWNER,
			new Item.Properties().rarity(Rarity.EPIC));

	public static final Item ANIMA_RESTRUCTURATOR = new BlockItem(ModBlocks.RESTRUCTURATOR,
			new Item.Properties().rarity(Rarity.RARE));

	public static final Item CODEX = new CodexItem(new Item.Properties().stacksTo(1));
	public static final Item RESONANCE_CONFIGURATOR = new ConfiguratorItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE));

	public static final CreativeModeTab TAB = FabricItemGroup.builder()
			.title(Component.translatable("itemGroup.soulscience"))
			.icon(() -> new ItemStack(SOUL_SIPHON))
			.displayItems((params, out) -> {
				out.accept(CODEX);
				out.accept(SOUL_SIPHON);
				out.accept(ADVANCED_SOUL_SIPHON);
				out.accept(ARN_PHIAL);
				out.accept(SHATTERED_SPAWNER);
				out.accept(ANIMA_RESTRUCTURATOR);
				out.accept(RESONANT_SPAWNER);
				out.accept(RESONANCE_CONFIGURATOR);
			})
			.build();

	private ModItems() {}

	public static void register() {
		item("soul_siphon", SOUL_SIPHON);
		item("advanced_soul_siphon", ADVANCED_SOUL_SIPHON);
		item("arn_phial", ARN_PHIAL);
		item("filled_arn_phial", FILLED_ARN_PHIAL);
		item("shattered_spawner", SHATTERED_SPAWNER);
		item("resonant_spawner", RESONANT_SPAWNER);
		item("anima_restructurator", ANIMA_RESTRUCTURATOR);
		item("resonance_configurator", RESONANCE_CONFIGURATOR);
		item("codex", CODEX);
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, SoulScience.id("main"), TAB);
	}

	private static void item(String name, Item item) {
		Registry.register(BuiltInRegistries.ITEM, SoulScience.id(name), item);
	}
}
