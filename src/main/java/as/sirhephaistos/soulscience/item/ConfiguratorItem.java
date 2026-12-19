package as.sirhephaistos.soulscience.item;

import as.sirhephaistos.soulscience.block.ResonantSpawnerBlockEntity;
import as.sirhephaistos.soulscience.block.SpawnerSettings;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/** Use on a Resonant Spawner to open the tuning screen. The screen can copy settings into the tool and paste them. */
public class ConfiguratorItem extends Item {
	private static final String CLIPBOARD = "Clipboard";

	/** Set by the client entrypoint; opens the screen for the spawner at the given position. */
	public static Consumer<BlockPos> screenOpener = pos -> {};

	public ConfiguratorItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		if (!(level.getBlockEntity(context.getClickedPos()) instanceof ResonantSpawnerBlockEntity)) return InteractionResult.PASS;
		if (level.isClientSide) screenOpener.accept(context.getClickedPos());
		return InteractionResult.sidedSuccess(level.isClientSide);
	}

	public static void setClipboard(ItemStack stack, SpawnerSettings settings) {
		CompoundTag tag = new CompoundTag();
		settings.writeTo(tag);
		stack.getOrCreateTag().put(CLIPBOARD, tag);
	}

	public static Optional<SpawnerSettings> getClipboard(ItemStack stack) {
		if (!stack.hasTag() || !stack.getTag().contains(CLIPBOARD)) return Optional.empty();
		return Optional.of(SpawnerSettings.fromTag(stack.getTag().getCompound(CLIPBOARD)));
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.translatable("tooltip.soulscience.configurator.hint").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
		getClipboard(stack).ifPresent(s -> tooltip.add(Component.translatable("tooltip.soulscience.configurator.clipboard")
				.withStyle(ChatFormatting.DARK_AQUA)));
	}
}
