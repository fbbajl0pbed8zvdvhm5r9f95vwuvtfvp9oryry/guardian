package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.core.HolderSet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public class InventoryChangeTrigger extends SimpleCriterionTrigger<InventoryChangeTrigger.TriggerInstance> {
    public InventoryChangeTrigger.TriggerInstance createInstance(
        JsonObject json, Optional<ContextAwarePredicate> player, DeserializationContext deserializationContext
    ) {
        JsonObject jsonObject = GsonHelper.getAsJsonObject(json, "slots", new JsonObject());
        MinMaxBounds.Ints ints = MinMaxBounds.Ints.fromJson(jsonObject.get("occupied"));
        MinMaxBounds.Ints ints2 = MinMaxBounds.Ints.fromJson(jsonObject.get("full"));
        MinMaxBounds.Ints ints3 = MinMaxBounds.Ints.fromJson(jsonObject.get("empty"));
        List<ItemPredicate> list = ItemPredicate.fromJsonArray(json.get("items"));
        return new InventoryChangeTrigger.TriggerInstance(player, ints, ints2, ints3, list);
    }

    public void trigger(ServerPlayer player, Inventory inventory, ItemStack stack) {
        int i = 0;
        int j = 0;
        int k = 0;

        for (int l = 0; l < inventory.getContainerSize(); l++) {
            ItemStack itemStack = inventory.getItem(l);
            if (itemStack.isEmpty()) {
                j++;
            } else {
                k++;
                if (itemStack.getCount() >= itemStack.getMaxStackSize()) {
                    i++;
                }
            }
        }

        this.trigger(player, inventory, stack, i, j, k);
    }

    private void trigger(ServerPlayer player, Inventory inventory, ItemStack stack, int full, int empty, int occupied) {
        this.trigger(player, instance -> instance.matches(inventory, stack, full, empty, occupied));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final MinMaxBounds.Ints slotsOccupied;
        private final MinMaxBounds.Ints slotsFull;
        private final MinMaxBounds.Ints slotsEmpty;
        private final List<ItemPredicate> predicates;

        public TriggerInstance(
            Optional<ContextAwarePredicate> player,
            MinMaxBounds.Ints slotsOccupied,
            MinMaxBounds.Ints slotsFull,
            MinMaxBounds.Ints slotsEmpty,
            List<ItemPredicate> predicates
        ) {
            super(player);
            this.slotsOccupied = slotsOccupied;
            this.slotsFull = slotsFull;
            this.slotsEmpty = slotsEmpty;
            this.predicates = predicates;
        }

        public static Criterion<InventoryChangeTrigger.TriggerInstance> hasItems(ItemPredicate.Builder... items) {
            return hasItems(Stream.of(items).map(ItemPredicate.Builder::build).toArray(ItemPredicate[]::new));
        }

        public static Criterion<InventoryChangeTrigger.TriggerInstance> hasItems(ItemPredicate... items) {
            return CriteriaTriggers.INVENTORY_CHANGED
                .createCriterion(
                    new InventoryChangeTrigger.TriggerInstance(
                        Optional.empty(), MinMaxBounds.Ints.ANY, MinMaxBounds.Ints.ANY, MinMaxBounds.Ints.ANY, List.of(items)
                    )
                );
        }

        public static Criterion<InventoryChangeTrigger.TriggerInstance> hasItems(ItemLike... items) {
            ItemPredicate[] itemPredicates = new ItemPredicate[items.length];

            for (int i = 0; i < items.length; i++) {
                itemPredicates[i] = new ItemPredicate(
                    Optional.empty(),
                    Optional.of(HolderSet.direct(items[i].asItem().builtInRegistryHolder())),
                    MinMaxBounds.Ints.ANY,
                    MinMaxBounds.Ints.ANY,
                    List.of(),
                    List.of(),
                    Optional.empty(),
                    Optional.empty()
                );
            }

            return hasItems(itemPredicates);
        }

        @Override
        public JsonObject serializeToJson() {
            JsonObject jsonObject = super.serializeToJson();
            if (!this.slotsOccupied.isAny() || !this.slotsFull.isAny() || !this.slotsEmpty.isAny()) {
                JsonObject jsonObject2 = new JsonObject();
                jsonObject2.add("occupied", this.slotsOccupied.serializeToJson());
                jsonObject2.add("full", this.slotsFull.serializeToJson());
                jsonObject2.add("empty", this.slotsEmpty.serializeToJson());
                jsonObject.add("slots", jsonObject2);
            }

            if (!this.predicates.isEmpty()) {
                jsonObject.add("items", ItemPredicate.serializeToJsonArray(this.predicates));
            }

            return jsonObject;
        }

        public boolean matches(Inventory inventory, ItemStack stack, int full, int empty, int occupied) {
            if (!this.slotsFull.matches(full)) {
                return false;
            }

            if (!this.slotsEmpty.matches(empty)) {
                return false;
            }

            if (!this.slotsOccupied.matches(occupied)) {
                return false;
            }

            if (this.predicates.isEmpty()) {
                return true;
            }

            if (this.predicates.size() != 1) {
                List<ItemPredicate> list = new ObjectArrayList<>(this.predicates);
                int i = inventory.getContainerSize();

                for (int j = 0; j < i; j++) {
                    if (list.isEmpty()) {
                        return true;
                    }

                    ItemStack itemStack = inventory.getItem(j);
                    if (!itemStack.isEmpty()) {
                        list.removeIf(itemPredicate -> itemPredicate.matches(itemStack));
                    }
                }

                return list.isEmpty();
            } else {
                return !stack.isEmpty() && this.predicates.get(0).matches(stack);
            }
        }
    }
}

