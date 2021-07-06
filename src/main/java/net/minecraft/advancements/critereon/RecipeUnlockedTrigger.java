package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.crafting.Recipe;

public class RecipeUnlockedTrigger extends SimpleCriterionTrigger<RecipeUnlockedTrigger.TriggerInstance> {
    static final ResourceLocation ID = new ResourceLocation("recipe_unlocked");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    public RecipeUnlockedTrigger.TriggerInstance createInstance(
        JsonObject json, EntityPredicate.Composite entityPredicate, DeserializationContext conditionsParser
    ) {
        ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(json, "recipe"));
        return new RecipeUnlockedTrigger.TriggerInstance(entityPredicate, resourceLocation);
    }

    public void trigger(ServerPlayer player, Recipe<?> recipe) {
        this.trigger(player, instance -> instance.matches(recipe));
    }

    public static RecipeUnlockedTrigger.TriggerInstance unlocked(ResourceLocation recipe) {
        return new RecipeUnlockedTrigger.TriggerInstance(EntityPredicate.Composite.ANY, recipe);
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final ResourceLocation recipe;

        public TriggerInstance(EntityPredicate.Composite player, ResourceLocation recipe) {
            super(RecipeUnlockedTrigger.ID, player);
            this.recipe = recipe;
        }

        @Override
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject jsonObject = super.serializeToJson(conditions);
            jsonObject.addProperty("recipe", this.recipe.toString());
            return jsonObject;
        }

        public boolean matches(Recipe<?> recipe) {
            return this.recipe.equals(recipe.getId());
        }
    }
}

