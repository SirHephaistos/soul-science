package as.sirhephaistos.soulscience.registry;

import as.sirhephaistos.soulscience.SoulScience;
import as.sirhephaistos.soulscience.recipe.RestructuringRecipe;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public final class ModRecipes {
	public static final RecipeType<RestructuringRecipe> RESTRUCTURING = new RecipeType<>() {
		@Override
		public String toString() {
			return "soulscience:restructuring";
		}
	};
	public static final RecipeSerializer<RestructuringRecipe> RESTRUCTURING_SERIALIZER = new RestructuringRecipe.Serializer();

	private ModRecipes() {}

	public static void register() {
		Registry.register(BuiltInRegistries.RECIPE_TYPE, SoulScience.id("restructuring"), RESTRUCTURING);
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, SoulScience.id("restructuring"), RESTRUCTURING_SERIALIZER);
	}
}
