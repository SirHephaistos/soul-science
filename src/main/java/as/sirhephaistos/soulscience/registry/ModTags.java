package as.sirhephaistos.soulscience.registry;

import as.sirhephaistos.soulscience.SoulScience;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

public final class ModTags {
	/** Entities the Soul Siphon refuses to sequence (bosses by default). */
	public static final TagKey<EntityType<?>> UNSEQUENCEABLE =
			TagKey.create(Registries.ENTITY_TYPE, SoulScience.id("unsequenceable"));

	private ModTags() {}
}
