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

public class FilledBucketTrigger implements CriterionTrigger<FilledBucketTrigger.Instance> {
    private static final Identifier ID = new Identifier("filled_bucket");
    private final Map<PlayerAdvancements, FilledBucketTrigger.PlayerListener> players = Maps.newHashMap();

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<FilledBucketTrigger.Instance> listener) {
        FilledBucketTrigger.PlayerListener playerListener = this.players.get(playerAdvancements);
        if (playerListener == null) {
            playerListener = new FilledBucketTrigger.PlayerListener(playerAdvancements);
            this.players.put(playerAdvancements, playerListener);
        }

        playerListener.add(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<FilledBucketTrigger.Instance> listener) {
        FilledBucketTrigger.PlayerListener playerListener = this.players.get(playerAdvancements);
        if (playerListener != null) {
            playerListener.remove(listener);
            if (playerListener.isEmpty()) {
                this.players.remove(playerAdvancements);
            }
        }
    }

    @Override
    public void clearListeners(PlayerAdvancements playerAdvancements) {
        this.players.remove(playerAdvancements);
    }

    public FilledBucketTrigger.Instance deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        ItemPredicate itemPredicate = ItemPredicate.fromJson(jsonObject.get("item"));
        return new FilledBucketTrigger.Instance(itemPredicate);
    }

    public void run(ServerPlayerEntity serverPlayerEntity, ItemStack itemStack) {
        FilledBucketTrigger.PlayerListener playerListener = this.players.get(serverPlayerEntity.getAdvancements());
        if (playerListener != null) {
            playerListener.run(itemStack);
        }
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        private final ItemPredicate item;

        public Instance(ItemPredicate itemPredicate) {
            super(FilledBucketTrigger.ID);
            this.item = itemPredicate;
        }

        public static FilledBucketTrigger.Instance filledBucket(ItemPredicate itemPredicate) {
            return new FilledBucketTrigger.Instance(itemPredicate);
        }

        public boolean matches(ItemStack itemStack) {
            return this.item.matches(itemStack);
        }

        @Override
        public JsonElement toJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("item", this.item.toJson());
            return jsonObject;
        }
    }

    static class PlayerListener {
        private final PlayerAdvancements player;
        private final Set<CriterionTrigger.Listener<FilledBucketTrigger.Instance>> listeners = Sets.newHashSet();

        public PlayerListener(PlayerAdvancements playerAdvancements) {
            this.player = playerAdvancements;
        }

        public boolean isEmpty() {
            return this.listeners.isEmpty();
        }

        public void add(CriterionTrigger.Listener<FilledBucketTrigger.Instance> listener) {
            this.listeners.add(listener);
        }

        public void remove(CriterionTrigger.Listener<FilledBucketTrigger.Instance> listener) {
            this.listeners.remove(listener);
        }

        public void run(ItemStack itemStack) {
            List<CriterionTrigger.Listener<FilledBucketTrigger.Instance>> list = null;

            for (CriterionTrigger.Listener<FilledBucketTrigger.Instance> listener : this.listeners) {
                if (listener.getTrigger().matches(itemStack)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener);
                }
            }

            if (list != null) {
                for (CriterionTrigger.Listener<FilledBucketTrigger.Instance> listener2 : list) {
                    listener2.run(this.player);
                }
            }
        }
    }
}

