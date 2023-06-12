package net.minecraft.advancements.critereon;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;

public class RecipeCraftedTrigger extends SimpleCriterionTrigger<RecipeCraftedTrigger.TriggerInstance> {
    static final ResourceLocation ID = new ResourceLocation("recipe_crafted");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    protected RecipeCraftedTrigger.TriggerInstance createInstance(
        JsonObject json, ContextAwarePredicate predicate, DeserializationContext deserializationContext
    ) {
        ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(json, "recipe_id"));
        ItemPredicate[] itemPredicates = ItemPredicate.fromJsonArray(json.get("ingredients"));
        return new RecipeCraftedTrigger.TriggerInstance(predicate, resourceLocation, List.of(itemPredicates));
    }

    public void trigger(ServerPlayer player, ResourceLocation recipeId, List<ItemStack> items) {
        this.trigger(player, triggerInstance -> triggerInstance.matches(recipeId, items));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final ResourceLocation recipeId;
        private final List<ItemPredicate> predicates;

        public TriggerInstance(ContextAwarePredicate player, ResourceLocation recipeId, List<ItemPredicate> predicates) {
            super(RecipeCraftedTrigger.ID, player);
            this.recipeId = recipeId;
            this.predicates = predicates;
        }

        public static RecipeCraftedTrigger.TriggerInstance craftedItem(ResourceLocation recipeId, List<ItemPredicate> predicates) {
            return new RecipeCraftedTrigger.TriggerInstance(ContextAwarePredicate.ANY, recipeId, predicates);
        }

        public static RecipeCraftedTrigger.TriggerInstance craftedItem(ResourceLocation recipeId) {
            return new RecipeCraftedTrigger.TriggerInstance(ContextAwarePredicate.ANY, recipeId, List.of());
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
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject jsonObject = super.serializeToJson(conditions);
            jsonObject.addProperty("recipe_id", this.recipeId.toString());
            if (this.predicates.size() > 0) {
                JsonArray jsonArray = new JsonArray();

                for (ItemPredicate itemPredicate : this.predicates) {
                    jsonArray.add(itemPredicate.serializeToJson());
                }

                jsonObject.add("ingredients", jsonArray);
            }

            return jsonObject;
        }
    }
}

