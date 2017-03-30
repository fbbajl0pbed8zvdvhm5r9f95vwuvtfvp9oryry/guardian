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
import net.minecraft.advancement.PlayerAdvancements;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.JsonUtils;

public class RecipeUnlockedTrigger implements CriterionTrigger<RecipeUnlockedTrigger.Instance> {
    private static final Identifier ID = new Identifier("recipe_unlocked");
    private final Map<PlayerAdvancements, RecipeUnlockedTrigger.PlayerListeners> players = Maps.newHashMap();

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<RecipeUnlockedTrigger.Instance> listener) {
        RecipeUnlockedTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
        if (playerListeners == null) {
            playerListeners = new RecipeUnlockedTrigger.PlayerListeners(playerAdvancements);
            this.players.put(playerAdvancements, playerListeners);
        }

        playerListeners.add(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<RecipeUnlockedTrigger.Instance> listener) {
        RecipeUnlockedTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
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

    public RecipeUnlockedTrigger.Instance deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "recipe"));
        Recipe recipe = CraftingManager.getInstance().getRecipe(identifier);
        if (recipe == null) {
            throw new JsonSyntaxException("Unknown recipe '" + identifier + "'");
        } else {
            return new RecipeUnlockedTrigger.Instance(identifier);
        }
    }

    public void run(ServerPlayerEntity serverPlayerEntity, Identifier identifier) {
        RecipeUnlockedTrigger.PlayerListeners playerListeners = this.players.get(serverPlayerEntity.getAdvancements());
        if (playerListeners != null) {
            playerListeners.run(identifier);
        }
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        private final Identifier recipe;

        public Instance(Identifier identifier) {
            super(RecipeUnlockedTrigger.ID);
            this.recipe = identifier;
        }

        public boolean run(Identifier identifier) {
            return this.recipe.equals(identifier);
        }
    }

    static class PlayerListeners {
        private final PlayerAdvancements player;
        private final Set<CriterionTrigger.Listener<RecipeUnlockedTrigger.Instance>> listeners = Sets.newHashSet();

        public PlayerListeners(PlayerAdvancements playerAdvancements) {
            this.player = playerAdvancements;
        }

        public boolean isEmpty() {
            return this.listeners.isEmpty();
        }

        public void add(CriterionTrigger.Listener<RecipeUnlockedTrigger.Instance> listener) {
            this.listeners.add(listener);
        }

        public void remove(CriterionTrigger.Listener<RecipeUnlockedTrigger.Instance> listener) {
            this.listeners.remove(listener);
        }

        public void run(Identifier identifier) {
            List<CriterionTrigger.Listener<RecipeUnlockedTrigger.Instance>> list = null;

            for (CriterionTrigger.Listener<RecipeUnlockedTrigger.Instance> listener : this.listeners) {
                if (listener.getTrigger().run(identifier)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener);
                }
            }

            if (list != null) {
                for (CriterionTrigger.Listener<RecipeUnlockedTrigger.Instance> listener2 : list) {
                    listener2.run(this.player);
                }
            }
        }
    }
}

