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

public class RecipeCraftedTrigger extends SimpleCriterionTrigger<TriggerInstance> {
    protected TriggerInstance createInstance(JsonObject jsonObject, Optional<ContextAwarePredicate> optional, DeserializationContext deserializationContext) {
        ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(jsonObject, "recipe_id"));
        List<ItemPredicate> list = ItemPredicate.fromJsonArray(jsonObject.get("ingredients"));
        return new TriggerInstance(optional, resourceLocation, list);
    }

    public void trigger(ServerPlayer serverPlayer, ResourceLocation resourceLocation, List<ItemStack> list) {
        this.trigger(serverPlayer, (triggerInstance) -> {
            return triggerInstance.matches(resourceLocation, list);
        });
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final ResourceLocation recipeId;
        private final List<ItemPredicate> predicates;

        public TriggerInstance(Optional<ContextAwarePredicate> optional, ResourceLocation resourceLocation, List<ItemPredicate> list) {
            super(optional);
            this.recipeId = resourceLocation;
            this.predicates = list;
        }

        public static Criterion<TriggerInstance> craftedItem(ResourceLocation resourceLocation, List<ItemPredicate.Builder> list) {
            return CriteriaTriggers.RECIPE_CRAFTED.createCriterion(new TriggerInstance(Optional.empty(), resourceLocation, list.stream().map(ItemPredicate.Builder::build).toList()));
        }

        public static Criterion<TriggerInstance> craftedItem(ResourceLocation resourceLocation) {
            return CriteriaTriggers.RECIPE_CRAFTED.createCriterion(new TriggerInstance(Optional.empty(), resourceLocation, List.of()));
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

