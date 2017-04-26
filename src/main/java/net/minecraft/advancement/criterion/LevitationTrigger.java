package net.minecraft.advancement.criterion;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.advancement.PlayerAdvancements;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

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
        NumberPredicate numberPredicate = NumberPredicate.fromJson(jsonObject.get("distance"));
        NumberPredicate numberPredicate2 = NumberPredicate.fromJson(jsonObject.get("duration"));
        return new LevitationTrigger.Instance(numberPredicate, numberPredicate2);
    }

    public void run(ServerPlayerEntity serverPlayerEntity, BlockPos blockPos, int i) {
        LevitationTrigger.PlayerListeners playerListeners = this.players.get(serverPlayerEntity.getAdvancements());
        if (playerListeners != null) {
            playerListeners.run(serverPlayerEntity, blockPos, i);
        }

        System.out.println("levitated for " + blockPos.distanceTo((int)serverPlayerEntity.x, (int)serverPlayerEntity.y, (int)serverPlayerEntity.z) + " - " + i);
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        private final NumberPredicate distance;
        private final NumberPredicate duration;

        public Instance(NumberPredicate numberPredicate, NumberPredicate numberPredicate2) {
            super(LevitationTrigger.ID);
            this.distance = numberPredicate;
            this.duration = numberPredicate2;
        }

        public boolean run(ServerPlayerEntity serverPlayerEntity, BlockPos blockPos, int i) {
            return !this.distance.matches(blockPos.squaredDistanceTo(serverPlayerEntity.x, serverPlayerEntity.y, serverPlayerEntity.z))
                ? false
                : this.duration.matches(i);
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

        public void run(ServerPlayerEntity serverPlayerEntity, BlockPos blockPos, int i) {
            List<CriterionTrigger.Listener<LevitationTrigger.Instance>> list = null;

            for (CriterionTrigger.Listener<LevitationTrigger.Instance> listener : this.listeners) {
                if (listener.getTrigger().run(serverPlayerEntity, blockPos, i)) {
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

