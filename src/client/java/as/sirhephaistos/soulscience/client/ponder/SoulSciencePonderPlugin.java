package as.sirhephaistos.soulscience.client.ponder;

import as.sirhephaistos.soulscience.SoulScience;
import as.sirhephaistos.soulscience.registry.ModItems;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

public class SoulSciencePonderPlugin implements PonderPlugin {
	@Override
	public String getModId() {
		return SoulScience.MOD_ID;
	}

	@Override
	public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
		helper.forComponents(BuiltInRegistries.ITEM.getKey(ModItems.ANIMA_RESTRUCTURATOR))
				.addStoryBoard("restructurator", RestructuratorScenes::restructuring);
	}
}
