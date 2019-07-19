package net.minecraft.advancements.critereon;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;

public class EnterBlockTrigger implements CriterionTrigger<TriggerInstance> {
    private static final ResourceLocation ID = new ResourceLocation("enter_block");
    private final Map<PlayerAdvancements, PlayerListeners> players = Maps.newHashMap();

    public ResourceLocation getId() {
        return ID;
    }

    public void addPlayerListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<TriggerInstance> listener) {
        PlayerListeners playerListeners = (PlayerListeners)this.players.get(playerAdvancements);
        if (playerListeners == null) {
            playerListeners = new PlayerListeners(playerAdvancements);
            this.players.put(playerAdvancements, playerListeners);
        }

        playerListeners.addListener(listener);
    }

    public void removePlayerListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<TriggerInstance> listener) {
        PlayerListeners playerListeners = (PlayerListeners)this.players.get(playerAdvancements);
        if (playerListeners != null) {
            playerListeners.removeListener(listener);
            if (playerListeners.isEmpty()) {
                this.players.remove(playerAdvancements);
            }
        }

    }

    public void removePlayerListeners(PlayerAdvancements playerAdvancements) {
        this.players.remove(playerAdvancements);
    }

    public TriggerInstance createInstance(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        Block block = null;
        if (jsonObject.has("block")) {
            ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(jsonObject, "block"));
            block = (Block)Registry.BLOCK.getOptional(resourceLocation).orElseThrow(() -> {
                return new JsonSyntaxException("Unknown block type '" + resourceLocation + "'");
            });
        }

        Map<Property<?>, Object> map = null;
        if (jsonObject.has("state")) {
            if (block == null) {
                throw new JsonSyntaxException("Can't define block state without a specific block type");
            }

            StateDefinition<Block, BlockState> stateDefinition = block.getStateDefinition();

            Property property;
            Optional optional;
            for(Iterator var6 = GsonHelper.getAsJsonObject(jsonObject, "state").entrySet().iterator(); var6.hasNext(); map.put(property, optional.get())) {
                Map.Entry<String, JsonElement> entry = (Map.Entry)var6.next();
                property = stateDefinition.getProperty((String)entry.getKey());
                if (property == null) {
                    throw new JsonSyntaxException("Unknown block state property '" + (String)entry.getKey() + "' for block '" + Registry.BLOCK.getKey(block) + "'");
                }

                String string = GsonHelper.convertToString((JsonElement)entry.getValue(), (String)entry.getKey());
                optional = property.getValue(string);
                if (!optional.isPresent()) {
                    throw new JsonSyntaxException("Invalid block state value '" + string + "' for property '" + (String)entry.getKey() + "' on block '" + Registry.BLOCK.getKey(block) + "'");
                }

                if (map == null) {
                    map = Maps.newHashMap();
                }
            }
        }

        return new TriggerInstance(block, map);
    }

    public void trigger(ServerPlayer serverPlayer, BlockState blockState) {
        PlayerListeners playerListeners = (PlayerListeners)this.players.get(serverPlayer.getAdvancements());
        if (playerListeners != null) {
            playerListeners.trigger(blockState);
        }

    }

    static class PlayerListeners {
        private final PlayerAdvancements player;
        private final Set<CriterionTrigger.Listener<TriggerInstance>> listeners = Sets.newHashSet();

        public PlayerListeners(PlayerAdvancements playerAdvancements) {
            this.player = playerAdvancements;
        }

        public boolean isEmpty() {
            return this.listeners.isEmpty();
        }

        public void addListener(CriterionTrigger.Listener<TriggerInstance> listener) {
            this.listeners.add(listener);
        }

        public void removeListener(CriterionTrigger.Listener<TriggerInstance> listener) {
            this.listeners.remove(listener);
        }

        public void trigger(BlockState blockState) {
            List<CriterionTrigger.Listener<TriggerInstance>> list = null;
            Iterator var3 = this.listeners.iterator();

            CriterionTrigger.Listener listener2;
            while(var3.hasNext()) {
                listener2 = (CriterionTrigger.Listener)var3.next();
                if (((TriggerInstance)listener2.getTriggerInstance()).matches(blockState)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener2);
                }
            }

            if (list != null) {
                var3 = list.iterator();

                while(var3.hasNext()) {
                    listener2 = (CriterionTrigger.Listener)var3.next();
                    listener2.run(this.player);
                }
            }

        }
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final Block block;
        private final Map<Property<?>, Object> state;

        public TriggerInstance(@Nullable Block block, @Nullable Map<Property<?>, Object> map) {
            super(EnterBlockTrigger.ID);
            this.block = block;
            this.state = map;
        }

        public static TriggerInstance entersBlock(Block block) {
            return new TriggerInstance(block, (Map)null);
        }

        public JsonElement serializeToJson() {
            JsonObject jsonObject = new JsonObject();
            if (this.block != null) {
                jsonObject.addProperty("block", Registry.BLOCK.getKey(this.block).toString());
                if (this.state != null && !this.state.isEmpty()) {
                    JsonObject jsonObject2 = new JsonObject();
                    Iterator var3 = this.state.entrySet().iterator();

                    while(var3.hasNext()) {
                        Map.Entry<Property<?>, ?> entry = (Map.Entry)var3.next();
                        jsonObject2.addProperty(((Property)entry.getKey()).getName(), Util.getPropertyName((Property)entry.getKey(), entry.getValue()));
                    }

                    jsonObject.add("state", jsonObject2);
                }
            }

            return jsonObject;
        }

        public boolean matches(BlockState blockState) {
            if (this.block != null && blockState.getBlock() != this.block) {
                return false;
            } else {
                if (this.state != null) {
                    Iterator var2 = this.state.entrySet().iterator();

                    while(var2.hasNext()) {
                        Map.Entry<Property<?>, Object> entry = (Map.Entry)var2.next();
                        if (blockState.getValue((Property)entry.getKey()) != entry.getValue()) {
                            return false;
                        }
                    }
                }

                return true;
            }
        }
    }
}

