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
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

public class CuredZombieVillagerTrigger implements CriterionTrigger<CuredZombieVillagerTrigger.Instance> {
    private static final Identifier ID = new Identifier("cured_zombie_villager");
    private final Map<PlayerAdvancements, CuredZombieVillagerTrigger.PlayerListeners> players = Maps.newHashMap();

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<CuredZombieVillagerTrigger.Instance> listener) {
        CuredZombieVillagerTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
        if (playerListeners == null) {
            playerListeners = new CuredZombieVillagerTrigger.PlayerListeners(playerAdvancements);
            this.players.put(playerAdvancements, playerListeners);
        }

        playerListeners.add(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<CuredZombieVillagerTrigger.Instance> listener) {
        CuredZombieVillagerTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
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

    public CuredZombieVillagerTrigger.Instance deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        EntityPredicate entityPredicate = EntityPredicate.fromJson(jsonObject.get("zombie"));
        EntityPredicate entityPredicate2 = EntityPredicate.fromJson(jsonObject.get("villager"));
        return new CuredZombieVillagerTrigger.Instance(entityPredicate, entityPredicate2);
    }

    public void run(ServerPlayerEntity serverPlayerEntity, ZombieEntity zombieEntity, VillagerEntity villagerEntity) {
        CuredZombieVillagerTrigger.PlayerListeners playerListeners = this.players.get(serverPlayerEntity.getAdvancements());
        if (playerListeners != null) {
            playerListeners.run(serverPlayerEntity, zombieEntity, villagerEntity);
        }
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        private final EntityPredicate zombie;
        private final EntityPredicate villager;

        public Instance(EntityPredicate entityPredicate, EntityPredicate entityPredicate2) {
            super(CuredZombieVillagerTrigger.ID);
            this.zombie = entityPredicate;
            this.villager = entityPredicate2;
        }

        public static CuredZombieVillagerTrigger.Instance curedZombieVillager() {
            return new CuredZombieVillagerTrigger.Instance(EntityPredicate.ANY, EntityPredicate.ANY);
        }

        public boolean run(ServerPlayerEntity serverPlayerEntity, ZombieEntity zombieEntity, VillagerEntity villagerEntity) {
            return !this.zombie.matches(serverPlayerEntity, zombieEntity) ? false : this.villager.matches(serverPlayerEntity, villagerEntity);
        }

        @Override
        public JsonElement toJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("zombie", this.zombie.toJson());
            jsonObject.add("villager", this.villager.toJson());
            return jsonObject;
        }
    }

    static class PlayerListeners {
        private final PlayerAdvancements player;
        private final Set<CriterionTrigger.Listener<CuredZombieVillagerTrigger.Instance>> listeners = Sets.newHashSet();

        public PlayerListeners(PlayerAdvancements playerAdvancements) {
            this.player = playerAdvancements;
        }

        public boolean isEmpty() {
            return this.listeners.isEmpty();
        }

        public void add(CriterionTrigger.Listener<CuredZombieVillagerTrigger.Instance> listener) {
            this.listeners.add(listener);
        }

        public void remove(CriterionTrigger.Listener<CuredZombieVillagerTrigger.Instance> listener) {
            this.listeners.remove(listener);
        }

        public void run(ServerPlayerEntity serverPlayerEntity, ZombieEntity zombieEntity, VillagerEntity villagerEntity) {
            List<CriterionTrigger.Listener<CuredZombieVillagerTrigger.Instance>> list = null;

            for (CriterionTrigger.Listener<CuredZombieVillagerTrigger.Instance> listener : this.listeners) {
                if (listener.getTrigger().run(serverPlayerEntity, zombieEntity, villagerEntity)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener);
                }
            }

            if (list != null) {
                for (CriterionTrigger.Listener<CuredZombieVillagerTrigger.Instance> listener2 : list) {
                    listener2.run(this.player);
                }
            }
        }
    }
}

