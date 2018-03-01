package net.minecraft.advancement.criterion;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.advancement.PlayerAdvancements;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

public class ItemDurabilityChangedTrigger implements CriterionTrigger<ItemDurabilityChangedTrigger.Instance> {
    private static final Identifier ID = new Identifier("item_durability_changed");
    private final Map<PlayerAdvancements, ItemDurabilityChangedTrigger.PlayerListeners> players = Maps.newHashMap();

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<ItemDurabilityChangedTrigger.Instance> listener) {
        ItemDurabilityChangedTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
        if (playerListeners == null) {
            playerListeners = new ItemDurabilityChangedTrigger.PlayerListeners(playerAdvancements);
            this.players.put(playerAdvancements, playerListeners);
        }

        playerListeners.add(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<ItemDurabilityChangedTrigger.Instance> listener) {
        ItemDurabilityChangedTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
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

    public ItemDurabilityChangedTrigger.Instance deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        ItemPredicate itemPredicate = ItemPredicate.fromJson(jsonObject.get("item"));
        NumberPredicate numberPredicate = NumberPredicate.fromJson(jsonObject.get("durability"));
        NumberPredicate numberPredicate2 = NumberPredicate.fromJson(jsonObject.get("delta"));
        return new ItemDurabilityChangedTrigger.Instance(itemPredicate, numberPredicate, numberPredicate2);
    }

    public void run(ServerPlayerEntity serverPlayerEntity, ItemStack itemStack, int i) {
        ItemDurabilityChangedTrigger.PlayerListeners playerListeners = this.players.get(serverPlayerEntity.getAdvancements());
        if (playerListeners != null) {
            playerListeners.run(itemStack, i);
        }
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        private final ItemPredicate item;
        private final NumberPredicate durability;
        private final NumberPredicate delta;

        public Instance(ItemPredicate itemPredicate, NumberPredicate numberPredicate, NumberPredicate numberPredicate2) {
            super(ItemDurabilityChangedTrigger.ID);
            this.item = itemPredicate;
            this.durability = numberPredicate;
            this.delta = numberPredicate2;
        }

        public static ItemDurabilityChangedTrigger.Instance changedDurability(ItemPredicate itemPredicate, NumberPredicate numberPredicate) {
            return new ItemDurabilityChangedTrigger.Instance(itemPredicate, numberPredicate, NumberPredicate.ANY);
        }

        public boolean run(ItemStack itemStack, int i) {
            if (!this.item.matches(itemStack)) {
                return false;
            } else {
                return !this.durability.matches(itemStack.getMaxDamage() - i) ? false : this.delta.matches(itemStack.getDamage() - i);
            }
        }

        @Override
        public JsonElement toJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("item", this.item.toJson());
            jsonObject.add("durability", this.durability.toJson());
            jsonObject.add("delta", this.delta.toJson());
            return jsonObject;
        }
    }

    static class PlayerListeners {
        private final PlayerAdvancements player;
        private final Set<CriterionTrigger.Listener<ItemDurabilityChangedTrigger.Instance>> listeners = Sets.newHashSet();

        public PlayerListeners(PlayerAdvancements playerAdvancements) {
            this.player = playerAdvancements;
        }

        public boolean isEmpty() {
            return this.listeners.isEmpty();
        }

        public void add(CriterionTrigger.Listener<ItemDurabilityChangedTrigger.Instance> listener) {
            this.listeners.add(listener);
        }

        public void remove(CriterionTrigger.Listener<ItemDurabilityChangedTrigger.Instance> listener) {
            this.listeners.remove(listener);
        }

        public void run(ItemStack itemStack, int i) {
            List<CriterionTrigger.Listener<ItemDurabilityChangedTrigger.Instance>> list = null;

            for (CriterionTrigger.Listener<ItemDurabilityChangedTrigger.Instance> listener : this.listeners) {
                if (listener.getTrigger().run(itemStack, i)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener);
                }
            }

            if (list != null) {
                for (CriterionTrigger.Listener<ItemDurabilityChangedTrigger.Instance> listener2 : list) {
                    listener2.run(this.player);
                }
            }
        }
    }
}

