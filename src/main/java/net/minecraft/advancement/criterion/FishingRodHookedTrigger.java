package net.minecraft.advancement.criterion;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.advancement.PlayerAdvancements;
import net.minecraft.entity.FishingBobberEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

public class FishingRodHookedTrigger implements CriterionTrigger<FishingRodHookedTrigger.Instance> {
    private static final Identifier ID = new Identifier("fishing_rod_hooked");
    private final Map<PlayerAdvancements, FishingRodHookedTrigger.PlayerListener> players = Maps.newHashMap();

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<FishingRodHookedTrigger.Instance> listener) {
        FishingRodHookedTrigger.PlayerListener playerListener = this.players.get(playerAdvancements);
        if (playerListener == null) {
            playerListener = new FishingRodHookedTrigger.PlayerListener(playerAdvancements);
            this.players.put(playerAdvancements, playerListener);
        }

        playerListener.add(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<FishingRodHookedTrigger.Instance> listener) {
        FishingRodHookedTrigger.PlayerListener playerListener = this.players.get(playerAdvancements);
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

    public FishingRodHookedTrigger.Instance deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        ItemPredicate itemPredicate = ItemPredicate.fromJson(jsonObject.get("rod"));
        EntityPredicate entityPredicate = EntityPredicate.fromJson(jsonObject.get("entity"));
        ItemPredicate itemPredicate2 = ItemPredicate.fromJson(jsonObject.get("item"));
        return new FishingRodHookedTrigger.Instance(itemPredicate, entityPredicate, itemPredicate2);
    }

    public void run(ServerPlayerEntity serverPlayerEntity, ItemStack itemStack, FishingBobberEntity fishingBobberEntity, Collection<ItemStack> collection) {
        FishingRodHookedTrigger.PlayerListener playerListener = this.players.get(serverPlayerEntity.getAdvancements());
        if (playerListener != null) {
            playerListener.run(serverPlayerEntity, itemStack, fishingBobberEntity, collection);
        }
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        private final ItemPredicate rod;
        private final EntityPredicate entity;
        private final ItemPredicate item;

        public Instance(ItemPredicate itemPredicate, EntityPredicate entityPredicate, ItemPredicate itemPredicate2) {
            super(FishingRodHookedTrigger.ID);
            this.rod = itemPredicate;
            this.entity = entityPredicate;
            this.item = itemPredicate2;
        }

        public static FishingRodHookedTrigger.Instance fishedItem(ItemPredicate itemPredicate, EntityPredicate entityPredicate, ItemPredicate itemPredicate2) {
            return new FishingRodHookedTrigger.Instance(itemPredicate, entityPredicate, itemPredicate2);
        }

        public boolean matches(
            ServerPlayerEntity serverPlayerEntity, ItemStack itemStack, FishingBobberEntity fishingBobberEntity, Collection<ItemStack> collection
        ) {
            if (!this.rod.matches(itemStack)) {
                return false;
            }

            if (!this.entity.matches(serverPlayerEntity, fishingBobberEntity.hookedEntity)) {
                return false;
            }

            if (this.item != ItemPredicate.ANY) {
                boolean bl = false;
                if (fishingBobberEntity.hookedEntity instanceof ItemEntity) {
                    ItemEntity itemEntity = (ItemEntity)fishingBobberEntity.hookedEntity;
                    if (this.item.matches(itemEntity.getItem())) {
                        bl = true;
                    }
                }

                for (ItemStack itemStack2 : collection) {
                    if (this.item.matches(itemStack2)) {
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
        public JsonElement toJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("rod", this.rod.toJson());
            jsonObject.add("entity", this.entity.toJson());
            jsonObject.add("item", this.item.toJson());
            return jsonObject;
        }
    }

    static class PlayerListener {
        private final PlayerAdvancements player;
        private final Set<CriterionTrigger.Listener<FishingRodHookedTrigger.Instance>> listeners = Sets.newHashSet();

        public PlayerListener(PlayerAdvancements playerAdvancements) {
            this.player = playerAdvancements;
        }

        public boolean isEmpty() {
            return this.listeners.isEmpty();
        }

        public void add(CriterionTrigger.Listener<FishingRodHookedTrigger.Instance> listener) {
            this.listeners.add(listener);
        }

        public void remove(CriterionTrigger.Listener<FishingRodHookedTrigger.Instance> listener) {
            this.listeners.remove(listener);
        }

        public void run(ServerPlayerEntity serverPlayerEntity, ItemStack itemStack, FishingBobberEntity fishingBobberEntity, Collection<ItemStack> collection) {
            List<CriterionTrigger.Listener<FishingRodHookedTrigger.Instance>> list = null;

            for (CriterionTrigger.Listener<FishingRodHookedTrigger.Instance> listener : this.listeners) {
                if (listener.getTrigger().matches(serverPlayerEntity, itemStack, fishingBobberEntity, collection)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener);
                }
            }

            if (list != null) {
                for (CriterionTrigger.Listener<FishingRodHookedTrigger.Instance> listener2 : list) {
                    listener2.run(this.player);
                }
            }
        }
    }
}

