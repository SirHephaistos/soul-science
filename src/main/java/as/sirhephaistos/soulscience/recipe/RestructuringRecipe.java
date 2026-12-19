package as.sirhephaistos.soulscience.recipe;

import as.sirhephaistos.soulscience.registry.ModRecipes;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Anima Restructurator recipe. JSON:
 * <pre>
 * {"type": "soulscience:restructuring",
 *  "ingredients": [{"ingredient": {"item": "soulscience:shattered_spawner"}, "count": 1}, ...],
 *  "fluid": {"fluid": "create_enchantment_industry:experience", "amount": 1000},   // optional, mB
 *  "processing_time": 600,   // ticks at 64 RPM; faster shafts finish sooner
 *  "result": {"item": "soulscience:resonant_spawner"}}
 * </pre>
 */
public class RestructuringRecipe implements Recipe<Container> {
	public record CountedIngredient(Ingredient ingredient, int count) {}

	private final ResourceLocation id;
	private final List<CountedIngredient> ingredients;
	@Nullable
	private final ResourceLocation fluidId;
	private final int fluidMb;
	private final int processingTime;
	private final ItemStack result;

	public RestructuringRecipe(ResourceLocation id, List<CountedIngredient> ingredients, @Nullable ResourceLocation fluidId,
			int fluidMb, int processingTime, ItemStack result) {
		this.id = id;
		this.ingredients = ingredients;
		this.fluidId = fluidId;
		this.fluidMb = fluidMb;
		this.processingTime = processingTime;
		this.result = result;
	}

	public List<CountedIngredient> countedIngredients() {
		return ingredients;
	}

	/** The required fluid, or {@link Fluids#EMPTY} when the recipe needs none or the fluid's mod is absent. */
	public Fluid fluid() {
		return fluidId == null ? Fluids.EMPTY : BuiltInRegistries.FLUID.get(fluidId);
	}

	public boolean needsFluid() {
		return fluidId != null && fluidMb > 0;
	}

	public int fluidMb() {
		return fluidMb;
	}

	public int processingTime() {
		return processingTime;
	}

	public ItemStack result() {
		return result;
	}

	public boolean usesItem(ItemStack stack) {
		for (CountedIngredient c : ingredients) if (c.ingredient().test(stack)) return true;
		return false;
	}

	@Override
	public boolean matches(Container container, Level level) {
		for (CountedIngredient c : ingredients) {
			int found = 0;
			for (int i = 0; i < container.getContainerSize(); i++) {
				ItemStack stack = container.getItem(i);
				if (c.ingredient().test(stack)) found += stack.getCount();
			}
			if (found < c.count()) return false;
		}
		return true;
	}

	@Override
	public ItemStack assemble(Container container, RegistryAccess access) {
		return result.copy();
	}

	@Override
	public boolean canCraftInDimensions(int width, int height) {
		return true;
	}

	@Override
	public ItemStack getResultItem(RegistryAccess access) {
		return result;
	}

	@Override
	public NonNullList<Ingredient> getIngredients() {
		NonNullList<Ingredient> list = NonNullList.create();
		for (CountedIngredient c : ingredients) list.add(c.ingredient());
		return list;
	}

	@Override
	public boolean isSpecial() {
		return true; // keeps it out of the vanilla recipe book
	}

	@Override
	public ResourceLocation getId() {
		return id;
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return ModRecipes.RESTRUCTURING_SERIALIZER;
	}

	@Override
	public RecipeType<?> getType() {
		return ModRecipes.RESTRUCTURING;
	}

	public static class Serializer implements RecipeSerializer<RestructuringRecipe> {
		@Override
		public RestructuringRecipe fromJson(ResourceLocation id, JsonObject json) {
			List<CountedIngredient> ingredients = new ArrayList<>();
			JsonArray array = GsonHelper.getAsJsonArray(json, "ingredients");
			for (JsonElement element : array) {
				JsonObject entry = element.getAsJsonObject();
				ingredients.add(new CountedIngredient(Ingredient.fromJson(entry.get("ingredient")),
						GsonHelper.getAsInt(entry, "count", 1)));
			}
			ResourceLocation fluid = null;
			int mb = 0;
			if (json.has("fluid")) {
				JsonObject f = GsonHelper.getAsJsonObject(json, "fluid");
				fluid = new ResourceLocation(GsonHelper.getAsString(f, "fluid"));
				mb = GsonHelper.getAsInt(f, "amount");
			}
			int time = GsonHelper.getAsInt(json, "processing_time", 600);
			ItemStack result = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result"));
			return new RestructuringRecipe(id, ingredients, fluid, mb, time, result);
		}

		@Override
		public RestructuringRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
			int n = buf.readVarInt();
			List<CountedIngredient> ingredients = new ArrayList<>(n);
			for (int i = 0; i < n; i++) ingredients.add(new CountedIngredient(Ingredient.fromNetwork(buf), buf.readVarInt()));
			ResourceLocation fluid = buf.readBoolean() ? buf.readResourceLocation() : null;
			int mb = buf.readVarInt();
			int time = buf.readVarInt();
			ItemStack result = buf.readItem();
			return new RestructuringRecipe(id, ingredients, fluid, mb, time, result);
		}

		@Override
		public void toNetwork(FriendlyByteBuf buf, RestructuringRecipe recipe) {
			buf.writeVarInt(recipe.ingredients.size());
			for (CountedIngredient c : recipe.ingredients) {
				c.ingredient().toNetwork(buf);
				buf.writeVarInt(c.count());
			}
			buf.writeBoolean(recipe.fluidId != null);
			if (recipe.fluidId != null) buf.writeResourceLocation(recipe.fluidId);
			buf.writeVarInt(recipe.fluidMb);
			buf.writeVarInt(recipe.processingTime);
			buf.writeItem(recipe.result);
		}
	}
}
