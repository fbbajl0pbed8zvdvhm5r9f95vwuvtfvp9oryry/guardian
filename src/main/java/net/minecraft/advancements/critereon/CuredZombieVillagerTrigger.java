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
        JsonObject json, EntityPredicate.Composite entityPredicate, DeserializationContext conditionsParser
    ) {
        EntityPredicate.Composite composite = EntityPredicate.Composite.fromJson(json, "zombie", conditionsParser);
        EntityPredicate.Composite composite2 = EntityPredicate.Composite.fromJson(json, "villager", conditionsParser);
        return new CuredZombieVillagerTrigger.TriggerInstance(entityPredicate, composite, composite2);
    }

    public void trigger(ServerPlayer player, Zombie zombie, Villager villager) {
        LootContext lootContext = EntityPredicate.createContext(player, zombie);
        LootContext lootContext2 = EntityPredicate.createContext(player, villager);
        this.trigger(player, instance -> instance.matches(lootContext, lootContext2));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final EntityPredicate.Composite zombie;
        private final EntityPredicate.Composite villager;

        public TriggerInstance(EntityPredicate.Composite player, EntityPredicate.Composite zombie, EntityPredicate.Composite villager) {
            super(CuredZombieVillagerTrigger.ID, player);
            this.zombie = zombie;
            this.villager = villager;
        }

        public static CuredZombieVillagerTrigger.TriggerInstance curedZombieVillager() {
            return new CuredZombieVillagerTrigger.TriggerInstance(EntityPredicate.Composite.ANY, EntityPredicate.Composite.ANY, EntityPredicate.Composite.ANY);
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

