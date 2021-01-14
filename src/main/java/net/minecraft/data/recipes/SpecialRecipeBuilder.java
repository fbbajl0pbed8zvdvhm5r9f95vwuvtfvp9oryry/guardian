package net.minecraft.data.recipes;

import com.google.gson.JsonObject;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleRecipeSerializer;

public class SpecialRecipeBuilder {
    private final SimpleRecipeSerializer<?> serializer;

    public SpecialRecipeBuilder(SimpleRecipeSerializer<?> serializer) {
        this.serializer = serializer;
    }

    public static SpecialRecipeBuilder special(SimpleRecipeSerializer<?> serializer) {
        return new SpecialRecipeBuilder(serializer);
    }

    /**
     * Builds this recipe into an {@link IFinishedRecipe}.
     */
    public void save(Consumer<FinishedRecipe> finishedRecipeConsumer, final String id) {
        finishedRecipeConsumer.accept(new FinishedRecipe() {
            @Override
            public void serializeRecipeData(JsonObject json) {
            }

            @Override
            public RecipeSerializer<?> getType() {
                return SpecialRecipeBuilder.this.serializer;
            }

            /**
             * Gets the ID for the recipe.
             */
            @Override
            public ResourceLocation getId() {
                return new ResourceLocation(id);
            }

            /**
             * Gets the JSON for the advancement that unlocks this recipe. Null if there is no advancement.
             */
            @Nullable
            @Override
            public JsonObject serializeAdvancement() {
                return null;
            }

            /**
             * Gets the ID for the advancement associated with this recipe. Should not be null if {@link #getAdvancementJson} is non-null.
             */
            @Override
            public ResourceLocation getAdvancementId() {
                return new ResourceLocation("");
            }
        });
    }
}

