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
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

public class VillagerTradeTrigger implements CriterionTrigger<VillagerTradeTrigger.Instance> {
    private static final Identifier ID = new Identifier("villager_trade");
    private final Map<PlayerAdvancements, VillagerTradeTrigger.PlayerListeners> players = Maps.newHashMap();

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<VillagerTradeTrigger.Instance> listener) {
        VillagerTradeTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
        if (playerListeners == null) {
            playerListeners = new VillagerTradeTrigger.PlayerListeners(playerAdvancements);
            this.players.put(playerAdvancements, playerListeners);
        }

        playerListeners.add(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<VillagerTradeTrigger.Instance> listener) {
        VillagerTradeTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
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

    public VillagerTradeTrigger.Instance deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        EntityPredicate entityPredicate = EntityPredicate.fromJson(jsonObject.get("villager"));
        ItemPredicate itemPredicate = ItemPredicate.fromJson(jsonObject.get("item"));
        return new VillagerTradeTrigger.Instance(entityPredicate, itemPredicate);
    }

    public void run(ServerPlayerEntity serverPlayerEntity, VillagerEntity villagerEntity, ItemStack itemStack) {
        VillagerTradeTrigger.PlayerListeners playerListeners = this.players.get(serverPlayerEntity.getAdvancements());
        if (playerListeners != null) {
            playerListeners.run(serverPlayerEntity, villagerEntity, itemStack);
        }
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        private final EntityPredicate villager;
        private final ItemPredicate result;

        public Instance(EntityPredicate entityPredicate, ItemPredicate itemPredicate) {
            super(VillagerTradeTrigger.ID);
            this.villager = entityPredicate;
            this.result = itemPredicate;
        }

        public static VillagerTradeTrigger.Instance tradedWithVillager() {
            return new VillagerTradeTrigger.Instance(EntityPredicate.ANY, ItemPredicate.ANY);
        }

        public boolean run(ServerPlayerEntity serverPlayerEntity, VillagerEntity villagerEntity, ItemStack itemStack) {
            return !this.villager.matches(serverPlayerEntity, villagerEntity) ? false : this.result.matches(itemStack);
        }

        @Override
        public JsonElement toJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("item", this.result.toJson());
            jsonObject.add("villager", this.villager.toJson());
            return jsonObject;
        }
    }

    static class PlayerListeners {
        private final PlayerAdvancements player;
        private final Set<CriterionTrigger.Listener<VillagerTradeTrigger.Instance>> listeners = Sets.newHashSet();

        public PlayerListeners(PlayerAdvancements playerAdvancements) {
            this.player = playerAdvancements;
        }

        public boolean isEmpty() {
            return this.listeners.isEmpty();
        }

        public void add(CriterionTrigger.Listener<VillagerTradeTrigger.Instance> listener) {
            this.listeners.add(listener);
        }

        public void remove(CriterionTrigger.Listener<VillagerTradeTrigger.Instance> listener) {
            this.listeners.remove(listener);
        }

        public void run(ServerPlayerEntity serverPlayerEntity, VillagerEntity villagerEntity, ItemStack itemStack) {
            List<CriterionTrigger.Listener<VillagerTradeTrigger.Instance>> list = null;

            for (CriterionTrigger.Listener<VillagerTradeTrigger.Instance> listener : this.listeners) {
                if (listener.getTrigger().run(serverPlayerEntity, villagerEntity, itemStack)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener);
                }
            }

            if (list != null) {
                for (CriterionTrigger.Listener<VillagerTradeTrigger.Instance> listener2 : list) {
                    listener2.run(this.player);
                }
            }
        }
    }
}

