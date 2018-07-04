package net.minecraft.advancement.criterion;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.advancement.PlayerAdvancements;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.JsonUtils;

public class InventoryChangedTrigger implements CriterionTrigger<InventoryChangedTrigger.Instance> {
    private static final Identifier ID = new Identifier("inventory_changed");
    private final Map<PlayerAdvancements, InventoryChangedTrigger.PlayerListeners> players = Maps.newHashMap();

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<InventoryChangedTrigger.Instance> listener) {
        InventoryChangedTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
        if (playerListeners == null) {
            playerListeners = new InventoryChangedTrigger.PlayerListeners(playerAdvancements);
            this.players.put(playerAdvancements, playerListeners);
        }

        playerListeners.add(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<InventoryChangedTrigger.Instance> listener) {
        InventoryChangedTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
        if (playerListeners != null) {
            playerListeners.remove(listener);
            if (playerListeners.isEmpty()) {
                this.players.remove(playerAdvancements);
            }
        }
    }

    @Override
    public void clearListeners(PlayerAdvancements playerAdvancements) {
        this.players.remove(playerAdvancements);
    }

    public InventoryChangedTrigger.Instance deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        JsonObject jsonObject2 = JsonUtils.getJsonObjectOrDefault(jsonObject, "slots", new JsonObject());
        NumberPredicate.Ints ints = NumberPredicate.Ints.fromJson(jsonObject2.get("occupied"));
        NumberPredicate.Ints ints2 = NumberPredicate.Ints.fromJson(jsonObject2.get("full"));
        NumberPredicate.Ints ints3 = NumberPredicate.Ints.fromJson(jsonObject2.get("empty"));
        ItemPredicate[] itemPredicates = ItemPredicate.fromJsonArray(jsonObject.get("items"));
        return new InventoryChangedTrigger.Instance(ints, ints2, ints3, itemPredicates);
    }

    public void run(ServerPlayerEntity serverPlayerEntity, PlayerInventory playerInventory) {
        InventoryChangedTrigger.PlayerListeners playerListeners = this.players.get(serverPlayerEntity.getAdvancements());
        if (playerListeners != null) {
            playerListeners.run(playerInventory);
        }
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        private final NumberPredicate.Ints occupied;
        private final NumberPredicate.Ints full;
        private final NumberPredicate.Ints empty;
        private final ItemPredicate[] items;

        public Instance(NumberPredicate.Ints ints, NumberPredicate.Ints ints2, NumberPredicate.Ints ints3, ItemPredicate[] itemPredicates) {
            super(InventoryChangedTrigger.ID);
            this.occupied = ints;
            this.full = ints2;
            this.empty = ints3;
            this.items = itemPredicates;
        }

        public static InventoryChangedTrigger.Instance hasItem(ItemPredicate... itemPredicates) {
            return new InventoryChangedTrigger.Instance(NumberPredicate.Ints.ANY, NumberPredicate.Ints.ANY, NumberPredicate.Ints.ANY, itemPredicates);
        }

        public static InventoryChangedTrigger.Instance hasItem(ItemLike... itemLikes) {
            ItemPredicate[] itemPredicates = new ItemPredicate[itemLikes.length];

            for (int i = 0; i < itemLikes.length; i++) {
                itemPredicates[i] = new ItemPredicate(
                    null, itemLikes[i].asItem(), NumberPredicate.Ints.ANY, NumberPredicate.Ints.ANY, new EnchantmentPredicate[0], null, NbtPredicate.ANY
                );
            }

            return hasItem(itemPredicates);
        }

        @Override
        public JsonElement toJson() {
            JsonObject jsonObject = new JsonObject();
            if (!this.occupied.isAny() || !this.full.isAny() || !this.empty.isAny()) {
                JsonObject jsonObject2 = new JsonObject();
                jsonObject2.add("occupied", this.occupied.toJson());
                jsonObject2.add("full", this.full.toJson());
                jsonObject2.add("empty", this.empty.toJson());
                jsonObject.add("slots", jsonObject2);
            }

            if (this.items.length > 0) {
                JsonArray jsonArray = new JsonArray();

                for (ItemPredicate itemPredicate : this.items) {
                    jsonArray.add(itemPredicate.toJson());
                }

                jsonObject.add("items", jsonArray);
            }

            return jsonObject;
        }

        public boolean run(PlayerInventory playerInventory) {
            int i = 0;
            int j = 0;
            int k = 0;
            List<ItemPredicate> list = Lists.newArrayList(this.items);

            for (int l = 0; l < playerInventory.getSize(); l++) {
                ItemStack itemStack = playerInventory.getItem(l);
                if (itemStack.isEmpty()) {
                    j++;
                } else {
                    k++;
                    if (itemStack.getSize() >= itemStack.getMaxSize()) {
                        i++;
                    }

                    Iterator<ItemPredicate> iterator = list.iterator();

                    while (iterator.hasNext()) {
                        ItemPredicate itemPredicate = iterator.next();
                        if (itemPredicate.matches(itemStack)) {
                            iterator.remove();
                        }
                    }
                }
            }

            if (!this.full.test(i)) {
                return false;
            } else if (!this.empty.test(j)) {
                return false;
            } else {
                return !this.occupied.test(k) ? false : list.isEmpty();
            }
        }
    }

    static class PlayerListeners {
        private final PlayerAdvancements player;
        private final Set<CriterionTrigger.Listener<InventoryChangedTrigger.Instance>> listeners = Sets.newHashSet();

        public PlayerListeners(PlayerAdvancements playerAdvancements) {
            this.player = playerAdvancements;
        }

        public boolean isEmpty() {
            return this.listeners.isEmpty();
        }

        public void add(CriterionTrigger.Listener<InventoryChangedTrigger.Instance> listener) {
            this.listeners.add(listener);
        }

        public void remove(CriterionTrigger.Listener<InventoryChangedTrigger.Instance> listener) {
            this.listeners.remove(listener);
        }

        public void run(PlayerInventory playerInventory) {
            List<CriterionTrigger.Listener<InventoryChangedTrigger.Instance>> list = null;

            for (CriterionTrigger.Listener<InventoryChangedTrigger.Instance> listener : this.listeners) {
                if (listener.getTrigger().run(playerInventory)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener);
                }
            }

            if (list != null) {
                for (CriterionTrigger.Listener<InventoryChangedTrigger.Instance> listener2 : list) {
                    listener2.run(this.player);
                }
            }
        }
    }
}

