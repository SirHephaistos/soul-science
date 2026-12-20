package as.sirhephaistos.soulscience.block;

import as.sirhephaistos.soulscience.item.FilledPhialItem;
import as.sirhephaistos.soulscience.registry.ModBlockEntities;
import as.sirhephaistos.soulscience.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class ResonantSpawnerBlock extends BaseEntityBlock {
	public ResonantSpawnerBlock(Properties properties) {
		super(properties);
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Nullable
	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new ResonantSpawnerBlockEntity(pos, state);
	}

	@Nullable
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return createTickerHelper(type, ModBlockEntities.RESONANT_SPAWNER,
				level.isClientSide ? ResonantSpawnerBlockEntity::clientTick : ResonantSpawnerBlockEntity::serverTick);
	}

	private static boolean isUnbindItem(ItemStack stack) {
		net.minecraft.resources.ResourceLocation id = net.minecraft.resources.ResourceLocation.tryParse(
				as.sirhephaistos.soulscience.config.SoulConfig.get().unbindItem);
		return id != null && !stack.isEmpty()
				&& net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(id);
	}

	@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		ItemStack held = player.getItemInHand(hand);
		if (isUnbindItem(held)) {
			if (!(level.getBlockEntity(pos) instanceof ResonantSpawnerBlockEntity spawner)) return InteractionResult.PASS;
			if (!level.isClientSide) {
				if (spawner.unbind()) {
					if (!player.getAbilities().instabuild) held.shrink(1);
					level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 1.0F);
					player.displayClientMessage(Component.translatable("message.soulscience.spawner_unbound"), true);
				} else {
					player.displayClientMessage(Component.translatable("message.soulscience.spawner_already_unbound"), true);
				}
			}
			return InteractionResult.sidedSuccess(level.isClientSide);
		}
		if (!held.is(ModItems.FILLED_ARN_PHIAL)) return InteractionResult.PASS;
		Optional<EntityType<?>> type = FilledPhialItem.getEntity(held);
		if (type.isEmpty()) return InteractionResult.PASS;
		if (!(level.getBlockEntity(pos) instanceof ResonantSpawnerBlockEntity spawner)) return InteractionResult.PASS;
		if (!level.isClientSide) {
			spawner.setEntity(type.get());
			if (!player.getAbilities().instabuild) held.shrink(1);
			level.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 1.0F, 1.2F);
			player.displayClientMessage(Component.translatable("message.soulscience.spawner_tuned", type.get().getDescription()), true);
		}
		return InteractionResult.sidedSuccess(level.isClientSide);
	}
}
