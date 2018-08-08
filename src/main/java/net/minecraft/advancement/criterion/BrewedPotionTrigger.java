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
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.advancement.PlayerAdvancements;
import net.minecraft.potion.Potion;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.registry.Registry;

public class BrewedPotionTrigger implements CriterionTrigger<BrewedPotionTrigger.Instance> {
    private static final Identifier ID = new Identifier("brewed_potion");
    private final Map<PlayerAdvancements, BrewedPotionTrigger.PlayerListeners> players = Maps.newHashMap();

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<BrewedPotionTrigger.Instance> listener) {
        BrewedPotionTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
        if (playerListeners == null) {
            playerListeners = new BrewedPotionTrigger.PlayerListeners(playerAdvancements);
            this.players.put(playerAdvancements, playerListeners);
        }

        playerListeners.add(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<BrewedPotionTrigger.Instance> listener) {
        BrewedPotionTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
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

    public BrewedPotionTrigger.Instance deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        Potion potion = null;
        if (jsonObject.has("potion")) {
            Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "potion"));
            if (!Registry.POTION.containsKey(identifier)) {
                throw new JsonSyntaxException("Unknown potion '" + identifier + "'");
            }

            potion = Registry.POTION.getOrDefault(identifier);
        }

        return new BrewedPotionTrigger.Instance(potion);
    }

    public void run(ServerPlayerEntity serverPlayerEntity, Potion potion) {
        BrewedPotionTrigger.PlayerListeners playerListeners = this.players.get(serverPlayerEntity.getAdvancements());
        if (playerListeners != null) {
            playerListeners.run(potion);
        }
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        private final Potion potion;

        public Instance(@Nullable Potion potion) {
            super(BrewedPotionTrigger.ID);
            this.potion = potion;
        }

        public static BrewedPotionTrigger.Instance brewedPotion() {
            return new BrewedPotionTrigger.Instance(null);
        }

        public boolean run(Potion potion) {
            return this.potion == null || this.potion == potion;
        }

        @Override
        public JsonElement toJson() {
            JsonObject jsonObject = new JsonObject();
            if (this.potion != null) {
                jsonObject.addProperty("potion", Registry.POTION.getKey(this.potion).toString());
            }

            return jsonObject;
        }
    }

    static class PlayerListeners {
        private final PlayerAdvancements player;
        private final Set<CriterionTrigger.Listener<BrewedPotionTrigger.Instance>> listeners = Sets.newHashSet();

        public PlayerListeners(PlayerAdvancements playerAdvancements) {
            this.player = playerAdvancements;
        }

        public boolean isEmpty() {
            return this.listeners.isEmpty();
        }

        public void add(CriterionTrigger.Listener<BrewedPotionTrigger.Instance> listener) {
            this.listeners.add(listener);
        }

        public void remove(CriterionTrigger.Listener<BrewedPotionTrigger.Instance> listener) {
            this.listeners.remove(listener);
        }

        public void run(Potion potion) {
            List<CriterionTrigger.Listener<BrewedPotionTrigger.Instance>> list = null;

            for (CriterionTrigger.Listener<BrewedPotionTrigger.Instance> listener : this.listeners) {
                if (listener.getTrigger().run(potion)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener);
                }
            }

            if (list != null) {
                for (CriterionTrigger.Listener<BrewedPotionTrigger.Instance> listener2 : list) {
                    listener2.run(this.player);
                }
            }
        }
    }
}

