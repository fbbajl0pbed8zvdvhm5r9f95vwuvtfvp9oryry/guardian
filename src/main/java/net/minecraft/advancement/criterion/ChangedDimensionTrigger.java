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
import javax.annotation.Nullable;
import net.minecraft.advancement.PlayerAdvancements;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.dimension.DimensionType;

public class ChangedDimensionTrigger implements CriterionTrigger<ChangedDimensionTrigger.Instance> {
    private static final Identifier ID = new Identifier("changed_dimension");
    private final Map<PlayerAdvancements, ChangedDimensionTrigger.PlayerListeners> players = Maps.newHashMap();

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<ChangedDimensionTrigger.Instance> listener) {
        ChangedDimensionTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
        if (playerListeners == null) {
            playerListeners = new ChangedDimensionTrigger.PlayerListeners(playerAdvancements);
            this.players.put(playerAdvancements, playerListeners);
        }

        playerListeners.add(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<ChangedDimensionTrigger.Instance> listener) {
        ChangedDimensionTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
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

    public ChangedDimensionTrigger.Instance deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        DimensionType dimensionType = jsonObject.has("from") ? DimensionType.byKey(new Identifier(JsonUtils.getString(jsonObject, "from"))) : null;
        DimensionType dimensionType2 = jsonObject.has("to") ? DimensionType.byKey(new Identifier(JsonUtils.getString(jsonObject, "to"))) : null;
        return new ChangedDimensionTrigger.Instance(dimensionType, dimensionType2);
    }

    public void run(ServerPlayerEntity serverPlayerEntity, DimensionType dimensionType, DimensionType dimensionType2) {
        ChangedDimensionTrigger.PlayerListeners playerListeners = this.players.get(serverPlayerEntity.getAdvancements());
        if (playerListeners != null) {
            playerListeners.run(dimensionType, dimensionType2);
        }
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        @Nullable
        private final DimensionType from;
        @Nullable
        private final DimensionType to;

        public Instance(@Nullable DimensionType dimensionType, @Nullable DimensionType dimensionType2) {
            super(ChangedDimensionTrigger.ID);
            this.from = dimensionType;
            this.to = dimensionType2;
        }

        public static ChangedDimensionTrigger.Instance changedDimension(DimensionType dimensionType) {
            return new ChangedDimensionTrigger.Instance(null, dimensionType);
        }

        public boolean run(DimensionType dimensionType, DimensionType dimensionType2) {
            return this.from != null && this.from != dimensionType ? false : this.to == null || this.to == dimensionType2;
        }

        @Override
        public JsonElement toJson() {
            JsonObject jsonObject = new JsonObject();
            if (this.from != null) {
                jsonObject.addProperty("from", DimensionType.getKey(this.from).toString());
            }

            if (this.to != null) {
                jsonObject.addProperty("to", DimensionType.getKey(this.to).toString());
            }

            return jsonObject;
        }
    }

    static class PlayerListeners {
        private final PlayerAdvancements player;
        private final Set<CriterionTrigger.Listener<ChangedDimensionTrigger.Instance>> listeners = Sets.newHashSet();

        public PlayerListeners(PlayerAdvancements playerAdvancements) {
            this.player = playerAdvancements;
        }

        public boolean isEmpty() {
            return this.listeners.isEmpty();
        }

        public void add(CriterionTrigger.Listener<ChangedDimensionTrigger.Instance> listener) {
            this.listeners.add(listener);
        }

        public void remove(CriterionTrigger.Listener<ChangedDimensionTrigger.Instance> listener) {
            this.listeners.remove(listener);
        }

        public void run(DimensionType dimensionType, DimensionType dimensionType2) {
            List<CriterionTrigger.Listener<ChangedDimensionTrigger.Instance>> list = null;

            for (CriterionTrigger.Listener<ChangedDimensionTrigger.Instance> listener : this.listeners) {
                if (listener.getTrigger().run(dimensionType, dimensionType2)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener);
                }
            }

            if (list != null) {
                for (CriterionTrigger.Listener<ChangedDimensionTrigger.Instance> listener2 : list) {
                    listener2.run(this.player);
                }
            }
        }
    }
}

