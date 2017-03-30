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

public class UsedEnderEyeTrigger implements CriterionTrigger<UsedEnderEyeTrigger.Instance> {
    private static final Identifier ID = new Identifier("used_ender_eye");
    private final Map<PlayerAdvancements, UsedEnderEyeTrigger.PlayerListeners> players = Maps.newHashMap();

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<UsedEnderEyeTrigger.Instance> listener) {
        UsedEnderEyeTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
        if (playerListeners == null) {
            playerListeners = new UsedEnderEyeTrigger.PlayerListeners(playerAdvancements);
            this.players.put(playerAdvancements, playerListeners);
        }

        playerListeners.add(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<UsedEnderEyeTrigger.Instance> listener) {
        UsedEnderEyeTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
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

    public UsedEnderEyeTrigger.Instance deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        NumberPredicate numberPredicate = NumberPredicate.fromJson(jsonObject.get("distance"));
        return new UsedEnderEyeTrigger.Instance(numberPredicate);
    }

    public void run(ServerPlayerEntity serverPlayerEntity, BlockPos blockPos) {
        UsedEnderEyeTrigger.PlayerListeners playerListeners = this.players.get(serverPlayerEntity.getAdvancements());
        if (playerListeners != null) {
            double d = serverPlayerEntity.x - blockPos.getX();
            double e = serverPlayerEntity.z - blockPos.getZ();
            playerListeners.run(d * d + e * e);
        }
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        private final NumberPredicate distance;

        public Instance(NumberPredicate numberPredicate) {
            super(UsedEnderEyeTrigger.ID);
            this.distance = numberPredicate;
        }

        public boolean run(double d) {
            return this.distance.matches(d);
        }
    }

    static class PlayerListeners {
        private final PlayerAdvancements player;
        private final Set<CriterionTrigger.Listener<UsedEnderEyeTrigger.Instance>> listeners = Sets.newHashSet();

        public PlayerListeners(PlayerAdvancements playerAdvancements) {
            this.player = playerAdvancements;
        }

        public boolean isEmpty() {
            return this.listeners.isEmpty();
        }

        public void add(CriterionTrigger.Listener<UsedEnderEyeTrigger.Instance> listener) {
            this.listeners.add(listener);
        }

        public void remove(CriterionTrigger.Listener<UsedEnderEyeTrigger.Instance> listener) {
            this.listeners.remove(listener);
        }

        public void run(double d) {
            List<CriterionTrigger.Listener<UsedEnderEyeTrigger.Instance>> list = null;

            for (CriterionTrigger.Listener<UsedEnderEyeTrigger.Instance> listener : this.listeners) {
                if (listener.getTrigger().run(d)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener);
                }
            }

            if (list != null) {
                for (CriterionTrigger.Listener<UsedEnderEyeTrigger.Instance> listener2 : list) {
                    listener2.run(this.player);
                }
            }
        }
    }
}

