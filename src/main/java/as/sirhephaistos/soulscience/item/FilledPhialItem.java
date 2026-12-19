package as.sirhephaistos.soulscience.item;

import as.sirhephaistos.soulscience.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/** A phial holding one species' Soul ARN. NBT: {Entity:"minecraft:cow"} */
public class FilledPhialItem extends Item {
	public static final String ENTITY = "Entity";

	public FilledPhialItem(Properties properties) {
		super(properties);
	}

	public static ItemStack of(EntityType<?> type) {
		ItemStack stack = new ItemStack(ModItems.FILLED_ARN_PHIAL);
		stack.getOrCreateTag().putString(ENTITY, BuiltInRegistries.ENTITY_TYPE.getKey(type).toString());
		return stack;
	}

	public static Optional<EntityType<?>> getEntity(ItemStack stack) {
		if (!stack.hasTag()) return Optional.empty();
		return EntityType.byString(stack.getTag().getString(ENTITY));
	}

	/** Liquid tint: the mob's spawn egg colours, or soul cyan when it has no egg. */
	public static int color(ItemStack stack, int layer) {
		Optional<EntityType<?>> type = getEntity(stack);
		if (type.isPresent()) {
			SpawnEggItem egg = SpawnEggItem.byId(type.get());
			if (egg != null) return egg.getColor(0);
		}
		return 0x3FE0D0;
	}

	@Override
	public Component getName(ItemStack stack) {
		return getEntity(stack)
				.<Component>map(t -> Component.translatable("item.soulscience.filled_arn_phial.of", t.getDescription()))
				.orElseGet(() -> super.getName(stack));
	}

	@Override
	public boolean isFoil(ItemStack stack) {
		return true;
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
		getEntity(stack).ifPresent(t -> tooltip.add(Component.literal(BuiltInRegistries.ENTITY_TYPE.getKey(t).toString())
				.withStyle(ChatFormatting.DARK_GRAY)));
		tooltip.add(Component.translatable("tooltip.soulscience.phial.hint").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
	}
}
