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

public class RecipeCraftedTrigger extends SimpleCriterionTrigger<TriggerInstance> {
    static final ResourceLocation ID = new ResourceLocation("recipe_crafted");

    public ResourceLocation getId() {
        return ID;
    }

    protected TriggerInstance createInstance(JsonObject jsonObject, ContextAwarePredicate contextAwarePredicate, DeserializationContext deserializationContext) {
        ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(jsonObject, "recipe_id"));
        ItemPredicate[] itemPredicates = ItemPredicate.fromJsonArray(jsonObject.get("ingredients"));
        return new TriggerInstance(contextAwarePredicate, resourceLocation, List.of(itemPredicates));
    }

    public void trigger(ServerPlayer serverPlayer, ResourceLocation resourceLocation, List<ItemStack> list) {
        this.trigger(serverPlayer, (triggerInstance) -> {
            return triggerInstance.matches(resourceLocation, list);
        });
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final ResourceLocation recipeId;
        private final List<ItemPredicate> predicates;

        public TriggerInstance(ContextAwarePredicate contextAwarePredicate, ResourceLocation resourceLocation, List<ItemPredicate> list) {
            super(RecipeCraftedTrigger.ID, contextAwarePredicate);
            this.recipeId = resourceLocation;
            this.predicates = list;
        }

        public static TriggerInstance craftedItem(ResourceLocation resourceLocation, List<ItemPredicate> list) {
            return new TriggerInstance(ContextAwarePredicate.ANY, resourceLocation, list);
        }

        public static TriggerInstance craftedItem(ResourceLocation resourceLocation) {
            return new TriggerInstance(ContextAwarePredicate.ANY, resourceLocation, List.of());
        }

        boolean matches(ResourceLocation resourceLocation, List<ItemStack> list) {
            if (!resourceLocation.equals(this.recipeId)) {
                return false;
            } else {
                List<ItemStack> list2 = new ArrayList(list);
                Iterator var4 = this.predicates.iterator();

                boolean bl;
                do {
                    if (!var4.hasNext()) {
                        return true;
                    }

                    ItemPredicate itemPredicate = (ItemPredicate)var4.next();
                    bl = false;
                    Iterator<ItemStack> iterator = list2.iterator();

                    while(iterator.hasNext()) {
                        if (itemPredicate.matches((ItemStack)iterator.next())) {
                            iterator.remove();
                            bl = true;
                            break;
                        }
                    }
                } while(bl);

                return false;
            }
        }

        public JsonObject serializeToJson(SerializationContext serializationContext) {
            JsonObject jsonObject = super.serializeToJson(serializationContext);
            jsonObject.addProperty("recipe_id", this.recipeId.toString());
            if (this.predicates.size() > 0) {
                JsonArray jsonArray = new JsonArray();
                Iterator var4 = this.predicates.iterator();

                while(var4.hasNext()) {
                    ItemPredicate itemPredicate = (ItemPredicate)var4.next();
                    jsonArray.add(itemPredicate.serializeToJson());
                }

                jsonObject.add("ingredients", jsonArray);
            }

            return jsonObject;
        }
    }
}

