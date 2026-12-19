package as.sirhephaistos.soulscience.item;

import as.sirhephaistos.soulscience.config.SoulConfig;
import as.sirhephaistos.soulscience.registry.ModItems;
import as.sirhephaistos.soulscience.registry.ModTags;
import dev.emi.trinkets.api.TrinketItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * Charm worn in the Trinkets "charm" slot. Each strand locks to one species and counts player kills of it.
 * NBT: {Strands:[{Entity:"minecraft:cow", Kills:13}, ...]}
 */
public class SoulSiphonItem extends TrinketItem {
	private static final String STRANDS = "Strands";
	private static final String ENTITY = "Entity";
	private static final String KILLS = "Kills";

	private final boolean advanced;

	public SoulSiphonItem(boolean advanced, Properties properties) {
		super(properties);
		this.advanced = advanced;
	}

	public int capacity() {
		return Math.max(1, advanced ? SoulConfig.get().advancedSiphonStrands : SoulConfig.get().basicSiphonStrands);
	}

	public static boolean canSequence(LivingEntity entity) {
		return !(entity instanceof Player) && !entity.getType().is(ModTags.UNSEQUENCEABLE);
	}

	private static ListTag strands(ItemStack stack) {
		return stack.getOrCreateTag().getList(STRANDS, Tag.TAG_COMPOUND);
	}

	/**
	 * Credits one kill of {@code type}. Returns the strand's kill count after crediting, or -1 when this siphon
	 * cannot take it (no strand for this species and no free strand, or that strand is already complete).
	 */
	public int credit(ItemStack stack, EntityType<?> type) {
		String key = BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
		int needed = SoulConfig.killsFor(type);
		ListTag list = strands(stack);
		for (int i = 0; i < list.size(); i++) {
			CompoundTag strand = list.getCompound(i);
			if (strand.getString(ENTITY).equals(key)) {
				int kills = strand.getInt(KILLS);
				if (kills >= needed) return -1;
				strand.putInt(KILLS, kills + 1);
				stack.getOrCreateTag().put(STRANDS, list);
				return kills + 1;
			}
		}
		if (list.size() >= capacity()) return -1;
		CompoundTag strand = new CompoundTag();
		strand.putString(ENTITY, key);
		strand.putInt(KILLS, 1);
		list.add(strand);
		stack.getOrCreateTag().put(STRANDS, list);
		return 1;
	}

	/** Removes and returns the first complete strand's entity type. */
	public static Optional<EntityType<?>> takeCompleteStrand(ItemStack stack) {
		ListTag list = strands(stack);
		for (int i = 0; i < list.size(); i++) {
			CompoundTag strand = list.getCompound(i);
			Optional<EntityType<?>> type = EntityType.byString(strand.getString(ENTITY));
			if (type.isPresent() && strand.getInt(KILLS) >= SoulConfig.killsFor(type.get())) {
				list.remove(i);
				stack.getOrCreateTag().put(STRANDS, list);
				return type;
			}
		}
		return Optional.empty();
	}

	public static boolean hasCompleteStrand(ItemStack stack) {
		if (!stack.hasTag()) return false;
		ListTag list = strands(stack);
		for (int i = 0; i < list.size(); i++) {
			CompoundTag strand = list.getCompound(i);
			Optional<EntityType<?>> type = EntityType.byString(strand.getString(ENTITY));
			if (type.isPresent() && strand.getInt(KILLS) >= SoulConfig.killsFor(type.get())) return true;
		}
		return false;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (player.isShiftKeyDown()) {
			if (!level.isClientSide && stack.hasTag() && !strands(stack).isEmpty()) {
				stack.getTag().remove(STRANDS);
				level.playSound(null, player.blockPosition(), SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.PLAYERS, 0.4F, 1.6F);
				player.displayClientMessage(Component.translatable("message.soulscience.siphon_cleared"), true);
			}
			return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
		}
		if (hasCompleteStrand(stack)) {
			if (!level.isClientSide) bottle(level, player, stack);
			return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
		}
		return super.use(level, player, hand); // Trinkets: equip into the charm slot
	}

	private static void bottle(Level level, Player player, ItemStack siphon) {
		int phialSlot = -1;
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			if (player.getInventory().getItem(i).is(ModItems.ARN_PHIAL)) {
				phialSlot = i;
				break;
			}
		}
		if (phialSlot < 0 && !player.getAbilities().instabuild) {
			player.displayClientMessage(Component.translatable("message.soulscience.need_phial"), true);
			return;
		}
		Optional<EntityType<?>> type = takeCompleteStrand(siphon);
		if (type.isEmpty()) return;
		if (phialSlot >= 0 && !player.getAbilities().instabuild) player.getInventory().getItem(phialSlot).shrink(1);
		ItemStack filled = FilledPhialItem.of(type.get());
		if (!player.getInventory().add(filled)) player.drop(filled, false);
		level.playSound(null, player.blockPosition(), SoundEvents.BOTTLE_FILL_DRAGONBREATH, SoundSource.PLAYERS, 1.0F, 0.8F);
		player.displayClientMessage(Component.translatable("message.soulscience.bottled", type.get().getDescription()), true);
	}

	@Override
	public boolean isFoil(ItemStack stack) {
		return hasCompleteStrand(stack);
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
		ListTag list = stack.hasTag() ? strands(stack) : new ListTag();
		tooltip.add(Component.translatable("tooltip.soulscience.siphon.strands", list.size(), capacity())
				.withStyle(ChatFormatting.DARK_AQUA));
		for (int i = 0; i < list.size(); i++) {
			CompoundTag strand = list.getCompound(i);
			ResourceLocation id = ResourceLocation.tryParse(strand.getString(ENTITY));
			Optional<EntityType<?>> type = id == null ? Optional.empty() : BuiltInRegistries.ENTITY_TYPE.getOptional(id);
			Component name = type.<Component>map(EntityType::getDescription).orElse(Component.literal(String.valueOf(id)));
			int needed = type.map(SoulConfig::killsFor).orElse(SoulConfig.get().defaultKillsPerStrand);
			int kills = strand.getInt(KILLS);
			tooltip.add(Component.literal("  ").append(name).append(": " + kills + "/" + needed)
					.withStyle(kills >= needed ? ChatFormatting.AQUA : ChatFormatting.GRAY));
		}
		tooltip.add(Component.translatable(list.isEmpty()
				? "tooltip.soulscience.siphon.hint_empty"
				: "tooltip.soulscience.siphon.hint").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
	}
}
