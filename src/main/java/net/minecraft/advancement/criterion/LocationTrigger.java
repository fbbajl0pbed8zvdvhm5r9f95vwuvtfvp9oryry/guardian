package net.minecraft.advancement.criterion;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.advancement.PlayerAdvancements;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.dimension.DimensionType;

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
        JsonObject jsonObject2 = JsonUtils.getJsonObjectOrDefault(jsonObject, "position", new JsonObject());
        NumberPredicate numberPredicate = NumberPredicate.fromJson(jsonObject2.get("x"));
        NumberPredicate numberPredicate2 = NumberPredicate.fromJson(jsonObject2.get("y"));
        NumberPredicate numberPredicate3 = NumberPredicate.fromJson(jsonObject2.get("z"));
        DimensionType dimensionType = jsonObject.has("dimension") ? DimensionType.byKey(JsonUtils.getString(jsonObject, "dimension")) : null;
        String string = jsonObject.has("feature") ? JsonUtils.getString(jsonObject, "feature") : null;
        Biome biome = null;
        if (jsonObject.has("biome")) {
            Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "biome"));
            biome = Biome.REGISTRY.get(identifier);
            if (biome == null) {
                throw new JsonSyntaxException("Unknown biome '" + identifier + "'");
            }
        }

        return new LocationTrigger.Instance(this.id, numberPredicate, numberPredicate2, numberPredicate3, biome, string, dimensionType);
    }

    public void run(ServerPlayerEntity serverPlayerEntity) {
        LocationTrigger.PlayerListeners playerListeners = this.players.get(serverPlayerEntity.getAdvancements());
        if (playerListeners != null) {
            BlockPos blockPos = new BlockPos(serverPlayerEntity);
            Biome biome = serverPlayerEntity.getServerWorld().getBiome(blockPos);
            playerListeners.run(serverPlayerEntity.getServerWorld(), blockPos, biome);
        }
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        final NumberPredicate f_6514743;
        final NumberPredicate f_5304438;
        final NumberPredicate f_2606445;
        final Biome f_4508288;
        @Nullable
        private final String f_8438420;
        @Nullable
        private final DimensionType f_8210655;

        public Instance(
            Identifier identifier,
            NumberPredicate numberPredicate,
            NumberPredicate numberPredicate2,
            NumberPredicate numberPredicate3,
            @Nullable Biome biome,
            @Nullable String string,
            @Nullable DimensionType dimensionType
        ) {
            super(identifier);
            this.f_6514743 = numberPredicate;
            this.f_5304438 = numberPredicate2;
            this.f_2606445 = numberPredicate3;
            this.f_4508288 = biome;
            this.f_8438420 = string;
            this.f_8210655 = dimensionType;
        }

        public boolean run(ServerWorld serverWorld, BlockPos blockPos, Biome biome) {
            if (!this.f_6514743.matches(blockPos.getX())) {
                return false;
            } else if (!this.f_5304438.matches(blockPos.getY())) {
                return false;
            } else if (!this.f_2606445.matches(blockPos.getZ())) {
                return false;
            } else if (this.f_4508288 != null && this.f_4508288 != biome) {
                return false;
            } else {
                return this.f_8438420 != null && !serverWorld.getChunkSource().isInsideStructure(serverWorld, this.f_8438420, blockPos)
                    ? false
                    : this.f_8210655 == null || this.f_8210655 == serverWorld.dimension.getType();
            }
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

        public void run(ServerWorld serverWorld, BlockPos blockPos, Biome biome) {
            List<CriterionTrigger.Listener<LocationTrigger.Instance>> list = null;

            for (CriterionTrigger.Listener<LocationTrigger.Instance> listener : this.listeners) {
                if (listener.getTrigger().run(serverWorld, blockPos, biome)) {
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

