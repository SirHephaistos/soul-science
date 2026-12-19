package as.sirhephaistos.soulscience.registry;

import as.sirhephaistos.soulscience.SoulScience;
import as.sirhephaistos.soulscience.block.ResonantSpawnerBlockEntity;
import as.sirhephaistos.soulscience.machine.RestructuratorBlockEntity;
import com.simibubi.create.api.stress.BlockStressValues;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {
	/** Stress impact per RPM, like Create's own machines (Mechanical Mixer is 4). */
	public static final double RESTRUCTURATOR_STRESS = 8.0;

	public static BlockEntityType<ResonantSpawnerBlockEntity> RESONANT_SPAWNER;
	public static BlockEntityType<RestructuratorBlockEntity> RESTRUCTURATOR;

	private ModBlockEntities() {}

	public static void register() {
		RESONANT_SPAWNER = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, SoulScience.id("resonant_spawner"),
				FabricBlockEntityTypeBuilder.create(ResonantSpawnerBlockEntity::new, ModBlocks.RESONANT_SPAWNER).build());
		RESTRUCTURATOR = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, SoulScience.id("anima_restructurator"),
				FabricBlockEntityTypeBuilder.create((pos, state) -> new RestructuratorBlockEntity(RESTRUCTURATOR, pos, state),
						ModBlocks.RESTRUCTURATOR).build());

		ItemStorage.SIDED.registerForBlockEntity((be, side) -> be.itemStorage, RESTRUCTURATOR);
		FluidStorage.SIDED.registerForBlockEntity((be, side) -> be.fluidStorage(), RESTRUCTURATOR);
		BlockStressValues.IMPACTS.register(ModBlocks.RESTRUCTURATOR, () -> RESTRUCTURATOR_STRESS);
	}
}
