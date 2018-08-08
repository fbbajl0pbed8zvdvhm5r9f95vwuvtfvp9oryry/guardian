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
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.Property;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.Utils;
import net.minecraft.util.registry.Registry;

public class EnterBlockTrigger implements CriterionTrigger<EnterBlockTrigger.Instance> {
    private static final Identifier ID = new Identifier("enter_block");
    private final Map<PlayerAdvancements, EnterBlockTrigger.PlayerListeners> players = Maps.newHashMap();

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<EnterBlockTrigger.Instance> listener) {
        EnterBlockTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
        if (playerListeners == null) {
            playerListeners = new EnterBlockTrigger.PlayerListeners(playerAdvancements);
            this.players.put(playerAdvancements, playerListeners);
        }

        playerListeners.add(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<EnterBlockTrigger.Instance> listener) {
        EnterBlockTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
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

    public EnterBlockTrigger.Instance deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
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

        return new EnterBlockTrigger.Instance(block, map);
    }

    public void run(ServerPlayerEntity serverPlayerEntity, BlockState blockState) {
        EnterBlockTrigger.PlayerListeners playerListeners = this.players.get(serverPlayerEntity.getAdvancements());
        if (playerListeners != null) {
            playerListeners.run(blockState);
        }
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        private final Block block;
        private final Map<Property<?>, Object> properties;

        public Instance(@Nullable Block block, @Nullable Map<Property<?>, Object> map) {
            super(EnterBlockTrigger.ID);
            this.block = block;
            this.properties = map;
        }

        public static EnterBlockTrigger.Instance enteredBlock(Block block) {
            return new EnterBlockTrigger.Instance(block, null);
        }

        @Override
        public JsonElement toJson() {
            JsonObject jsonObject = new JsonObject();
            if (this.block != null) {
                jsonObject.addProperty("block", Registry.BLOCK.getKey(this.block).toString());
                if (this.properties != null && !this.properties.isEmpty()) {
                    JsonObject jsonObject2 = new JsonObject();

                    for (Entry<Property<?>, ?> entry : this.properties.entrySet()) {
                        jsonObject2.addProperty(entry.getKey().getName(), Utils.getValueName(entry.getKey(), entry.getValue()));
                    }

                    jsonObject.add("state", jsonObject2);
                }
            }

            return jsonObject;
        }

        public boolean run(BlockState blockState) {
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

            return true;
        }
    }

    static class PlayerListeners {
        private final PlayerAdvancements player;
        private final Set<CriterionTrigger.Listener<EnterBlockTrigger.Instance>> listeners = Sets.newHashSet();

        public PlayerListeners(PlayerAdvancements playerAdvancements) {
            this.player = playerAdvancements;
        }

        public boolean isEmpty() {
            return this.listeners.isEmpty();
        }

        public void add(CriterionTrigger.Listener<EnterBlockTrigger.Instance> listener) {
            this.listeners.add(listener);
        }

        public void remove(CriterionTrigger.Listener<EnterBlockTrigger.Instance> listener) {
            this.listeners.remove(listener);
        }

        public void run(BlockState blockState) {
            List<CriterionTrigger.Listener<EnterBlockTrigger.Instance>> list = null;

            for (CriterionTrigger.Listener<EnterBlockTrigger.Instance> listener : this.listeners) {
                if (listener.getTrigger().run(blockState)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener);
                }
            }

            if (list != null) {
                for (CriterionTrigger.Listener<EnterBlockTrigger.Instance> listener2 : list) {
                    listener2.run(this.player);
                }
            }
        }
    }
}

