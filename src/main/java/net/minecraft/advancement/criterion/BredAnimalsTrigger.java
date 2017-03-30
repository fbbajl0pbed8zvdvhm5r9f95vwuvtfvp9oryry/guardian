package net.minecraft.advancement.criterion;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.advancement.PlayerAdvancements;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.JsonUtils;

public class BredAnimalsTrigger implements CriterionTrigger<BredAnimalsTrigger.Instance> {
    private static final Identifier ID = new Identifier("bred_animals");
    private final Map<PlayerAdvancements, BredAnimalsTrigger.PlayerListeners> players = Maps.newHashMap();

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<BredAnimalsTrigger.Instance> listener) {
        BredAnimalsTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
        if (playerListeners == null) {
            playerListeners = new BredAnimalsTrigger.PlayerListeners(playerAdvancements);
            this.players.put(playerAdvancements, playerListeners);
        }

        playerListeners.add(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<BredAnimalsTrigger.Instance> listener) {
        BredAnimalsTrigger.PlayerListeners playerListeners = this.players.get(playerAdvancements);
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

    public BredAnimalsTrigger.Instance deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        JsonArray jsonArray = JsonUtils.getJsonArrayOrDefault(jsonObject, "parents", new JsonArray());
        EntityPredicate[] entityPredicates = new EntityPredicate[jsonArray.size()];

        for (int i = 0; i < entityPredicates.length; i++) {
            entityPredicates[i] = EntityPredicate.fromJson(jsonArray.get(i));
        }

        EntityPredicate entityPredicate = EntityPredicate.fromJson(jsonObject.get("child"));
        return new BredAnimalsTrigger.Instance(entityPredicates, entityPredicate);
    }

    public void run(ServerPlayerEntity serverPlayerEntity, AnimalEntity animalEntity, AnimalEntity animalEntity2, PassiveEntity passiveEntity) {
        BredAnimalsTrigger.PlayerListeners playerListeners = this.players.get(serverPlayerEntity.getAdvancements());
        if (playerListeners != null) {
            playerListeners.run(animalEntity, animalEntity2, passiveEntity);
        }
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        private final EntityPredicate[] f_14846495;
        private final EntityPredicate child;

        public Instance(EntityPredicate[] entityPredicates, EntityPredicate entityPredicate) {
            super(BredAnimalsTrigger.ID);
            this.f_14846495 = entityPredicates;
            this.child = entityPredicate;
        }

        public boolean run(AnimalEntity animalEntity, AnimalEntity animalEntity2, PassiveEntity passiveEntity) {
            for (EntityPredicate entityPredicate : this.f_14846495) {
                if (!entityPredicate.matches(animalEntity) && !entityPredicate.matches(animalEntity2)) {
                    return false;
                }
            }

            return this.child.matches(passiveEntity);
        }
    }

    static class PlayerListeners {
        private final PlayerAdvancements player;
        private final Set<CriterionTrigger.Listener<BredAnimalsTrigger.Instance>> listeners = Sets.newHashSet();

        public PlayerListeners(PlayerAdvancements playerAdvancements) {
            this.player = playerAdvancements;
        }

        public boolean isEmpty() {
            return this.listeners.isEmpty();
        }

        public void add(CriterionTrigger.Listener<BredAnimalsTrigger.Instance> listener) {
            this.listeners.add(listener);
        }

        public void remove(CriterionTrigger.Listener<BredAnimalsTrigger.Instance> listener) {
            this.listeners.remove(listener);
        }

        public void run(AnimalEntity animalEntity, AnimalEntity animalEntity2, PassiveEntity passiveEntity) {
            List<CriterionTrigger.Listener<BredAnimalsTrigger.Instance>> list = null;

            for (CriterionTrigger.Listener<BredAnimalsTrigger.Instance> listener : this.listeners) {
                if (listener.getTrigger().run(animalEntity, animalEntity2, passiveEntity)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener);
                }
            }

            if (list != null) {
                for (CriterionTrigger.Listener<BredAnimalsTrigger.Instance> listener2 : list) {
                    listener2.run(this.player);
                }
            }
        }
    }
}

