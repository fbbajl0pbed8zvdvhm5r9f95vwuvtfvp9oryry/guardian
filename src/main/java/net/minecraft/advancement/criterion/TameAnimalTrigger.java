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
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

public class TameAnimalTrigger implements CriterionTrigger<TameAnimalTrigger.Instance> {
    private static final Identifier ID = new Identifier("tame_animal");
    private final Map<PlayerAdvancements, TameAnimalTrigger.PlayerListeners> players = Maps.newHashMap();

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<TameAnimalTrigger.Instance> listener) {
        TameAnimalTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
        if (playerListeners == null) {
            playerListeners = new TameAnimalTrigger.PlayerListeners(playerAdvancements);
            this.players.put(playerAdvancements, playerListeners);
        }

        playerListeners.add(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<TameAnimalTrigger.Instance> listener) {
        TameAnimalTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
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

    public TameAnimalTrigger.Instance deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        EntityPredicate entityPredicate = EntityPredicate.fromJson(jsonObject.get("entity"));
        return new TameAnimalTrigger.Instance(entityPredicate);
    }

    public void run(ServerPlayerEntity serverPlayerEntity, AnimalEntity animalEntity) {
        TameAnimalTrigger.PlayerListeners playerListeners = this.players.get(serverPlayerEntity.getAdvancements());
        if (playerListeners != null) {
            playerListeners.run(serverPlayerEntity, animalEntity);
        }
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        private final EntityPredicate animal;

        public Instance(EntityPredicate entityPredicate) {
            super(TameAnimalTrigger.ID);
            this.animal = entityPredicate;
        }

        public static TameAnimalTrigger.Instance tamedAnimal() {
            return new TameAnimalTrigger.Instance(EntityPredicate.ANY);
        }

        public static TameAnimalTrigger.Instance m_94731470(EntityPredicate entityPredicate) {
            return new TameAnimalTrigger.Instance(entityPredicate);
        }

        public boolean run(ServerPlayerEntity serverPlayerEntity, AnimalEntity animalEntity) {
            return this.animal.matches(serverPlayerEntity, animalEntity);
        }

        @Override
        public JsonElement toJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("entity", this.animal.toJson());
            return jsonObject;
        }
    }

    static class PlayerListeners {
        private final PlayerAdvancements player;
        private final Set<CriterionTrigger.Listener<TameAnimalTrigger.Instance>> listeners = Sets.newHashSet();

        public PlayerListeners(PlayerAdvancements playerAdvancements) {
            this.player = playerAdvancements;
        }

        public boolean isEmpty() {
            return this.listeners.isEmpty();
        }

        public void add(CriterionTrigger.Listener<TameAnimalTrigger.Instance> listener) {
            this.listeners.add(listener);
        }

        public void remove(CriterionTrigger.Listener<TameAnimalTrigger.Instance> listener) {
            this.listeners.remove(listener);
        }

        public void run(ServerPlayerEntity serverPlayerEntity, AnimalEntity animalEntity) {
            List<CriterionTrigger.Listener<TameAnimalTrigger.Instance>> list = null;

            for (CriterionTrigger.Listener<TameAnimalTrigger.Instance> listener : this.listeners) {
                if (listener.getTrigger().run(serverPlayerEntity, animalEntity)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener);
                }
            }

            if (list != null) {
                for (CriterionTrigger.Listener<TameAnimalTrigger.Instance> listener2 : list) {
                    listener2.run(this.player);
                }
            }
        }
    }
}

