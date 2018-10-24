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
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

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
        EntityPredicate entityPredicate = EntityPredicate.fromJson(jsonObject.get("parent"));
        EntityPredicate entityPredicate2 = EntityPredicate.fromJson(jsonObject.get("partner"));
        EntityPredicate entityPredicate3 = EntityPredicate.fromJson(jsonObject.get("child"));
        return new BredAnimalsTrigger.Instance(entityPredicate, entityPredicate2, entityPredicate3);
    }

    public void run(
        ServerPlayerEntity serverPlayerEntity, AnimalEntity animalEntity, @Nullable AnimalEntity animalEntity2, @Nullable PassiveEntity passiveEntity
    ) {
        BredAnimalsTrigger.PlayerListeners playerListeners = this.players.get(serverPlayerEntity.getAdvancements());
        if (playerListeners != null) {
            playerListeners.run(serverPlayerEntity, animalEntity, animalEntity2, passiveEntity);
        }
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        private final EntityPredicate parent;
        private final EntityPredicate partner;
        private final EntityPredicate child;

        public Instance(EntityPredicate entityPredicate, EntityPredicate entityPredicate2, EntityPredicate entityPredicate3) {
            super(BredAnimalsTrigger.ID);
            this.parent = entityPredicate;
            this.partner = entityPredicate2;
            this.child = entityPredicate3;
        }

        public static BredAnimalsTrigger.Instance bredAnimals() {
            return new BredAnimalsTrigger.Instance(EntityPredicate.ANY, EntityPredicate.ANY, EntityPredicate.ANY);
        }

        public static BredAnimalsTrigger.Instance bredAnimals(EntityPredicate.Builder builder) {
            return new BredAnimalsTrigger.Instance(builder.build(), EntityPredicate.ANY, EntityPredicate.ANY);
        }

        public boolean run(
            ServerPlayerEntity serverPlayerEntity, AnimalEntity animalEntity, @Nullable AnimalEntity animalEntity2, @Nullable PassiveEntity passiveEntity
        ) {
            return !this.child.matches(serverPlayerEntity, passiveEntity)
                ? false
                : this.parent.matches(serverPlayerEntity, animalEntity) && this.partner.matches(serverPlayerEntity, animalEntity2)
                    || this.parent.matches(serverPlayerEntity, animalEntity2) && this.partner.matches(serverPlayerEntity, animalEntity);
        }

        @Override
        public JsonElement toJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("parent", this.parent.toJson());
            jsonObject.add("partner", this.partner.toJson());
            jsonObject.add("child", this.child.toJson());
            return jsonObject;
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

        public void run(
            ServerPlayerEntity serverPlayerEntity, AnimalEntity animalEntity, @Nullable AnimalEntity animalEntity2, @Nullable PassiveEntity passiveEntity
        ) {
            List<CriterionTrigger.Listener<BredAnimalsTrigger.Instance>> list = null;

            for (CriterionTrigger.Listener<BredAnimalsTrigger.Instance> listener : this.listeners) {
                if (listener.getTrigger().run(serverPlayerEntity, animalEntity, animalEntity2, passiveEntity)) {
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

