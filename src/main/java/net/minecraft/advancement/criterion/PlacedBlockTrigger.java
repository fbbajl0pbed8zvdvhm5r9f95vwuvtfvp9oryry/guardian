package net.minecraft.advancement.criterion;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.advancement.PlayerAdvancements;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.Property;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;

public class PlacedBlockTrigger implements CriterionTrigger<PlacedBlockTrigger.Instance> {
    private static final Identifier ID = new Identifier("placed_block");
    private final Map<PlayerAdvancements, PlacedBlockTrigger.PlayerListeners> players = Maps.newHashMap();

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<PlacedBlockTrigger.Instance> listener) {
        PlacedBlockTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
        if (playerListeners == null) {
            playerListeners = new PlacedBlockTrigger.PlayerListeners(playerAdvancements);
            this.players.put(playerAdvancements, playerListeners);
        }

        playerListeners.add(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<PlacedBlockTrigger.Instance> listener) {
        PlacedBlockTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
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

    public PlacedBlockTrigger.Instance deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        Block block = null;
        if (jsonObject.has("block")) {
            Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "block"));
            if (!Registry.BLOCK.containsKey(identifier)) {
                throw new JsonSyntaxException("Unknown block type '" + identifier + "'");
            }

            block = Registry.BLOCK.getOrDefault(identifier);
        }

        Map<Property<?>, Object> map = null;
        if (jsonObject.has("state")) {
            if (block == null) {
                throw new JsonSyntaxException("Can't define block state without a specific block type");
            }

            StateDefinition<Block, BlockState> stateDefinition = block.stateDefinition();

            for (Entry<String, JsonElement> entry : JsonUtils.getJsonObject(jsonObject, "state").entrySet()) {
                Property<?> property = stateDefinition.getProperty(entry.getKey());
                if (property == null) {
                    throw new JsonSyntaxException("Unknown block state property '" + entry.getKey() + "' for block '" + Registry.BLOCK.getKey(block) + "'");
                }

                String string = JsonUtils.asString(entry.getValue(), entry.getKey());
                Optional<?> optional = property.getValue(string);
                if (!optional.isPresent()) {
                    throw new JsonSyntaxException(
                        "Invalid block state value '" + string + "' for property '" + entry.getKey() + "' on block '" + Registry.BLOCK.getKey(block) + "'"
                    );
                }

                if (map == null) {
                    map = Maps.newHashMap();
                }

                map.put(property, optional.get());
            }
        }

        LocationPredicate locationPredicate = LocationPredicate.fromJson(jsonObject.get("location"));
        ItemPredicate itemPredicate = ItemPredicate.fromJson(jsonObject.get("item"));
        return new PlacedBlockTrigger.Instance(block, map, locationPredicate, itemPredicate);
    }

    public void run(ServerPlayerEntity serverPlayerEntity, BlockPos blockPos, ItemStack itemStack) {
        BlockState blockState = serverPlayerEntity.world.getBlockState(blockPos);
        PlacedBlockTrigger.PlayerListeners playerListeners = this.players.get(serverPlayerEntity.getAdvancements());
        if (playerListeners != null) {
            playerListeners.run(blockState, blockPos, serverPlayerEntity.getServerWorld(), itemStack);
        }
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        private final Block block;
        private final Map<Property<?>, Object> properties;
        private final LocationPredicate location;
        private final ItemPredicate item;

        public Instance(@Nullable Block block, @Nullable Map<Property<?>, Object> map, LocationPredicate locationPredicate, ItemPredicate itemPredicate) {
            super(PlacedBlockTrigger.ID);
            this.block = block;
            this.properties = map;
            this.location = locationPredicate;
            this.item = itemPredicate;
        }

        public static PlacedBlockTrigger.Instance placedBlock(Block block) {
            return new PlacedBlockTrigger.Instance(block, null, LocationPredicate.ANY, ItemPredicate.ANY);
        }

        public boolean run(BlockState blockState, BlockPos blockPos, ServerWorld serverWorld, ItemStack itemStack) {
            if (this.block != null && blockState.getBlock() != this.block) {
                return false;
            }

            if (this.properties != null) {
                for (Entry<Property<?>, Object> entry : this.properties.entrySet()) {
                    if (blockState.get(entry.getKey()) != entry.getValue()) {
                        return false;
                    }
                }
            }

            return !this.location.matches(serverWorld, blockPos.getX(), blockPos.getY(), blockPos.getZ()) ? false : this.item.matches(itemStack);
        }

        @Override
        public JsonElement toJson() {
            JsonObject jsonObject = new JsonObject();
            if (this.block != null) {
                jsonObject.addProperty("block", Registry.BLOCK.getKey(this.block).toString());
            }

            if (this.properties != null) {
                JsonObject jsonObject2 = new JsonObject();

                for (Entry<Property<?>, Object> entry : this.properties.entrySet()) {
                    jsonObject2.addProperty(entry.getKey().getName(), Utils.getValueName(entry.getKey(), entry.getValue()));
                }

                jsonObject.add("state", jsonObject2);
            }

            jsonObject.add("location", this.location.toJson());
            jsonObject.add("item", this.item.toJson());
            return jsonObject;
        }
    }

    static class PlayerListeners {
        private final PlayerAdvancements player;
        private final Set<CriterionTrigger.Listener<PlacedBlockTrigger.Instance>> listeners = Sets.newHashSet();

        public PlayerListeners(PlayerAdvancements playerAdvancements) {
            this.player = playerAdvancements;
        }

        public boolean isEmpty() {
            return this.listeners.isEmpty();
        }

        public void add(CriterionTrigger.Listener<PlacedBlockTrigger.Instance> listener) {
            this.listeners.add(listener);
        }

        public void remove(CriterionTrigger.Listener<PlacedBlockTrigger.Instance> listener) {
            this.listeners.remove(listener);
        }

        public void run(BlockState blockState, BlockPos blockPos, ServerWorld serverWorld, ItemStack itemStack) {
            List<CriterionTrigger.Listener<PlacedBlockTrigger.Instance>> list = null;

            for (CriterionTrigger.Listener<PlacedBlockTrigger.Instance> listener : this.listeners) {
                if (listener.getTrigger().run(blockState, blockPos, serverWorld, itemStack)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener);
                }
            }

            if (list != null) {
                for (CriterionTrigger.Listener<PlacedBlockTrigger.Instance> listener2 : list) {
                    listener2.run(this.player);
                }
            }
        }
    }
}

