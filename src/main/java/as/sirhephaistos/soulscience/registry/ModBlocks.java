package as.sirhephaistos.soulscience.registry;

import as.sirhephaistos.soulscience.SoulScience;
import as.sirhephaistos.soulscience.block.ResonantSpawnerBlock;
import as.sirhephaistos.soulscience.machine.RestructuratorBlock;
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

	public static final Block RESTRUCTURATOR = new RestructuratorBlock(BlockBehaviour.Properties.of()
			.mapColor(MapColor.TERRACOTTA_YELLOW)
			.requiresCorrectToolForDrops()
			.strength(3.0F, 6.0F)
			.sound(SoundType.NETHERITE_BLOCK)
			.noOcclusion()
			.lightLevel(state -> 4));

	private ModBlocks() {}

	public static void register() {
		Registry.register(BuiltInRegistries.BLOCK, SoulScience.id("resonant_spawner"), RESONANT_SPAWNER);
		Registry.register(BuiltInRegistries.BLOCK, SoulScience.id("anima_restructurator"), RESTRUCTURATOR);
	}
}
