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
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

public class SummonedEntityTrigger implements CriterionTrigger<SummonedEntityTrigger.Instance> {
    private static final Identifier ID = new Identifier("summoned_entity");
    private final Map<PlayerAdvancements, SummonedEntityTrigger.PlayerListeners> players = Maps.newHashMap();

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<SummonedEntityTrigger.Instance> listener) {
        SummonedEntityTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
        if (playerListeners == null) {
            playerListeners = new SummonedEntityTrigger.PlayerListeners(playerAdvancements);
            this.players.put(playerAdvancements, playerListeners);
        }

        playerListeners.add(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<SummonedEntityTrigger.Instance> listener) {
        SummonedEntityTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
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

    public SummonedEntityTrigger.Instance deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        EntityPredicate entityPredicate = EntityPredicate.fromJson(jsonObject.get("entity"));
        return new SummonedEntityTrigger.Instance(entityPredicate);
    }

    public void run(ServerPlayerEntity serverPlayerEntity, Entity entity) {
        SummonedEntityTrigger.PlayerListeners playerListeners = this.players.get(serverPlayerEntity.getAdvancements());
        if (playerListeners != null) {
            playerListeners.run(serverPlayerEntity, entity);
        }
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        private final EntityPredicate entity;

        public Instance(EntityPredicate entityPredicate) {
            super(SummonedEntityTrigger.ID);
            this.entity = entityPredicate;
        }

        public static SummonedEntityTrigger.Instance summonedEntity(EntityPredicate.Builder builder) {
            return new SummonedEntityTrigger.Instance(builder.build());
        }

        public boolean run(ServerPlayerEntity serverPlayerEntity, Entity entity) {
            return this.entity.matches(serverPlayerEntity, entity);
        }

        @Override
        public JsonElement toJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("entity", this.entity.toJson());
            return jsonObject;
        }
    }

    static class PlayerListeners {
        private final PlayerAdvancements player;
        private final Set<CriterionTrigger.Listener<SummonedEntityTrigger.Instance>> listeners = Sets.newHashSet();

        public PlayerListeners(PlayerAdvancements playerAdvancements) {
            this.player = playerAdvancements;
        }

        public boolean isEmpty() {
            return this.listeners.isEmpty();
        }

        public void add(CriterionTrigger.Listener<SummonedEntityTrigger.Instance> listener) {
            this.listeners.add(listener);
        }

        public void remove(CriterionTrigger.Listener<SummonedEntityTrigger.Instance> listener) {
            this.listeners.remove(listener);
        }

        public void run(ServerPlayerEntity serverPlayerEntity, Entity entity) {
            List<CriterionTrigger.Listener<SummonedEntityTrigger.Instance>> list = null;

            for (CriterionTrigger.Listener<SummonedEntityTrigger.Instance> listener : this.listeners) {
                if (listener.getTrigger().run(serverPlayerEntity, entity)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener);
                }
            }

            if (list != null) {
                for (CriterionTrigger.Listener<SummonedEntityTrigger.Instance> listener2 : list) {
                    listener2.run(this.player);
                }
            }
        }
    }
}

