package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.storage.loot.LootContext;

public class CuredZombieVillagerTrigger extends SimpleCriterionTrigger<CuredZombieVillagerTrigger.TriggerInstance> {
    static final ResourceLocation ID = new ResourceLocation("cured_zombie_villager");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    public CuredZombieVillagerTrigger.TriggerInstance createInstance(
        JsonObject json, ContextAwarePredicate predicate, DeserializationContext deserializationContext
    ) {
        ContextAwarePredicate contextAwarePredicate = EntityPredicate.fromJson(json, "zombie", deserializationContext);
        ContextAwarePredicate contextAwarePredicate2 = EntityPredicate.fromJson(json, "villager", deserializationContext);
        return new CuredZombieVillagerTrigger.TriggerInstance(predicate, contextAwarePredicate, contextAwarePredicate2);
    }

    public void trigger(ServerPlayer player, Zombie zombie, Villager villager) {
        LootContext lootContext = EntityPredicate.createContext(player, zombie);
        LootContext lootContext2 = EntityPredicate.createContext(player, villager);
        this.trigger(player, instance -> instance.matches(lootContext, lootContext2));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final ContextAwarePredicate zombie;
        private final ContextAwarePredicate villager;

        public TriggerInstance(ContextAwarePredicate player, ContextAwarePredicate zombie, ContextAwarePredicate villager) {
            super(CuredZombieVillagerTrigger.ID, player);
            this.zombie = zombie;
            this.villager = villager;
        }

        public static CuredZombieVillagerTrigger.TriggerInstance curedZombieVillager() {
            return new CuredZombieVillagerTrigger.TriggerInstance(ContextAwarePredicate.ANY, ContextAwarePredicate.ANY, ContextAwarePredicate.ANY);
        }

        public boolean matches(LootContext zombie, LootContext villager) {
            return !this.zombie.matches(zombie) ? false : this.villager.matches(villager);
        }

        @Override
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject jsonObject = super.serializeToJson(conditions);
            jsonObject.add("zombie", this.zombie.toJson(conditions));
            jsonObject.add("villager", this.villager.toJson(conditions));
            return jsonObject;
        }
    }
}

