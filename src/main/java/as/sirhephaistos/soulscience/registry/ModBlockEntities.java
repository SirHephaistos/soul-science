package as.sirhephaistos.soulscience.registry;

import as.sirhephaistos.soulscience.SoulScience;
import as.sirhephaistos.soulscience.block.ResonantSpawnerBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {
	public static BlockEntityType<ResonantSpawnerBlockEntity> RESONANT_SPAWNER;

	private ModBlockEntities() {}

	public static void register() {
		RESONANT_SPAWNER = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, SoulScience.id("resonant_spawner"),
				FabricBlockEntityTypeBuilder.create(ResonantSpawnerBlockEntity::new, ModBlocks.RESONANT_SPAWNER).build());
	}
}
