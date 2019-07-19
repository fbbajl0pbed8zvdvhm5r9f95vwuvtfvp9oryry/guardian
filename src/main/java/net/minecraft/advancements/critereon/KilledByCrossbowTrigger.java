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
import net.minecraft.world.entity.EntityType;

public class KilledByCrossbowTrigger implements CriterionTrigger<TriggerInstance> {
    private static final ResourceLocation ID = new ResourceLocation("killed_by_crossbow");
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
        MinMaxBounds.Ints ints = MinMaxBounds.Ints.fromJson(jsonObject.get("unique_entity_types"));
        return new TriggerInstance(entityPredicates, ints);
    }

    public void trigger(ServerPlayer serverPlayer, Collection<Entity> collection, int i) {
        PlayerListeners playerListeners = (PlayerListeners)this.players.get(serverPlayer.getAdvancements());
        if (playerListeners != null) {
            playerListeners.trigger(serverPlayer, collection, i);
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

        public void trigger(ServerPlayer serverPlayer, Collection<Entity> collection, int i) {
            List<CriterionTrigger.Listener<TriggerInstance>> list = null;
            Iterator var5 = this.listeners.iterator();

            CriterionTrigger.Listener listener2;
            while(var5.hasNext()) {
                listener2 = (CriterionTrigger.Listener)var5.next();
                if (((TriggerInstance)listener2.getTriggerInstance()).matches(serverPlayer, collection, i)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener2);
                }
            }

            if (list != null) {
                var5 = list.iterator();

                while(var5.hasNext()) {
                    listener2 = (CriterionTrigger.Listener)var5.next();
                    listener2.run(this.player);
                }
            }

        }
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final EntityPredicate[] victims;
        private final MinMaxBounds.Ints uniqueEntityTypes;

        public TriggerInstance(EntityPredicate[] entityPredicates, MinMaxBounds.Ints ints) {
            super(KilledByCrossbowTrigger.ID);
            this.victims = entityPredicates;
            this.uniqueEntityTypes = ints;
        }

        public static TriggerInstance crossbowKilled(EntityPredicate.Builder... builders) {
            EntityPredicate[] entityPredicates = new EntityPredicate[builders.length];

            for(int i = 0; i < builders.length; ++i) {
                EntityPredicate.Builder builder = builders[i];
                entityPredicates[i] = builder.build();
            }

            return new TriggerInstance(entityPredicates, MinMaxBounds.Ints.ANY);
        }

        public static TriggerInstance crossbowKilled(MinMaxBounds.Ints ints) {
            EntityPredicate[] entityPredicates = new EntityPredicate[0];
            return new TriggerInstance(entityPredicates, ints);
        }

        public boolean matches(ServerPlayer serverPlayer, Collection<Entity> collection, int i) {
            if (this.victims.length > 0) {
                List<Entity> list = Lists.newArrayList((Iterable)collection);
                EntityPredicate[] var5 = this.victims;
                int var6 = var5.length;

                for(int var7 = 0; var7 < var6; ++var7) {
                    EntityPredicate entityPredicate = var5[var7];
                    boolean bl = false;
                    Iterator<Entity> iterator = list.iterator();

                    while(iterator.hasNext()) {
                        Entity entity = (Entity)iterator.next();
                        if (entityPredicate.matches(serverPlayer, entity)) {
                            iterator.remove();
                            bl = true;
                            break;
                        }
                    }

                    if (!bl) {
                        return false;
                    }
                }
            }

            if (this.uniqueEntityTypes == MinMaxBounds.Ints.ANY) {
                return true;
            } else {
                Set<EntityType<?>> set = Sets.newHashSet();
                Iterator var13 = collection.iterator();

                while(var13.hasNext()) {
                    Entity entity2 = (Entity)var13.next();
                    set.add(entity2.getType());
                }

                return this.uniqueEntityTypes.matches(set.size()) && this.uniqueEntityTypes.matches(i);
            }
        }

        public JsonElement serializeToJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("victims", EntityPredicate.serializeArrayToJson(this.victims));
            jsonObject.add("unique_entity_types", this.uniqueEntityTypes.serializeToJson());
            return jsonObject;
        }
    }
}

