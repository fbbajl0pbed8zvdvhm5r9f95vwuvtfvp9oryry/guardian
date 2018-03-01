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
import net.minecraft.util.math.Vec3d;

public class LevitationTrigger implements CriterionTrigger<LevitationTrigger.Instance> {
    private static final Identifier ID = new Identifier("levitation");
    private final Map<PlayerAdvancements, LevitationTrigger.PlayerListeners> players = Maps.newHashMap();

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<LevitationTrigger.Instance> listener) {
        LevitationTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
        if (playerListeners == null) {
            playerListeners = new LevitationTrigger.PlayerListeners(playerAdvancements);
            this.players.put(playerAdvancements, playerListeners);
        }

        playerListeners.add(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<LevitationTrigger.Instance> listener) {
        LevitationTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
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

    public LevitationTrigger.Instance deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        DistancePredicate distancePredicate = DistancePredicate.fromJson(jsonObject.get("distance"));
        NumberPredicate numberPredicate = NumberPredicate.fromJson(jsonObject.get("duration"));
        return new LevitationTrigger.Instance(distancePredicate, numberPredicate);
    }

    public void run(ServerPlayerEntity serverPlayerEntity, Vec3d vec3d, int i) {
        LevitationTrigger.PlayerListeners playerListeners = this.players.get(serverPlayerEntity.getAdvancements());
        if (playerListeners != null) {
            playerListeners.run(serverPlayerEntity, vec3d, i);
        }
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        private final DistancePredicate distance;
        private final NumberPredicate duration;

        public Instance(DistancePredicate distancePredicate, NumberPredicate numberPredicate) {
            super(LevitationTrigger.ID);
            this.distance = distancePredicate;
            this.duration = numberPredicate;
        }

        public static LevitationTrigger.Instance levitated(DistancePredicate distancePredicate) {
            return new LevitationTrigger.Instance(distancePredicate, NumberPredicate.ANY);
        }

        public boolean run(ServerPlayerEntity serverPlayerEntity, Vec3d vec3d, int i) {
            return !this.distance.matches(vec3d.x, vec3d.y, vec3d.z, serverPlayerEntity.x, serverPlayerEntity.y, serverPlayerEntity.z)
                ? false
                : this.duration.matches(i);
        }

        @Override
        public JsonElement toJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("distance", this.distance.toJson());
            jsonObject.add("duration", this.duration.toJson());
            return jsonObject;
        }
    }

    static class PlayerListeners {
        private final PlayerAdvancements player;
        private final Set<CriterionTrigger.Listener<LevitationTrigger.Instance>> listeners = Sets.newHashSet();

        public PlayerListeners(PlayerAdvancements playerAdvancements) {
            this.player = playerAdvancements;
        }

        public boolean isEmpty() {
            return this.listeners.isEmpty();
        }

        public void add(CriterionTrigger.Listener<LevitationTrigger.Instance> listener) {
            this.listeners.add(listener);
        }

        public void remove(CriterionTrigger.Listener<LevitationTrigger.Instance> listener) {
            this.listeners.remove(listener);
        }

        public void run(ServerPlayerEntity serverPlayerEntity, Vec3d vec3d, int i) {
            List<CriterionTrigger.Listener<LevitationTrigger.Instance>> list = null;

            for (CriterionTrigger.Listener<LevitationTrigger.Instance> listener : this.listeners) {
                if (listener.getTrigger().run(serverPlayerEntity, vec3d, i)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener);
                }
            }

            if (list != null) {
                for (CriterionTrigger.Listener<LevitationTrigger.Instance> listener2 : list) {
                    listener2.run(this.player);
                }
            }
        }
    }
}

