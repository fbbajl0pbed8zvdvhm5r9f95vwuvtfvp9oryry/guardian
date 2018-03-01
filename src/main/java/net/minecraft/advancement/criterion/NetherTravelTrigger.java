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
import net.minecraft.util.math.Vec3d;

public class NetherTravelTrigger implements CriterionTrigger<NetherTravelTrigger.Instance> {
    private static final Identifier ID = new Identifier("nether_travel");
    private final Map<PlayerAdvancements, NetherTravelTrigger.PlayerListeners> players = Maps.newHashMap();

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<NetherTravelTrigger.Instance> listener) {
        NetherTravelTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
        if (playerListeners == null) {
            playerListeners = new NetherTravelTrigger.PlayerListeners(playerAdvancements);
            this.players.put(playerAdvancements, playerListeners);
        }

        playerListeners.add(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<NetherTravelTrigger.Instance> listener) {
        NetherTravelTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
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

    public NetherTravelTrigger.Instance deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        LocationPredicate locationPredicate = LocationPredicate.fromJson(jsonObject.get("entered"));
        LocationPredicate locationPredicate2 = LocationPredicate.fromJson(jsonObject.get("exited"));
        DistancePredicate distancePredicate = DistancePredicate.fromJson(jsonObject.get("distance"));
        return new NetherTravelTrigger.Instance(locationPredicate, locationPredicate2, distancePredicate);
    }

    public void run(ServerPlayerEntity serverPlayerEntity, Vec3d vec3d) {
        NetherTravelTrigger.PlayerListeners playerListeners = this.players.get(serverPlayerEntity.getAdvancements());
        if (playerListeners != null) {
            playerListeners.run(serverPlayerEntity.getServerWorld(), vec3d, serverPlayerEntity.x, serverPlayerEntity.y, serverPlayerEntity.z);
        }
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        private final LocationPredicate start;
        private final LocationPredicate end;
        private final DistancePredicate distance;

        public Instance(LocationPredicate locationPredicate, LocationPredicate locationPredicate2, DistancePredicate distancePredicate) {
            super(NetherTravelTrigger.ID);
            this.start = locationPredicate;
            this.end = locationPredicate2;
            this.distance = distancePredicate;
        }

        public static NetherTravelTrigger.Instance travelledThroughNether(DistancePredicate distancePredicate) {
            return new NetherTravelTrigger.Instance(LocationPredicate.ANY, LocationPredicate.ANY, distancePredicate);
        }

        public boolean run(ServerWorld serverWorld, Vec3d vec3d, double d, double e, double f) {
            if (!this.start.matches(serverWorld, vec3d.x, vec3d.y, vec3d.z)) {
                return false;
            } else {
                return !this.end.matches(serverWorld, d, e, f) ? false : this.distance.matches(vec3d.x, vec3d.y, vec3d.z, d, e, f);
            }
        }

        @Override
        public JsonElement toJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("entered", this.start.toJson());
            jsonObject.add("exited", this.end.toJson());
            jsonObject.add("distance", this.distance.toJson());
            return jsonObject;
        }
    }

    static class PlayerListeners {
        private final PlayerAdvancements player;
        private final Set<CriterionTrigger.Listener<NetherTravelTrigger.Instance>> listeners = Sets.newHashSet();

        public PlayerListeners(PlayerAdvancements playerAdvancements) {
            this.player = playerAdvancements;
        }

        public boolean isEmpty() {
            return this.listeners.isEmpty();
        }

        public void add(CriterionTrigger.Listener<NetherTravelTrigger.Instance> listener) {
            this.listeners.add(listener);
        }

        public void remove(CriterionTrigger.Listener<NetherTravelTrigger.Instance> listener) {
            this.listeners.remove(listener);
        }

        public void run(ServerWorld serverWorld, Vec3d vec3d, double d, double e, double f) {
            List<CriterionTrigger.Listener<NetherTravelTrigger.Instance>> list = null;

            for (CriterionTrigger.Listener<NetherTravelTrigger.Instance> listener : this.listeners) {
                if (listener.getTrigger().run(serverWorld, vec3d, d, e, f)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener);
                }
            }

            if (list != null) {
                for (CriterionTrigger.Listener<NetherTravelTrigger.Instance> listener2 : list) {
                    listener2.run(this.player);
                }
            }
        }
    }
}

