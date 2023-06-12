package net.minecraft.world.item.crafting;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;

public class SimpleCookingSerializer<T extends AbstractCookingRecipe> implements RecipeSerializer<T> {
    private final int defaultCookingTime;
    private final SimpleCookingSerializer.CookieBaker<T> factory;

    public SimpleCookingSerializer(SimpleCookingSerializer.CookieBaker<T> factory, int defaultCookingTime) {
        this.defaultCookingTime = defaultCookingTime;
        this.factory = factory;
    }

    public T fromJson(ResourceLocation recipeId, JsonObject json) {
        String string = GsonHelper.getAsString(json, "group", "");
        CookingBookCategory cookingBookCategory = CookingBookCategory.CODEC.byName(GsonHelper.getAsString(json, "category", null), CookingBookCategory.MISC);
        JsonElement jsonElement = GsonHelper.isArrayNode(json, "ingredient")
            ? GsonHelper.getAsJsonArray(json, "ingredient")
            : GsonHelper.getAsJsonObject(json, "ingredient");
        Ingredient ingredient = Ingredient.fromJson(jsonElement, false);
        String string2 = GsonHelper.getAsString(json, "result");
        ResourceLocation resourceLocation = new ResourceLocation(string2);
        ItemStack itemStack = new ItemStack(
            BuiltInRegistries.ITEM.getOptional(resourceLocation).orElseThrow(() -> new IllegalStateException("Item: " + string2 + " does not exist"))
        );
        float f = GsonHelper.getAsFloat(json, "experience", 0.0F);
        int i = GsonHelper.getAsInt(json, "cookingtime", this.defaultCookingTime);
        return this.factory.create(recipeId, string, cookingBookCategory, ingredient, itemStack, f, i);
    }

    public T fromNetwork(ResourceLocation recipeId, FriendlyByteBuf buffer) {
        String string = buffer.readUtf();
        CookingBookCategory cookingBookCategory = buffer.readEnum(CookingBookCategory.class);
        Ingredient ingredient = Ingredient.fromNetwork(buffer);
        ItemStack itemStack = buffer.readItem();
        float f = buffer.readFloat();
        int i = buffer.readVarInt();
        return this.factory.create(recipeId, string, cookingBookCategory, ingredient, itemStack, f, i);
    }

    public void toNetwork(FriendlyByteBuf buffer, T recipe) {
        buffer.writeUtf(recipe.group);
        buffer.writeEnum(recipe.category());
        recipe.ingredient.toNetwork(buffer);
        buffer.writeItem(recipe.result);
        buffer.writeFloat(recipe.experience);
        buffer.writeVarInt(recipe.cookingTime);
    }

    interface CookieBaker<T extends AbstractCookingRecipe> {
        T create(ResourceLocation id, String group, CookingBookCategory category, Ingredient ingredient, ItemStack result, float experience, int cookingTime);
    }
}

