package net.minecraft.advancements.critereon;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public class ChanneledLightningTrigger implements CriterionTrigger<TriggerInstance> {
    private static final ResourceLocation ID = new ResourceLocation("channeled_lightning");
    private final Map<PlayerAdvancements, PlayerListeners> players = Maps.newHashMap();

    public ResourceLocation getId() {
        return ID;
    }

    public void addPlayerListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<TriggerInstance> listener) {
        PlayerListeners playerListeners = (PlayerListeners)this.players.get(playerAdvancements);
        if (playerListeners == null) {
            playerListeners = new PlayerListeners(playerAdvancements);
            this.players.put(playerAdvancements, playerListeners);
        }

        playerListeners.addListener(listener);
    }

    public void removePlayerListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<TriggerInstance> listener) {
        PlayerListeners playerListeners = (PlayerListeners)this.players.get(playerAdvancements);
        if (playerListeners != null) {
            playerListeners.removeListener(listener);
            if (playerListeners.isEmpty()) {
                this.players.remove(playerAdvancements);
            }
        }

    }

    public void removePlayerListeners(PlayerAdvancements playerAdvancements) {
        this.players.remove(playerAdvancements);
    }

    public TriggerInstance createInstance(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        EntityPredicate[] entityPredicates = EntityPredicate.fromJsonArray(jsonObject.get("victims"));
        return new TriggerInstance(entityPredicates);
    }

    public void trigger(ServerPlayer serverPlayer, Collection<? extends Entity> collection) {
        PlayerListeners playerListeners = (PlayerListeners)this.players.get(serverPlayer.getAdvancements());
        if (playerListeners != null) {
            playerListeners.trigger(serverPlayer, collection);
        }

    }

    static class PlayerListeners {
        private final PlayerAdvancements player;
        private final Set<CriterionTrigger.Listener<TriggerInstance>> listeners = Sets.newHashSet();

        public PlayerListeners(PlayerAdvancements playerAdvancements) {
            this.player = playerAdvancements;
        }

        public boolean isEmpty() {
            return this.listeners.isEmpty();
        }

        public void addListener(CriterionTrigger.Listener<TriggerInstance> listener) {
            this.listeners.add(listener);
        }

        public void removeListener(CriterionTrigger.Listener<TriggerInstance> listener) {
            this.listeners.remove(listener);
        }

        public void trigger(ServerPlayer serverPlayer, Collection<? extends Entity> collection) {
            List<CriterionTrigger.Listener<TriggerInstance>> list = null;
            Iterator var4 = this.listeners.iterator();

            CriterionTrigger.Listener listener2;
            while(var4.hasNext()) {
                listener2 = (CriterionTrigger.Listener)var4.next();
                if (((TriggerInstance)listener2.getTriggerInstance()).matches(serverPlayer, collection)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener2);
                }
            }

            if (list != null) {
                var4 = list.iterator();

                while(var4.hasNext()) {
                    listener2 = (CriterionTrigger.Listener)var4.next();
                    listener2.run(this.player);
                }
            }

        }
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final EntityPredicate[] victims;

        public TriggerInstance(EntityPredicate[] entityPredicates) {
            super(ChanneledLightningTrigger.ID);
            this.victims = entityPredicates;
        }

        public static TriggerInstance channeledLightning(EntityPredicate... entityPredicates) {
            return new TriggerInstance(entityPredicates);
        }

        public boolean matches(ServerPlayer serverPlayer, Collection<? extends Entity> collection) {
            EntityPredicate[] var3 = this.victims;
            int var4 = var3.length;

            for(int var5 = 0; var5 < var4; ++var5) {
                EntityPredicate entityPredicate = var3[var5];
                boolean bl = false;
                Iterator var8 = collection.iterator();

                while(var8.hasNext()) {
                    Entity entity = (Entity)var8.next();
                    if (entityPredicate.matches(serverPlayer, entity)) {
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

        public JsonElement serializeToJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("victims", EntityPredicate.serializeArrayToJson(this.victims));
            return jsonObject;
        }
    }
}

