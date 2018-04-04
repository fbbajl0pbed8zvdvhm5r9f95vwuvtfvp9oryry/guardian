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
import net.minecraft.entity.Entity;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

public class ChanneledLightningTrigger implements CriterionTrigger<ChanneledLightningTrigger.Instance> {
    private static final Identifier ID = new Identifier("channeled_lightning");
    private final Map<PlayerAdvancements, ChanneledLightningTrigger.PlayerListener> players = Maps.newHashMap();

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<ChanneledLightningTrigger.Instance> listener) {
        ChanneledLightningTrigger.PlayerListener playerListener = this.players.get(playerAdvancements);
        if (playerListener == null) {
            playerListener = new ChanneledLightningTrigger.PlayerListener(playerAdvancements);
            this.players.put(playerAdvancements, playerListener);
        }

        playerListener.add(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<ChanneledLightningTrigger.Instance> listener) {
        ChanneledLightningTrigger.PlayerListener playerListener = this.players.get(playerAdvancements);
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

    public ChanneledLightningTrigger.Instance deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        EntityPredicate[] entityPredicates = EntityPredicate.fromJsonArray(jsonObject.get("victims"));
        return new ChanneledLightningTrigger.Instance(entityPredicates);
    }

    public void run(ServerPlayerEntity serverPlayerEntity, Collection<? extends Entity> collection) {
        ChanneledLightningTrigger.PlayerListener playerListener = this.players.get(serverPlayerEntity.getAdvancements());
        if (playerListener != null) {
            playerListener.run(serverPlayerEntity, collection);
        }
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        private final EntityPredicate[] victims;

        public Instance(EntityPredicate[] entityPredicates) {
            super(ChanneledLightningTrigger.ID);
            this.victims = entityPredicates;
        }

        public static ChanneledLightningTrigger.Instance channeledLightning(EntityPredicate... entityPredicates) {
            return new ChanneledLightningTrigger.Instance(entityPredicates);
        }

        public boolean matches(ServerPlayerEntity serverPlayerEntity, Collection<? extends Entity> collection) {
            for (EntityPredicate entityPredicate : this.victims) {
                boolean bl = false;

                for (Entity entity : collection) {
                    if (entityPredicate.matches(serverPlayerEntity, entity)) {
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
            jsonObject.add("victims", EntityPredicate.toJsonArray(this.victims));
            return jsonObject;
        }
    }

    static class PlayerListener {
        private final PlayerAdvancements player;
        private final Set<CriterionTrigger.Listener<ChanneledLightningTrigger.Instance>> listeners = Sets.newHashSet();

        public PlayerListener(PlayerAdvancements playerAdvancements) {
            this.player = playerAdvancements;
        }

        public boolean isEmpty() {
            return this.listeners.isEmpty();
        }

        public void add(CriterionTrigger.Listener<ChanneledLightningTrigger.Instance> listener) {
            this.listeners.add(listener);
        }

        public void remove(CriterionTrigger.Listener<ChanneledLightningTrigger.Instance> listener) {
            this.listeners.remove(listener);
        }

        public void run(ServerPlayerEntity serverPlayerEntity, Collection<? extends Entity> collection) {
            List<CriterionTrigger.Listener<ChanneledLightningTrigger.Instance>> list = null;

            for (CriterionTrigger.Listener<ChanneledLightningTrigger.Instance> listener : this.listeners) {
                if (listener.getTrigger().matches(serverPlayerEntity, collection)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener);
                }
            }

            if (list != null) {
                for (CriterionTrigger.Listener<ChanneledLightningTrigger.Instance> listener2 : list) {
                    listener2.run(this.player);
                }
            }
        }
    }
}

