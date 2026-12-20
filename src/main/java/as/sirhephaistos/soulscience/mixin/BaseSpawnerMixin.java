package as.sirhephaistos.soulscience.mixin;

import as.sirhephaistos.soulscience.block.ResonantSpawnerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * An unbound Resonant Spawner counts as always having a player nearby, even when no player is in its dimension,
 * so it runs whenever its chunk is loaded and ticking (for example by a chunk loader).
 */
@Mixin(BaseSpawner.class)
public abstract class BaseSpawnerMixin {
	@Inject(method = "isNearPlayer", at = @At("HEAD"), cancellable = true)
	private void soulscience$unbound(Level level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
		if (level.getBlockEntity(pos) instanceof ResonantSpawnerBlockEntity spawner && spawner.isUnbound())
			cir.setReturnValue(true);
	}
}
