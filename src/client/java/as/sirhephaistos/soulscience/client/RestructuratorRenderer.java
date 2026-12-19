package as.sirhephaistos.soulscience.client;

import as.sirhephaistos.soulscience.SoulScience;
import as.sirhephaistos.soulscience.machine.RestructuratorBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Moving parts of the Anima Restructurator. The casing is the static block model; the two rings follow the
 * shaft (inner one counter-rotating at 1.5x) and the soul core bobs and glows while a recipe runs.
 */
public class RestructuratorRenderer extends KineticBlockEntityRenderer<RestructuratorBlockEntity> {
	private static PartialModel RING_OUTER;
	private static PartialModel RING_INNER;
	private static PartialModel CORE;

	public static void initPartials() {
		RING_OUTER = PartialModel.of(SoulScience.id("block/anima_restructurator/ring_outer"));
		RING_INNER = PartialModel.of(SoulScience.id("block/anima_restructurator/ring_inner"));
		CORE = PartialModel.of(SoulScience.id("block/anima_restructurator/core"));
	}

	public RestructuratorRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public boolean shouldRenderOffScreen(RestructuratorBlockEntity be) {
		return true;
	}

	@Override
	protected void renderSafe(RestructuratorBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
			int light, int overlay) {
		BlockState state = be.getBlockState();
		VertexConsumer cutout = buffer.getBuffer(RenderType.cutout());
		float angle = getAngleForBe(be, be.getBlockPos(), Direction.Axis.Y);

		CachedBuffers.partial(RING_OUTER, state)
				.rotateCentered(angle, Direction.UP)
				.light(light)
				.renderInto(ms, cutout);
		CachedBuffers.partial(RING_INNER, state)
				.rotateCentered(-1.5F * angle, Direction.UP)
				.light(light)
				.renderInto(ms, cutout);

		// Create's half shaft from below, turning with the network.
		standardKineticRotationTransform(CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state, Direction.DOWN), be, light)
				.renderInto(ms, buffer.getBuffer(RenderType.solid()));

		// Core: pivot (8, 11.25, 8) px. Idle: +-0.15 px bob / 4 s, 20 deg/s. Working: +-0.35 px / 2 s, 90 deg/s, 1.0-1.12 pulse / 1 s.
		float time = AnimationTickHolder.getRenderTime(be.getLevel());
		boolean working = be.isWorking();
		float px = 1F / 16F;
		float bob = working ? Mth.sin(time * Mth.TWO_PI / 40F) * 0.35F * px : Mth.sin(time * Mth.TWO_PI / 80F) * 0.15F * px;
		float spin = (time * (working ? 4.5F : 1F)) % 360F * Mth.DEG_TO_RAD;
		float pulse = working ? 1.06F + 0.06F * Mth.sin(time * Mth.TWO_PI / 20F) : 1.0F;
		float pivotY = 11.25F * px;
		CachedBuffers.partial(CORE, state)
				.translate(0, bob, 0)
				.rotateCentered(spin, Direction.UP)
				.translate(0.5F, pivotY, 0.5F)
				.scale(pulse)
				.translate(-0.5F, -pivotY, -0.5F)
				.light(LightTexture.FULL_BRIGHT)
				.renderInto(ms, cutout);
	}
}
