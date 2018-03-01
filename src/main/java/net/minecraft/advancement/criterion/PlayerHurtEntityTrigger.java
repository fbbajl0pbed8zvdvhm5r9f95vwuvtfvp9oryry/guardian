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
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

public class PlayerHurtEntityTrigger implements CriterionTrigger<PlayerHurtEntityTrigger.Instance> {
    private static final Identifier ID = new Identifier("player_hurt_entity");
    private final Map<PlayerAdvancements, PlayerHurtEntityTrigger.PlayerListeners> players = Maps.newHashMap();

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<PlayerHurtEntityTrigger.Instance> listener) {
        PlayerHurtEntityTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
        if (playerListeners == null) {
            playerListeners = new PlayerHurtEntityTrigger.PlayerListeners(playerAdvancements);
            this.players.put(playerAdvancements, playerListeners);
        }

        playerListeners.add(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<PlayerHurtEntityTrigger.Instance> listener) {
        PlayerHurtEntityTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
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

    public PlayerHurtEntityTrigger.Instance deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        DamagePredicate damagePredicate = DamagePredicate.fromJson(jsonObject.get("damage"));
        EntityPredicate entityPredicate = EntityPredicate.fromJson(jsonObject.get("entity"));
        return new PlayerHurtEntityTrigger.Instance(damagePredicate, entityPredicate);
    }

    public void run(ServerPlayerEntity serverPlayerEntity, Entity entity, DamageSource damageSource, float f, float g, boolean bl) {
        PlayerHurtEntityTrigger.PlayerListeners playerListeners = this.players.get(serverPlayerEntity.getAdvancements());
        if (playerListeners != null) {
            playerListeners.run(serverPlayerEntity, entity, damageSource, f, g, bl);
        }
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        private final DamagePredicate damage;
        private final EntityPredicate entity;

        public Instance(DamagePredicate damagePredicate, EntityPredicate entityPredicate) {
            super(PlayerHurtEntityTrigger.ID);
            this.damage = damagePredicate;
            this.entity = entityPredicate;
        }

        public static PlayerHurtEntityTrigger.Instance playerHurtEntity(DamagePredicate.Instance instance) {
            return new PlayerHurtEntityTrigger.Instance(instance.build(), EntityPredicate.ANY);
        }

        public boolean run(ServerPlayerEntity serverPlayerEntity, Entity entity, DamageSource damageSource, float f, float g, boolean bl) {
            return !this.damage.matches(serverPlayerEntity, damageSource, f, g, bl) ? false : this.entity.matches(serverPlayerEntity, entity);
        }

        @Override
        public JsonElement toJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("damage", this.damage.toJson());
            jsonObject.add("entity", this.entity.toJson());
            return jsonObject;
        }
    }

    static class PlayerListeners {
        private final PlayerAdvancements player;
        private final Set<CriterionTrigger.Listener<PlayerHurtEntityTrigger.Instance>> listeners = Sets.newHashSet();

        public PlayerListeners(PlayerAdvancements playerAdvancements) {
            this.player = playerAdvancements;
        }

        public boolean isEmpty() {
            return this.listeners.isEmpty();
        }

        public void add(CriterionTrigger.Listener<PlayerHurtEntityTrigger.Instance> listener) {
            this.listeners.add(listener);
        }

        public void remove(CriterionTrigger.Listener<PlayerHurtEntityTrigger.Instance> listener) {
            this.listeners.remove(listener);
        }

        public void run(ServerPlayerEntity serverPlayerEntity, Entity entity, DamageSource damageSource, float f, float g, boolean bl) {
            List<CriterionTrigger.Listener<PlayerHurtEntityTrigger.Instance>> list = null;

            for (CriterionTrigger.Listener<PlayerHurtEntityTrigger.Instance> listener : this.listeners) {
                if (listener.getTrigger().run(serverPlayerEntity, entity, damageSource, f, g, bl)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener);
                }
            }

            if (list != null) {
                for (CriterionTrigger.Listener<PlayerHurtEntityTrigger.Instance> listener2 : list) {
                    listener2.run(this.player);
                }
            }
        }
    }
}

