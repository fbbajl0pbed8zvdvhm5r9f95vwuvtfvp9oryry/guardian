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

public class EnchantedItemTrigger implements CriterionTrigger<EnchantedItemTrigger.Instance> {
    private static final Identifier ID = new Identifier("enchanted_item");
    private final Map<PlayerAdvancements, EnchantedItemTrigger.PlayerListeners> players = Maps.newHashMap();

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<EnchantedItemTrigger.Instance> listener) {
        EnchantedItemTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
        if (playerListeners == null) {
            playerListeners = new EnchantedItemTrigger.PlayerListeners(playerAdvancements);
            this.players.put(playerAdvancements, playerListeners);
        }

        playerListeners.add(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<EnchantedItemTrigger.Instance> listener) {
        EnchantedItemTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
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

    public EnchantedItemTrigger.Instance deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        ItemPredicate itemPredicate = ItemPredicate.fromJson(jsonObject.get("item"));
        NumberPredicate numberPredicate = NumberPredicate.fromJson(jsonObject.get("levels"));
        return new EnchantedItemTrigger.Instance(itemPredicate, numberPredicate);
    }

    public void run(ServerPlayerEntity serverPlayerEntity, ItemStack itemStack, int i) {
        EnchantedItemTrigger.PlayerListeners playerListeners = this.players.get(serverPlayerEntity.getAdvancements());
        if (playerListeners != null) {
            playerListeners.run(itemStack, i);
        }
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        private final ItemPredicate item;
        private final NumberPredicate levels;

        public Instance(ItemPredicate itemPredicate, NumberPredicate numberPredicate) {
            super(EnchantedItemTrigger.ID);
            this.item = itemPredicate;
            this.levels = numberPredicate;
        }

        public static EnchantedItemTrigger.Instance enchantedItem() {
            return new EnchantedItemTrigger.Instance(ItemPredicate.ANY, NumberPredicate.ANY);
        }

        public boolean run(ItemStack itemStack, int i) {
            return !this.item.matches(itemStack) ? false : this.levels.matches(i);
        }

        @Override
        public JsonElement toJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("item", this.item.toJson());
            jsonObject.add("levels", this.levels.toJson());
            return jsonObject;
        }
    }

    static class PlayerListeners {
        private final PlayerAdvancements player;
        private final Set<CriterionTrigger.Listener<EnchantedItemTrigger.Instance>> listeners = Sets.newHashSet();

        public PlayerListeners(PlayerAdvancements playerAdvancements) {
            this.player = playerAdvancements;
        }

        public boolean isEmpty() {
            return this.listeners.isEmpty();
        }

        public void add(CriterionTrigger.Listener<EnchantedItemTrigger.Instance> listener) {
            this.listeners.add(listener);
        }

        public void remove(CriterionTrigger.Listener<EnchantedItemTrigger.Instance> listener) {
            this.listeners.remove(listener);
        }

        public void run(ItemStack itemStack, int i) {
            List<CriterionTrigger.Listener<EnchantedItemTrigger.Instance>> list = null;

            for (CriterionTrigger.Listener<EnchantedItemTrigger.Instance> listener : this.listeners) {
                if (listener.getTrigger().run(itemStack, i)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener);
                }
            }

            if (list != null) {
                for (CriterionTrigger.Listener<EnchantedItemTrigger.Instance> listener2 : list) {
                    listener2.run(this.player);
                }
            }
        }
    }
}

