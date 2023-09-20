package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;

public class RecipeCraftedTrigger extends SimpleCriterionTrigger<RecipeCraftedTrigger.TriggerInstance> {
    protected RecipeCraftedTrigger.TriggerInstance createInstance(
        JsonObject json, Optional<ContextAwarePredicate> player, DeserializationContext deserializationContext
    ) {
        ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(json, "recipe_id"));
        List<ItemPredicate> list = ItemPredicate.fromJsonArray(json.get("ingredients"));
        return new RecipeCraftedTrigger.TriggerInstance(player, resourceLocation, list);
    }

    public void trigger(ServerPlayer player, ResourceLocation recipeId, List<ItemStack> items) {
        this.trigger(player, triggerInstance -> triggerInstance.matches(recipeId, items));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final ResourceLocation recipeId;
        private final List<ItemPredicate> predicates;

        public TriggerInstance(Optional<ContextAwarePredicate> player, ResourceLocation recipeId, List<ItemPredicate> predicates) {
            super(player);
            this.recipeId = recipeId;
            this.predicates = predicates;
        }

        public static Criterion<RecipeCraftedTrigger.TriggerInstance> craftedItem(ResourceLocation recipeId, List<ItemPredicate.Builder> predicates) {
            return CriteriaTriggers.RECIPE_CRAFTED
                .createCriterion(
                    new RecipeCraftedTrigger.TriggerInstance(Optional.empty(), recipeId, predicates.stream().map(ItemPredicate.Builder::build).toList())
                );
        }

        public static Criterion<RecipeCraftedTrigger.TriggerInstance> craftedItem(ResourceLocation recipeId) {
            return CriteriaTriggers.RECIPE_CRAFTED.createCriterion(new RecipeCraftedTrigger.TriggerInstance(Optional.empty(), recipeId, List.of()));
        }

        boolean matches(ResourceLocation recipeId, List<ItemStack> items) {
            if (!recipeId.equals(this.recipeId)) {
                return false;
            }

            List<ItemStack> list = new ArrayList<>(items);

            for (ItemPredicate itemPredicate : this.predicates) {
                boolean bl = false;
                Iterator<ItemStack> iterator = list.iterator();

                while (iterator.hasNext()) {
                    if (itemPredicate.matches(iterator.next())) {
                        iterator.remove();
                        bl = true;
                        break;
                    }
                }

                if (!bl) {
                    return false;
                }
            }

            return true;
        }

        @Override
        public JsonObject serializeToJson() {
            JsonObject jsonObject = super.serializeToJson();
            jsonObject.addProperty("recipe_id", this.recipeId.toString());
            if (!this.predicates.isEmpty()) {
                jsonObject.add("ingredients", ItemPredicate.serializeToJsonArray(this.predicates));
            }

            return jsonObject;
        }
    }
}

