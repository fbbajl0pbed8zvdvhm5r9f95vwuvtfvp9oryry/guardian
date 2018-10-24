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

public class KilledTrigger implements CriterionTrigger<KilledTrigger.Instance> {
    private final Map<PlayerAdvancements, KilledTrigger.PlayerListener> players = Maps.newHashMap();
    private final Identifier id;

    public KilledTrigger(Identifier identifier) {
        this.id = identifier;
    }

    @Override
    public Identifier getId() {
        return this.id;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<KilledTrigger.Instance> listener) {
        KilledTrigger.PlayerListener playerListener = this.players.get(playerAdvancements);
        if (playerListener == null) {
            playerListener = new KilledTrigger.PlayerListener(playerAdvancements);
            this.players.put(playerAdvancements, playerListener);
        }

        playerListener.add(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<KilledTrigger.Instance> listener) {
        KilledTrigger.PlayerListener playerListener = this.players.get(playerAdvancements);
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

    public KilledTrigger.Instance deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        return new KilledTrigger.Instance(
            this.id, EntityPredicate.fromJson(jsonObject.get("entity")), DamageSourcePredicate.fromJson(jsonObject.get("killing_blow"))
        );
    }

    public void run(ServerPlayerEntity serverPlayerEntity, Entity entity, DamageSource damageSource) {
        KilledTrigger.PlayerListener playerListener = this.players.get(serverPlayerEntity.getAdvancements());
        if (playerListener != null) {
            playerListener.run(serverPlayerEntity, entity, damageSource);
        }
    }

    public static class C_22268524 extends AbstractCriterionTriggerInstance {
        private final EntityPredicate f_98275912;
        private final DamageSourcePredicate f_35417761;

        public C_22268524(Identifier identifier, EntityPredicate entityPredicate, DamageSourcePredicate damageSourcePredicate) {
            super(identifier);
            this.f_98275912 = entityPredicate;
            this.f_35417761 = damageSourcePredicate;
        }

        public static KilledTrigger.C_22268524 m_59506633(EntityPredicate.Builder builder, DamageSourcePredicate.Instance instance) {
            return new KilledTrigger.C_22268524(CriterionTriggers.PLAYER_KILLED_ENTITY.id, builder.build(), instance.build());
        }

        @Override
        public JsonElement toJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("entity", this.f_98275912.toJson());
            jsonObject.add("killing_blow", this.f_35417761.toJson());
            return jsonObject;
        }
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        private final EntityPredicate predicate;
        private final DamageSourcePredicate killingBlow;

        public Instance(Identifier identifier, EntityPredicate entityPredicate, DamageSourcePredicate damageSourcePredicate) {
            super(identifier);
            this.predicate = entityPredicate;
            this.killingBlow = damageSourcePredicate;
        }

        public static KilledTrigger.Instance playerKilledEntity(EntityPredicate.Builder builder) {
            return new KilledTrigger.Instance(CriterionTriggers.PLAYER_KILLED_ENTITY.id, builder.build(), DamageSourcePredicate.ANY);
        }

        public static KilledTrigger.Instance playerKilledEntity() {
            return new KilledTrigger.Instance(CriterionTriggers.PLAYER_KILLED_ENTITY.id, EntityPredicate.ANY, DamageSourcePredicate.ANY);
        }

        public static KilledTrigger.Instance playerKilledEntity(EntityPredicate.Builder builder, DamageSourcePredicate.Instance instance) {
            return new KilledTrigger.Instance(CriterionTriggers.PLAYER_KILLED_ENTITY.id, builder.build(), instance.build());
        }

        public static KilledTrigger.Instance entityKilledPlayer() {
            return new KilledTrigger.Instance(CriterionTriggers.ENTITY_KILLED_PLAYER.id, EntityPredicate.ANY, DamageSourcePredicate.ANY);
        }

        public boolean run(ServerPlayerEntity serverPlayerEntity, Entity entity, DamageSource damageSource) {
            return !this.killingBlow.matches(serverPlayerEntity, damageSource) ? false : this.predicate.matches(serverPlayerEntity, entity);
        }

        @Override
        public JsonElement toJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("entity", this.predicate.toJson());
            jsonObject.add("killing_blow", this.killingBlow.toJson());
            return jsonObject;
        }
    }

    static class PlayerListener {
        private final PlayerAdvancements player;
        private final Set<CriterionTrigger.Listener<KilledTrigger.Instance>> listener = Sets.newHashSet();

        public PlayerListener(PlayerAdvancements playerAdvancements) {
            this.player = playerAdvancements;
        }

        public boolean isEmpty() {
            return this.listener.isEmpty();
        }

        public void add(CriterionTrigger.Listener<KilledTrigger.Instance> listener) {
            this.listener.add(listener);
        }

        public void remove(CriterionTrigger.Listener<KilledTrigger.Instance> listener) {
            this.listener.remove(listener);
        }

        public void run(ServerPlayerEntity serverPlayerEntity, Entity entity, DamageSource damageSource) {
            List<CriterionTrigger.Listener<KilledTrigger.Instance>> list = null;

            for (CriterionTrigger.Listener<KilledTrigger.Instance> listener : this.listener) {
                if (listener.getTrigger().run(serverPlayerEntity, entity, damageSource)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener);
                }
            }

            if (list != null) {
                for (CriterionTrigger.Listener<KilledTrigger.Instance> listener2 : list) {
                    listener2.run(this.player);
                }
            }
        }
    }
}

