package as.sirhephaistos.soulscience.client;

import as.sirhephaistos.soulscience.block.ResonantSpawnerBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;

/** Same spinning mob as the vanilla spawner renderer. */
public class ResonantSpawnerRenderer implements BlockEntityRenderer<ResonantSpawnerBlockEntity> {
	private final EntityRenderDispatcher entityRenderer;

	public ResonantSpawnerRenderer(BlockEntityRendererProvider.Context context) {
		this.entityRenderer = context.getEntityRenderer();
	}

	@Override
	public void render(ResonantSpawnerBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
		Level level = be.getLevel();
		if (level == null || !be.hasEntity()) return;
		BaseSpawner spawner = be.getSpawner();
		Entity entity = spawner.getOrCreateDisplayEntity(level, level.getRandom(), be.getBlockPos());
		if (entity == null) return;

		pose.pushPose();
		pose.translate(0.5F, 0.0F, 0.5F);
		float scale = 0.53125F;
		float size = Math.max(entity.getBbWidth(), entity.getBbHeight());
		if (size > 1.0F) scale /= size;
		pose.translate(0.0F, 0.4F, 0.0F);
		pose.mulPose(Axis.YP.rotationDegrees((float) Mth.lerp(partialTick, spawner.getoSpin(), spawner.getSpin()) * 10.0F));
		pose.translate(0.0F, -0.2F, 0.0F);
		pose.mulPose(Axis.XP.rotationDegrees(-30.0F));
		pose.scale(scale, scale, scale);
		entityRenderer.render(entity, 0.0, 0.0, 0.0, 0.0F, partialTick, pose, buffers, light);
		pose.popPose();
	}
}
