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
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

public class EffectsChangedTrigger implements CriterionTrigger<EffectsChangedTrigger.Instance> {
    private static final Identifier ID = new Identifier("effects_changed");
    private final Map<PlayerAdvancements, EffectsChangedTrigger.PlayerListeners> players = Maps.newHashMap();

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<EffectsChangedTrigger.Instance> listener) {
        EffectsChangedTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
        if (playerListeners == null) {
            playerListeners = new EffectsChangedTrigger.PlayerListeners(playerAdvancements);
            this.players.put(playerAdvancements, playerListeners);
        }

        playerListeners.add(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<EffectsChangedTrigger.Instance> listener) {
        EffectsChangedTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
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

    public EffectsChangedTrigger.Instance deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        EffectsPredicate effectsPredicate = EffectsPredicate.fromJson(jsonObject.get("effects"));
        return new EffectsChangedTrigger.Instance(effectsPredicate);
    }

    public void run(ServerPlayerEntity serverPlayerEntity) {
        EffectsChangedTrigger.PlayerListeners playerListeners = this.players.get(serverPlayerEntity.getAdvancements());
        if (playerListeners != null) {
            playerListeners.run(serverPlayerEntity);
        }
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        private final EffectsPredicate effects;

        public Instance(EffectsPredicate effectsPredicate) {
            super(EffectsChangedTrigger.ID);
            this.effects = effectsPredicate;
        }

        public static EffectsChangedTrigger.Instance hasEffects(EffectsPredicate effectsPredicate) {
            return new EffectsChangedTrigger.Instance(effectsPredicate);
        }

        public boolean run(ServerPlayerEntity serverPlayerEntity) {
            return this.effects.matches(serverPlayerEntity);
        }

        @Override
        public JsonElement toJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("effects", this.effects.toJson());
            return jsonObject;
        }
    }

    static class PlayerListeners {
        private final PlayerAdvancements player;
        private final Set<CriterionTrigger.Listener<EffectsChangedTrigger.Instance>> listeners = Sets.newHashSet();

        public PlayerListeners(PlayerAdvancements playerAdvancements) {
            this.player = playerAdvancements;
        }

        public boolean isEmpty() {
            return this.listeners.isEmpty();
        }

        public void add(CriterionTrigger.Listener<EffectsChangedTrigger.Instance> listener) {
            this.listeners.add(listener);
        }

        public void remove(CriterionTrigger.Listener<EffectsChangedTrigger.Instance> listener) {
            this.listeners.remove(listener);
        }

        public void run(ServerPlayerEntity serverPlayerEntity) {
            List<CriterionTrigger.Listener<EffectsChangedTrigger.Instance>> list = null;

            for (CriterionTrigger.Listener<EffectsChangedTrigger.Instance> listener : this.listeners) {
                if (listener.getTrigger().run(serverPlayerEntity)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener);
                }
            }

            if (list != null) {
                for (CriterionTrigger.Listener<EffectsChangedTrigger.Instance> listener2 : list) {
                    listener2.run(this.player);
                }
            }
        }
    }
}

