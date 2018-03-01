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
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

public class ConstructBeaconTrigger implements CriterionTrigger<ConstructBeaconTrigger.Instance> {
    private static final Identifier ID = new Identifier("construct_beacon");
    private final Map<PlayerAdvancements, ConstructBeaconTrigger.PlayerListeners> players = Maps.newHashMap();

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<ConstructBeaconTrigger.Instance> listener) {
        ConstructBeaconTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
        if (playerListeners == null) {
            playerListeners = new ConstructBeaconTrigger.PlayerListeners(playerAdvancements);
            this.players.put(playerAdvancements, playerListeners);
        }

        playerListeners.add(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<ConstructBeaconTrigger.Instance> listener) {
        ConstructBeaconTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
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

    public ConstructBeaconTrigger.Instance deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        NumberPredicate numberPredicate = NumberPredicate.fromJson(jsonObject.get("level"));
        return new ConstructBeaconTrigger.Instance(numberPredicate);
    }

    public void run(ServerPlayerEntity serverPlayerEntity, BeaconBlockEntity beaconBlockEntity) {
        ConstructBeaconTrigger.PlayerListeners playerListeners = this.players.get(serverPlayerEntity.getAdvancements());
        if (playerListeners != null) {
            playerListeners.run(beaconBlockEntity);
        }
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        private final NumberPredicate level;

        public Instance(NumberPredicate numberPredicate) {
            super(ConstructBeaconTrigger.ID);
            this.level = numberPredicate;
        }

        public static ConstructBeaconTrigger.Instance constructedBeacon(NumberPredicate numberPredicate) {
            return new ConstructBeaconTrigger.Instance(numberPredicate);
        }

        public boolean run(BeaconBlockEntity beaconBlockEntity) {
            return this.level.matches(beaconBlockEntity.getLevel());
        }

        @Override
        public JsonElement toJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("level", this.level.toJson());
            return jsonObject;
        }
    }

    static class PlayerListeners {
        private final PlayerAdvancements player;
        private final Set<CriterionTrigger.Listener<ConstructBeaconTrigger.Instance>> listeners = Sets.newHashSet();

        public PlayerListeners(PlayerAdvancements playerAdvancements) {
            this.player = playerAdvancements;
        }

        public boolean isEmpty() {
            return this.listeners.isEmpty();
        }

        public void add(CriterionTrigger.Listener<ConstructBeaconTrigger.Instance> listener) {
            this.listeners.add(listener);
        }

        public void remove(CriterionTrigger.Listener<ConstructBeaconTrigger.Instance> listener) {
            this.listeners.remove(listener);
        }

        public void run(BeaconBlockEntity beaconBlockEntity) {
            List<CriterionTrigger.Listener<ConstructBeaconTrigger.Instance>> list = null;

            for (CriterionTrigger.Listener<ConstructBeaconTrigger.Instance> listener : this.listeners) {
                if (listener.getTrigger().run(beaconBlockEntity)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener);
                }
            }

            if (list != null) {
                for (CriterionTrigger.Listener<ConstructBeaconTrigger.Instance> listener2 : list) {
                    listener2.run(this.player);
                }
            }
        }
    }
}

