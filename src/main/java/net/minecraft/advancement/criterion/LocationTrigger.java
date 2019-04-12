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
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public class LocationTrigger implements CriterionTrigger<LocationTrigger.Instance> {
    private final Identifier id;
    private final Map<PlayerAdvancements, LocationTrigger.PlayerListeners> players = Maps.newHashMap();

    public LocationTrigger(Identifier identifier) {
        this.id = identifier;
    }

    @Override
    public Identifier getId() {
        return this.id;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<LocationTrigger.Instance> listener) {
        LocationTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
        if (playerListeners == null) {
            playerListeners = new LocationTrigger.PlayerListeners(playerAdvancements);
            this.players.put(playerAdvancements, playerListeners);
        }

        playerListeners.add(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<LocationTrigger.Instance> listener) {
        LocationTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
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

    public LocationTrigger.Instance deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        LocationPredicate locationPredicate = LocationPredicate.fromJson(jsonObject);
        return new LocationTrigger.Instance(this.id, locationPredicate);
    }

    public void run(ServerPlayerEntity serverPlayerEntity) {
        LocationTrigger.PlayerListeners playerListeners = this.players.get(serverPlayerEntity.getAdvancements());
        if (playerListeners != null) {
            playerListeners.run(serverPlayerEntity.getServerWorld(), serverPlayerEntity.x, serverPlayerEntity.y, serverPlayerEntity.z);
        }
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        private final LocationPredicate location;

        public Instance(Identifier identifier, LocationPredicate locationPredicate) {
            super(identifier);
            this.location = locationPredicate;
        }

        public static LocationTrigger.Instance located(LocationPredicate locationPredicate) {
            return new LocationTrigger.Instance(CriterionTriggers.LOCATION.id, locationPredicate);
        }

        public static LocationTrigger.Instance sleptInBed() {
            return new LocationTrigger.Instance(CriterionTriggers.SLEPT_IN_BED.id, LocationPredicate.ANY);
        }

        public static LocationTrigger.Instance m_98247558() {
            return new LocationTrigger.Instance(CriterionTriggers.f_26524028.id, LocationPredicate.ANY);
        }

        public boolean run(ServerWorld serverWorld, double d, double e, double f) {
            return this.location.matches(serverWorld, d, e, f);
        }

        @Override
        public JsonElement toJson() {
            return this.location.toJson();
        }
    }

    static class PlayerListeners {
        private final PlayerAdvancements player;
        private final Set<CriterionTrigger.Listener<LocationTrigger.Instance>> listeners = Sets.newHashSet();

        public PlayerListeners(PlayerAdvancements playerAdvancements) {
            this.player = playerAdvancements;
        }

        public boolean isEmpty() {
            return this.listeners.isEmpty();
        }

        public void add(CriterionTrigger.Listener<LocationTrigger.Instance> listener) {
            this.listeners.add(listener);
        }

        public void remove(CriterionTrigger.Listener<LocationTrigger.Instance> listener) {
            this.listeners.remove(listener);
        }

        public void run(ServerWorld serverWorld, double d, double e, double f) {
            List<CriterionTrigger.Listener<LocationTrigger.Instance>> list = null;

            for (CriterionTrigger.Listener<LocationTrigger.Instance> listener : this.listeners) {
                if (listener.getTrigger().run(serverWorld, d, e, f)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener);
                }
            }

            if (list != null) {
                for (CriterionTrigger.Listener<LocationTrigger.Instance> listener2 : list) {
                    listener2.run(this.player);
                }
            }
        }
    }
}

