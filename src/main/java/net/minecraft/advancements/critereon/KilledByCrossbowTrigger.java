package net.minecraft.advancements.critereon;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.google.gson.JsonObject;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.storage.loot.LootContext;

public class KilledByCrossbowTrigger extends SimpleCriterionTrigger<KilledByCrossbowTrigger.TriggerInstance> {
    private static final ResourceLocation ID = new ResourceLocation("killed_by_crossbow");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    public KilledByCrossbowTrigger.TriggerInstance createInstance(
        JsonObject json, EntityPredicate.Composite entityPredicate, DeserializationContext conditionsParser
    ) {
        EntityPredicate.Composite[] composites = EntityPredicate.Composite.fromJsonArray(json, "victims", conditionsParser);
        MinMaxBounds.Ints ints = MinMaxBounds.Ints.fromJson(json.get("unique_entity_types"));
        return new KilledByCrossbowTrigger.TriggerInstance(entityPredicate, composites, ints);
    }

    public void trigger(ServerPlayer player, Collection<Entity> entities) {
        List<LootContext> list = Lists.newArrayList();
        Set<EntityType<?>> set = Sets.newHashSet();

        for (Entity entity : entities) {
            set.add(entity.getType());
            list.add(EntityPredicate.createContext(player, entity));
        }

        this.trigger(player, triggerInstance -> triggerInstance.matches(list, set.size()));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final EntityPredicate.Composite[] victims;
        private final MinMaxBounds.Ints uniqueEntityTypes;

        public TriggerInstance(EntityPredicate.Composite composite, EntityPredicate.Composite[] composites, MinMaxBounds.Ints ints) {
            super(KilledByCrossbowTrigger.ID, composite);
            this.victims = composites;
            this.uniqueEntityTypes = ints;
        }

        public static KilledByCrossbowTrigger.TriggerInstance crossbowKilled(EntityPredicate.Builder... builders) {
            EntityPredicate.Composite[] composites = new EntityPredicate.Composite[builders.length];

            for (int i = 0; i < builders.length; i++) {
                EntityPredicate.Builder builder = builders[i];
                composites[i] = EntityPredicate.Composite.wrap(builder.build());
            }

            return new KilledByCrossbowTrigger.TriggerInstance(EntityPredicate.Composite.ANY, composites, MinMaxBounds.Ints.ANY);
        }

        public static KilledByCrossbowTrigger.TriggerInstance crossbowKilled(MinMaxBounds.Ints bounds) {
            EntityPredicate.Composite[] composites = new EntityPredicate.Composite[0];
            return new KilledByCrossbowTrigger.TriggerInstance(EntityPredicate.Composite.ANY, composites, bounds);
        }

        public boolean matches(Collection<LootContext> contexts, int bounds) {
            if (this.victims.length > 0) {
                List<LootContext> list = Lists.newArrayList(contexts);

                for (EntityPredicate.Composite composite : this.victims) {
                    boolean bl = false;
                    Iterator<LootContext> iterator = list.iterator();

                    while (iterator.hasNext()) {
                        LootContext lootContext = iterator.next();
                        if (composite.matches(lootContext)) {
                            iterator.remove();
                            bl = true;
                            break;
                        }
                    }

                    if (!bl) {
                        return false;
                    }
                }
            }

            return this.uniqueEntityTypes.matches(bounds);
        }

        @Override
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject jsonObject = super.serializeToJson(conditions);
            jsonObject.add("victims", EntityPredicate.Composite.toJson(this.victims, conditions));
            jsonObject.add("unique_entity_types", this.uniqueEntityTypes.serializeToJson());
            return jsonObject;
        }
    }
}

