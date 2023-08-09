package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.crafting.Recipe;

public class RecipeUnlockedTrigger extends SimpleCriterionTrigger<TriggerInstance> {
    static final ResourceLocation ID = new ResourceLocation("recipe_unlocked");

    public ResourceLocation getId() {
        return ID;
    }

    public TriggerInstance createInstance(JsonObject jsonObject, Optional<ContextAwarePredicate> optional, DeserializationContext deserializationContext) {
        ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(jsonObject, "recipe"));
        return new TriggerInstance(optional, resourceLocation);
    }

    public void trigger(ServerPlayer serverPlayer, Recipe<?> recipe) {
        this.trigger(serverPlayer, (triggerInstance) -> {
            return triggerInstance.matches(recipe);
        });
    }

    public static TriggerInstance unlocked(ResourceLocation resourceLocation) {
        return new TriggerInstance(Optional.empty(), resourceLocation);
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final ResourceLocation recipe;

        public TriggerInstance(Optional<ContextAwarePredicate> optional, ResourceLocation resourceLocation) {
            super(RecipeUnlockedTrigger.ID, optional);
            this.recipe = resourceLocation;
        }

        public JsonObject serializeToJson() {
            JsonObject jsonObject = super.serializeToJson();
            jsonObject.addProperty("recipe", this.recipe.toString());
            return jsonObject;
        }

        public boolean matches(Recipe<?> recipe) {
            return this.recipe.equals(recipe.getId());
        }
    }
}

