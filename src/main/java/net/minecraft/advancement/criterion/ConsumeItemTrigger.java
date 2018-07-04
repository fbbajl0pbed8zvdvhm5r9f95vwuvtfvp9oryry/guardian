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
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

public class ConsumeItemTrigger implements CriterionTrigger<ConsumeItemTrigger.Instance> {
    private static final Identifier ID = new Identifier("consume_item");
    private final Map<PlayerAdvancements, ConsumeItemTrigger.PlayerListeners> players = Maps.newHashMap();

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<ConsumeItemTrigger.Instance> listener) {
        ConsumeItemTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
        if (playerListeners == null) {
            playerListeners = new ConsumeItemTrigger.PlayerListeners(playerAdvancements);
            this.players.put(playerAdvancements, playerListeners);
        }

        playerListeners.add(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<ConsumeItemTrigger.Instance> listener) {
        ConsumeItemTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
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

    public ConsumeItemTrigger.Instance deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        return new ConsumeItemTrigger.Instance(ItemPredicate.fromJson(jsonObject.get("item")));
    }

    public void run(ServerPlayerEntity serverPlayerEntity, ItemStack itemStack) {
        ConsumeItemTrigger.PlayerListeners playerListeners = this.players.get(serverPlayerEntity.getAdvancements());
        if (playerListeners != null) {
            playerListeners.run(itemStack);
        }
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        private final ItemPredicate item;

        public Instance(ItemPredicate itemPredicate) {
            super(ConsumeItemTrigger.ID);
            this.item = itemPredicate;
        }

        public static ConsumeItemTrigger.Instance usedItem() {
            return new ConsumeItemTrigger.Instance(ItemPredicate.ANY);
        }

        public static ConsumeItemTrigger.Instance usedItem(ItemLike itemLike) {
            return new ConsumeItemTrigger.Instance(
                new ItemPredicate(
                    null, itemLike.asItem(), NumberPredicate.Ints.ANY, NumberPredicate.Ints.ANY, new EnchantmentPredicate[0], null, NbtPredicate.ANY
                )
            );
        }

        public boolean run(ItemStack itemStack) {
            return this.item.matches(itemStack);
        }

        @Override
        public JsonElement toJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("item", this.item.toJson());
            return jsonObject;
        }
    }

    static class PlayerListeners {
        private final PlayerAdvancements player;
        private final Set<CriterionTrigger.Listener<ConsumeItemTrigger.Instance>> listeners = Sets.newHashSet();

        public PlayerListeners(PlayerAdvancements playerAdvancements) {
            this.player = playerAdvancements;
        }

        public boolean isEmpty() {
            return this.listeners.isEmpty();
        }

        public void add(CriterionTrigger.Listener<ConsumeItemTrigger.Instance> listener) {
            this.listeners.add(listener);
        }

        public void remove(CriterionTrigger.Listener<ConsumeItemTrigger.Instance> listener) {
            this.listeners.remove(listener);
        }

        public void run(ItemStack itemStack) {
            List<CriterionTrigger.Listener<ConsumeItemTrigger.Instance>> list = null;

            for (CriterionTrigger.Listener<ConsumeItemTrigger.Instance> listener : this.listeners) {
                if (listener.getTrigger().run(itemStack)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener);
                }
            }

            if (list != null) {
                for (CriterionTrigger.Listener<ConsumeItemTrigger.Instance> listener2 : list) {
                    listener2.run(this.player);
                }
            }
        }
    }
}

