package as.sirhephaistos.soulscience.registry;

import as.sirhephaistos.soulscience.SoulScience;
import as.sirhephaistos.soulscience.block.ResonantSpawnerBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class ModBlocks {
	public static final Block RESONANT_SPAWNER = new ResonantSpawnerBlock(BlockBehaviour.Properties.of()
			.mapColor(MapColor.STONE)
			.requiresCorrectToolForDrops()
			.strength(5.0F)
			.sound(SoundType.METAL)
			.noOcclusion()
			.lightLevel(state -> 6));

	private ModBlocks() {}

	public static void register() {
		Registry.register(BuiltInRegistries.BLOCK, SoulScience.id("resonant_spawner"), RESONANT_SPAWNER);
	}
}
