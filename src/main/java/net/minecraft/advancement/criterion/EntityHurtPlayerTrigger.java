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
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

public class EntityHurtPlayerTrigger implements CriterionTrigger<EntityHurtPlayerTrigger.Instance> {
    private static final Identifier ID = new Identifier("entity_hurt_player");
    private final Map<PlayerAdvancements, EntityHurtPlayerTrigger.PlayerListeners> listeners = Maps.newHashMap();

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<EntityHurtPlayerTrigger.Instance> listener) {
        EntityHurtPlayerTrigger.PlayerListeners playerListeners = this.listeners.get(playerAdvancements);
        if (playerListeners == null) {
            playerListeners = new EntityHurtPlayerTrigger.PlayerListeners(playerAdvancements);
            this.listeners.put(playerAdvancements, playerListeners);
        }

        playerListeners.add(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<EntityHurtPlayerTrigger.Instance> listener) {
        EntityHurtPlayerTrigger.PlayerListeners playerListeners = this.listeners.get(playerAdvancements);
        if (playerListeners != null) {
            playerListeners.remove(listener);
            if (playerListeners.isEmpty()) {
                this.listeners.remove(playerAdvancements);
            }
        }
    }

    @Override
    public void clearListeners(PlayerAdvancements playerAdvancements) {
        this.listeners.remove(playerAdvancements);
    }

    public EntityHurtPlayerTrigger.Instance deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        DamagePredicate damagePredicate = DamagePredicate.fromJson(jsonObject.get("damage"));
        return new EntityHurtPlayerTrigger.Instance(damagePredicate);
    }

    public void run(ServerPlayerEntity serverPlayerEntity, DamageSource damageSource, float f, float g, boolean bl) {
        EntityHurtPlayerTrigger.PlayerListeners playerListeners = this.listeners.get(serverPlayerEntity.getAdvancements());
        if (playerListeners != null) {
            playerListeners.run(serverPlayerEntity, damageSource, f, g, bl);
        }
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        private final DamagePredicate damage;

        public Instance(DamagePredicate damagePredicate) {
            super(EntityHurtPlayerTrigger.ID);
            this.damage = damagePredicate;
        }

        public static EntityHurtPlayerTrigger.Instance entityHurtPlayer(DamagePredicate.Instance instance) {
            return new EntityHurtPlayerTrigger.Instance(instance.build());
        }

        public boolean run(ServerPlayerEntity serverPlayerEntity, DamageSource damageSource, float f, float g, boolean bl) {
            return this.damage.matches(serverPlayerEntity, damageSource, f, g, bl);
        }

        @Override
        public JsonElement toJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("damage", this.damage.toJson());
            return jsonObject;
        }
    }

    static class PlayerListeners {
        private final PlayerAdvancements player;
        private final Set<CriterionTrigger.Listener<EntityHurtPlayerTrigger.Instance>> listeners = Sets.newHashSet();

        public PlayerListeners(PlayerAdvancements playerAdvancements) {
            this.player = playerAdvancements;
        }

        public boolean isEmpty() {
            return this.listeners.isEmpty();
        }

        public void add(CriterionTrigger.Listener<EntityHurtPlayerTrigger.Instance> listener) {
            this.listeners.add(listener);
        }

        public void remove(CriterionTrigger.Listener<EntityHurtPlayerTrigger.Instance> listener) {
            this.listeners.remove(listener);
        }

        public void run(ServerPlayerEntity serverPlayerEntity, DamageSource damageSource, float f, float g, boolean bl) {
            List<CriterionTrigger.Listener<EntityHurtPlayerTrigger.Instance>> list = null;

            for (CriterionTrigger.Listener<EntityHurtPlayerTrigger.Instance> listener : this.listeners) {
                if (listener.getTrigger().run(serverPlayerEntity, damageSource, f, g, bl)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener);
                }
            }

            if (list != null) {
                for (CriterionTrigger.Listener<EntityHurtPlayerTrigger.Instance> listener2 : list) {
                    listener2.run(this.player);
                }
            }
        }
    }
}

