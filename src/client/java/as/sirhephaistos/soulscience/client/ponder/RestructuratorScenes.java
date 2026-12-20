package as.sirhephaistos.soulscience.client.ponder;

import as.sirhephaistos.soulscience.machine.RestructuratorBlockEntity;
import as.sirhephaistos.soulscience.registry.ModItems;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public final class RestructuratorScenes {
	private RestructuratorScenes() {
	}

	public static void restructuring(SceneBuilder builder, SceneBuildingUtil util) {
		CreateSceneBuilder scene = new CreateSceneBuilder(builder);
		scene.title("restructurator", "Rebuilding Spawners with the Anima Restructurator");
		scene.configureBasePlate(0, 0, 5);
		scene.showBasePlate();

		BlockPos machine = util.grid().at(2, 2, 2);
		BlockPos motor = util.grid().at(2, 1, 2);
		Selection machineSel = util.select().position(machine);
		Selection motorSel = util.select().position(motor);
		Vec3 top = util.vector().topOf(machine);

		scene.idle(10);
		scene.world().setKineticSpeed(machineSel, 0);
		scene.world().setKineticSpeed(motorSel, 0);
		scene.world().showSection(machineSel, Direction.DOWN);
		scene.idle(15);
		scene.overlay().showText(70)
				.attachKeyFrame()
				.text("The Anima Restructurator rebuilds Shattered Spawners into Resonant Spawners")
				.pointAt(top)
				.placeNearTarget();
		scene.idle(80);

		scene.world().showSection(motorSel, Direction.DOWN);
		scene.idle(10);
		scene.world().setKineticSpeed(motorSel, 64);
		scene.world().setKineticSpeed(machineSel, 64);
		scene.effects().rotationSpeedIndicator(motor);
		scene.idle(10);
		scene.overlay().showText(70)
				.attachKeyFrame()
				.colored(PonderPalette.GREEN)
				.text("Power it with a shaft from below, at 64 RPM or more. Faster shafts work faster")
				.pointAt(util.vector().blockSurface(machine, Direction.DOWN))
				.placeNearTarget();
		scene.idle(80);

		ItemStack[] inputs = {
				new ItemStack(ModItems.SHATTERED_SPAWNER),
				new ItemStack(Items.ECHO_SHARD, 4),
				new ItemStack(Items.NETHERITE_SCRAP)
		};
		scene.overlay().showText(80)
				.attachKeyFrame()
				.text("Insert a Shattered Spawner, 4 Echo Shards and a Netherite Scrap by hand, funnel, hopper or belt")
				.pointAt(top)
				.placeNearTarget();
		for (ItemStack stack : inputs) {
			scene.overlay().showControls(top, Pointing.DOWN, 25).rightClick().withItem(stack);
			scene.idle(30);
		}
		scene.idle(10);

		Vec3 side = util.vector().blockSurface(machine, Direction.WEST);
		scene.overlay().showText(80)
				.attachKeyFrame()
				.colored(PonderPalette.BLUE)
				.text("Pipe in 1000 mB of Liquid Experience from any side. Without Create Enchantment Industry, 16 Experience Nuggets are used instead")
				.pointAt(side)
				.placeNearTarget();
		scene.overlay().showControls(side, Pointing.LEFT, 60).withItem(new ItemStack(Items.EXPERIENCE_BOTTLE));
		scene.idle(90);

		scene.world().modifyBlockEntity(machine, RestructuratorBlockEntity.class, be -> be.setPonderWorking(true));
		scene.overlay().showText(70)
				.attachKeyFrame()
				.text("The rings speed up and the core pulses while it works")
				.pointAt(top)
				.placeNearTarget();
		scene.idle(90);
		scene.world().modifyBlockEntity(machine, RestructuratorBlockEntity.class, be -> be.setPonderWorking(false));
		scene.effects().indicateSuccess(machine);
		scene.idle(15);

		scene.overlay().showControls(top, Pointing.DOWN, 40).rightClick().withItem(new ItemStack(ModItems.RESONANT_SPAWNER));
		scene.overlay().showText(80)
				.attachKeyFrame()
				.text("Use it with an empty hand to take the Resonant Spawner. With nothing finished, an empty hand takes the inputs back")
				.pointAt(top)
				.placeNearTarget();
		scene.idle(90);
		scene.markAsFinished();
	}
}
