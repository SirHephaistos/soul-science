package as.sirhephaistos.soulscience.machine;

import as.sirhephaistos.soulscience.recipe.RestructuringRecipe;
import as.sirhephaistos.soulscience.registry.ModRecipes;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.FilteringStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleVariantStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class RestructuratorBlockEntity extends KineticBlockEntity {
	public static final float REQUIRED_RPM = 64F;
	private static final long TANK_CAPACITY = FluidConstants.BUCKET * 2;

	final SimpleContainer inputs = new SimpleContainer(4) {
		@Override
		public boolean canPlaceItem(int slot, ItemStack stack) {
			return isIngredient(stack);
		}
	};
	final SimpleContainer output = new SimpleContainer(1);

	final SingleVariantStorage<FluidVariant> tank = new SingleVariantStorage<>() {
		@Override
		protected FluidVariant getBlankVariant() {
			return FluidVariant.blank();
		}

		@Override
		protected long getCapacity(FluidVariant variant) {
			return TANK_CAPACITY;
		}

		@Override
		protected void onFinalCommit() {
			setChanged();
			sendData();
		}
	};

	/** Exposed to hoppers, funnels and chutes: insert into the input slots, extract only the result. */
	public final Storage<ItemVariant> itemStorage = new CombinedStorage<>(List.of(
			FilteringStorage.insertOnlyOf(InventoryStorage.of(inputs, null)),
			FilteringStorage.extractOnlyOf(InventoryStorage.of(output, null))));

	private float progress;
	private boolean working;

	public RestructuratorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		inputs.addListener(c -> setChanged());
		output.addListener(c -> setChanged());
	}

	public Storage<FluidVariant> fluidStorage() {
		return tank;
	}

	public boolean isWorking() {
		return working;
	}

	private boolean isIngredient(ItemStack stack) {
		if (level == null) return true;
		for (RestructuringRecipe r : level.getRecipeManager().getAllRecipesFor(ModRecipes.RESTRUCTURING)) {
			if (r.usesItem(stack)) return true;
		}
		return false;
	}

	@Override
	public void tick() {
		super.tick();
		if (level == null) return;
		if (level.isClientSide) {
			spawnAmbientParticles();
			return;
		}

		Optional<RestructuringRecipe> recipe = level.getRecipeManager().getRecipeFor(ModRecipes.RESTRUCTURING, inputs, level)
				.filter(this::hasFluidFor)
				.filter(this::outputFits);
		float speed = Math.abs(getSpeed());
		boolean run = recipe.isPresent() && speed >= REQUIRED_RPM;
		if (!run) {
			if (recipe.isEmpty()) progress = 0;
			setWorking(false);
			return;
		}
		setWorking(true);
		progress += speed / REQUIRED_RPM;
		if (progress >= recipe.get().processingTime()) {
			finish(recipe.get());
			progress = 0;
			sendData();
		} else if (level.getGameTime() % 10 == 0) {
			sendData(); // keep the goggle percentage live on clients
		}
	}

	/** Client only. Working: soul flames spiral around the core, souls rise through the lid. Idle: a rare wisp. */
	private void spawnAmbientParticles() {
		BlockPos p = getBlockPos();
		double cx = p.getX() + 0.5, cy = p.getY() + 0.7, cz = p.getZ() + 0.5;
		long t = level.getGameTime();
		if (!working) {
			if (level.random.nextInt(40) == 0)
				level.addParticle(ParticleTypes.SOUL, cx, cy, cz, 0, 0.02, 0);
			return;
		}
		double a = t * 0.35;
		for (int i = 0; i < 2; i++) {
			double ang = a + i * Math.PI;
			double r = 0.33;
			level.addParticle(ParticleTypes.SOUL_FIRE_FLAME,
					cx + Math.cos(ang) * r, cy - 0.15 + (t % 20) * 0.015, cz + Math.sin(ang) * r,
					-Math.sin(ang) * 0.01, 0.01, Math.cos(ang) * 0.01);
		}
		if (t % 8 == 0)
			level.addParticle(ParticleTypes.SCULK_SOUL, cx + (level.random.nextDouble() - 0.5) * 0.2, cy + 0.1,
					cz + (level.random.nextDouble() - 0.5) * 0.2, 0, 0.05, 0);
		if (level.random.nextInt(6) == 0)
			level.addParticle(ParticleTypes.ELECTRIC_SPARK, cx + (level.random.nextDouble() - 0.5) * 0.6, cy - 0.2,
					cz + (level.random.nextDouble() - 0.5) * 0.6, 0, 0, 0);
	}

	/** Ponder scenes only: drive the animation without a real recipe. */
	public void setPonderWorking(boolean value) {
		working = value;
	}

	private void setWorking(boolean value) {
		if (working != value) {
			working = value;
			sendData();
		}
	}

	private boolean hasFluidFor(RestructuringRecipe recipe) {
		if (!recipe.needsFluid()) return true;
		Fluid fluid = recipe.fluid();
		return !tank.isResourceBlank() && tank.getResource().isOf(fluid)
				&& tank.getAmount() >= recipe.fluidMb() * FluidConstants.BUCKET / 1000;
	}

	private boolean outputFits(RestructuringRecipe recipe) {
		ItemStack current = output.getItem(0);
		ItemStack result = recipe.result();
		return current.isEmpty() || ItemStack.isSameItemSameTags(current, result)
				&& current.getCount() + result.getCount() <= current.getMaxStackSize();
	}

	private void finish(RestructuringRecipe recipe) {
		for (RestructuringRecipe.CountedIngredient c : recipe.countedIngredients()) {
			int left = c.count();
			for (int i = 0; i < inputs.getContainerSize() && left > 0; i++) {
				ItemStack stack = inputs.getItem(i);
				if (!c.ingredient().test(stack)) continue;
				int take = Math.min(left, stack.getCount());
				stack.shrink(take);
				left -= take;
			}
		}
		if (recipe.needsFluid()) {
			try (Transaction tx = Transaction.openOuter()) {
				tank.extract(tank.getResource(), recipe.fluidMb() * FluidConstants.BUCKET / 1000, tx);
				tx.commit();
			}
		}
		ItemStack current = output.getItem(0);
		if (current.isEmpty()) output.setItem(0, recipe.result().copy());
		else current.grow(recipe.result().getCount());

		if (level instanceof ServerLevel server) {
			BlockPos p = getBlockPos();
			server.playSound(null, p, SoundEvents.RESPAWN_ANCHOR_SET_SPAWN, SoundSource.BLOCKS, 1.0F, 0.8F);
			server.playSound(null, p, SoundEvents.SCULK_CATALYST_BLOOM, SoundSource.BLOCKS, 1.0F, 1.0F);
			server.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.getX() + 0.5, p.getY() + 0.6, p.getZ() + 0.5, 30, 0.3, 0.3, 0.3, 0.02);
			server.sendParticles(ParticleTypes.SCULK_SOUL, p.getX() + 0.5, p.getY() + 1.0, p.getZ() + 0.5, 8, 0.2, 0.2, 0.2, 0.03);
		}
		setChanged();
		sendData();
	}

	/** Right-click: insert the held item; empty hand takes the result, or (sneaking) the inputs back. */
	public InteractionResult onUse(Player player, InteractionHand hand) {
		if (level == null) return InteractionResult.PASS;
		ItemStack held = player.getItemInHand(hand);
		if (level.isClientSide) return InteractionResult.SUCCESS;

		if (!held.isEmpty()) {
			if (!isIngredient(held)) return InteractionResult.PASS;
			ItemStack rest = inputs.addItem(held.copy());
			if (rest.getCount() == held.getCount()) return InteractionResult.PASS;
			held.setCount(rest.getCount());
			level.playSound(null, getBlockPos(), SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.8F, 0.8F);
			sendData();
			return InteractionResult.SUCCESS;
		}
		if (!output.getItem(0).isEmpty()) {
			player.getInventory().placeItemBackInInventory(output.removeItemNoUpdate(0));
			sendData();
			return InteractionResult.SUCCESS;
		}
		// Empty hand with no result waiting: hand back the last inserted stack.
		for (int i = inputs.getContainerSize() - 1; i >= 0; i--) {
			ItemStack stack = inputs.removeItemNoUpdate(i);
			if (stack.isEmpty()) continue;
			player.getInventory().placeItemBackInInventory(stack);
			progress = 0;
			level.playSound(null, getBlockPos(), SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.8F, 0.8F);
			sendData();
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	@Override
	protected void write(CompoundTag tag, boolean clientPacket) {
		super.write(tag, clientPacket);
		tag.put("Inputs", inputs.createTag());
		tag.put("Output", output.createTag());
		CompoundTag t = new CompoundTag();
		t.put("Variant", tank.variant.toNbt());
		t.putLong("Amount", tank.amount);
		tag.put("Tank", t);
		tag.putFloat("Progress", progress);
		tag.putBoolean("Working", working);
	}

	@Override
	protected void read(CompoundTag tag, boolean clientPacket) {
		super.read(tag, clientPacket);
		inputs.removeAllItems();
		inputs.fromTag(tag.getList("Inputs", 10));
		output.removeAllItems();
		output.fromTag(tag.getList("Output", 10));
		CompoundTag t = tag.getCompound("Tank");
		tank.variant = FluidVariant.fromNbt(t.getCompound("Variant"));
		tank.amount = t.getLong("Amount");
		progress = tag.getFloat("Progress");
		working = tag.getBoolean("Working");
	}

	@Override
	public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		super.addToGoggleTooltip(tooltip, isPlayerSneaking);
		tooltip.add(Component.literal("    ").append(Component.translatable("goggles.soulscience.restructurator")
				.withStyle(ChatFormatting.GRAY)));
		Optional<RestructuringRecipe> recipe = level == null ? Optional.empty()
				: level.getRecipeManager().getRecipeFor(ModRecipes.RESTRUCTURING, inputs, level);
		if (recipe.isPresent() && progress > 0) {
			int pct = (int) (100 * progress / recipe.get().processingTime());
			tooltip.add(Component.literal("     " + pct + "%").withStyle(ChatFormatting.AQUA));
		} else if (Math.abs(getSpeed()) < REQUIRED_RPM) {
			tooltip.add(Component.literal("     ").append(Component.translatable("goggles.soulscience.needs_rpm",
					(int) REQUIRED_RPM)).withStyle(ChatFormatting.GOLD));
		}
		if (!tank.isResourceBlank()) {
			Component name = FluidVariantAttributes.getName(tank.getResource());
			tooltip.add(Component.literal("     ").append(name).append(": " + tank.amount * 1000 / FluidConstants.BUCKET + " mB")
					.withStyle(ChatFormatting.DARK_AQUA));
		}
		return true;
	}

	@Nullable
	public ItemStack peekOutput() {
		return output.getItem(0);
	}
}
