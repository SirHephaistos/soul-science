package as.sirhephaistos.soulscience.client;

import as.sirhephaistos.soulscience.block.SpawnerSettings;
import as.sirhephaistos.soulscience.config.SoulConfig;
import as.sirhephaistos.soulscience.item.ConfiguratorItem;
import as.sirhephaistos.soulscience.network.ModNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;
import java.util.function.IntFunction;

/** Sliders for the six spawner values; Apply sends them to the server, which clamps them to the config bounds. */
public class ConfiguratorScreen extends Screen {
	private static final int SLIDER_W = 220;
	private static final int ROW = 24;

	private final BlockPos pos;
	private IntSlider minDelay, maxDelay, count, nearby, playerRange, spawnRange;
	private Button pasteButton;

	public ConfiguratorScreen(BlockPos pos, SpawnerSettings current) {
		super(Component.translatable("screen.soulscience.configurator"));
		this.pos = pos;
		this.initial = current;
	}

	private SpawnerSettings initial;

	@Override
	protected void init() {
		SoulConfig.Bounds b = SoulConfig.get().configuratorBounds;
		int x = (width - SLIDER_W) / 2;
		int y = height / 2 - 92;
		IntFunction<Component> seconds = t -> Component.literal(String.format("%.1f s", t / 20f));
		IntFunction<Component> plain = v -> Component.literal(String.valueOf(v));
		IntFunction<Component> blocks = v -> Component.translatable("screen.soulscience.blocks", v);

		minDelay = addRenderableWidget(new IntSlider(x, y, "screen.soulscience.min_delay", b.minDelayTicks, b.maxDelayTicks, initial.minDelay(), seconds));
		maxDelay = addRenderableWidget(new IntSlider(x, y + ROW, "screen.soulscience.max_delay", b.minDelayTicks, b.maxDelayTicks, initial.maxDelay(), seconds));
		count = addRenderableWidget(new IntSlider(x, y + ROW * 2, "screen.soulscience.spawn_count", 1, b.maxSpawnCount, initial.spawnCount(), plain));
		nearby = addRenderableWidget(new IntSlider(x, y + ROW * 3, "screen.soulscience.max_nearby", 1, b.maxNearbyEntities, initial.maxNearby(), plain));
		playerRange = addRenderableWidget(new IntSlider(x, y + ROW * 4, "screen.soulscience.player_range", b.minPlayerRange, b.maxPlayerRange, initial.playerRange(), blocks));
		spawnRange = addRenderableWidget(new IntSlider(x, y + ROW * 5, "screen.soulscience.spawn_range", 1, b.maxSpawnRange, initial.spawnRange(), blocks));

		int by = y + ROW * 6 + 8;
		int bw = (SLIDER_W - 12) / 4;
		addRenderableWidget(Button.builder(Component.translatable("screen.soulscience.apply"), btn -> apply())
				.bounds(x, by, bw, 20).build());
		addRenderableWidget(Button.builder(Component.translatable("screen.soulscience.copy"), btn -> copy())
				.bounds(x + bw + 4, by, bw, 20).build());
		pasteButton = addRenderableWidget(Button.builder(Component.translatable("screen.soulscience.paste"), btn -> paste())
				.bounds(x + (bw + 4) * 2, by, bw, 20).build());
		pasteButton.active = clipboard().isPresent();
		addRenderableWidget(Button.builder(Component.translatable("gui.done"), btn -> onClose())
				.bounds(x + (bw + 4) * 3, by, bw, 20).build());
	}

	private SpawnerSettings current() {
		int min = minDelay.intValue();
		return new SpawnerSettings(min, Math.max(min, maxDelay.intValue()), count.intValue(), nearby.intValue(),
				playerRange.intValue(), spawnRange.intValue());
	}

	private void apply() {
		FriendlyByteBuf buf = PacketByteBufs.create();
		buf.writeBlockPos(pos);
		current().write(buf);
		ClientPlayNetworking.send(ModNetworking.APPLY, buf);
	}

	private void copy() {
		FriendlyByteBuf buf = PacketByteBufs.create();
		buf.writeBlockPos(pos);
		ClientPlayNetworking.send(ModNetworking.COPY, buf);
		pasteButton.active = true;
		// The server writes the spawner's applied settings; mirror them locally so Paste works right away.
		heldConfigurator().ifPresent(stack -> ConfiguratorItem.setClipboard(stack, current()));
	}

	private void paste() {
		clipboard().ifPresent(s -> {
			initial = s;
			rebuildWidgets();
		});
	}

	private Optional<ItemStack> heldConfigurator() {
		var player = Minecraft.getInstance().player;
		if (player == null) return Optional.empty();
		for (InteractionHand hand : InteractionHand.values()) {
			ItemStack stack = player.getItemInHand(hand);
			if (stack.getItem() instanceof ConfiguratorItem) return Optional.of(stack);
		}
		return Optional.empty();
	}

	private Optional<SpawnerSettings> clipboard() {
		return heldConfigurator().flatMap(ConfiguratorItem::getClipboard);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		renderBackground(g);
		g.drawCenteredString(font, title, width / 2, height / 2 - 112, 0x3FE0D0);
		super.render(g, mouseX, mouseY, partialTick);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private static class IntSlider extends AbstractSliderButton {
		private final String key;
		private final int min, max;
		private final IntFunction<Component> format;

		IntSlider(int x, int y, String key, int min, int max, int value, IntFunction<Component> format) {
			super(x, y, SLIDER_W, 20, Component.empty(), max == min ? 0 : (Mth.clamp(value, min, max) - min) / (double) (max - min));
			this.key = key;
			this.min = min;
			this.max = max;
			this.format = format;
			updateMessage();
		}

		int intValue() {
			return min + (int) Math.round(value * (max - min));
		}

		@Override
		protected void updateMessage() {
			setMessage(Component.translatable(key, format.apply(intValue())));
		}

		@Override
		protected void applyValue() {}
	}
}
