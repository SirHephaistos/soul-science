package as.sirhephaistos.soulscience.compat;

import as.sirhephaistos.soulscience.SoulScience;
import net.minecraft.server.level.ServerPlayer;
import vazkii.patchouli.api.PatchouliAPI;

/** Only loaded when Patchouli is present. */
public final class PatchouliCompat {
	private PatchouliCompat() {
	}

	public static void openCodex(ServerPlayer player) {
		PatchouliAPI.get().openBookGUI(player, SoulScience.id("codex"));
	}
}
