package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.advancement.PlayerAdvancements;
import net.minecraft.advancement.criterion.AbstractCriterionTriggerInstance;
import net.minecraft.advancement.criterion.CriterionTrigger;
import net.minecraft.advancement.criterion.EntityPredicate;
import net.minecraft.advancement.criterion.NumberPredicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

public class C_5020978 implements CriterionTrigger<C_5020978.C_8698496> {
    private static final Identifier f_0862925 = new Identifier("killed_by_crossbow");
    private final Map<PlayerAdvancements, C_5020978.C_7008954> f_5924545 = Maps.newHashMap();

    @Override
    public Identifier getId() {
        return f_0862925;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<C_5020978.C_8698496> listener) {
        C_5020978.C_7008954 c_7008954 = this.f_5924545.get(playerAdvancements);
        if (c_7008954 == null) {
            c_7008954 = new C_5020978.C_7008954(playerAdvancements);
            this.f_5924545.put(playerAdvancements, c_7008954);
        }

        c_7008954.m_9911207(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<C_5020978.C_8698496> listener) {
        C_5020978.C_7008954 c_7008954 = this.f_5924545.get(playerAdvancements);
        if (c_7008954 != null) {
            c_7008954.m_9940276(listener);
            if (c_7008954.m_6784342()) {
                this.f_5924545.remove(playerAdvancements);
            }
        }
    }

    @Override
    public void clearListeners(PlayerAdvancements playerAdvancements) {
        this.f_5924545.remove(playerAdvancements);
    }

    public C_5020978.C_8698496 deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        EntityPredicate[] entityPredicates = EntityPredicate.fromJsonArray(jsonObject.get("victims"));
        NumberPredicate.Ints ints = NumberPredicate.Ints.fromJson(jsonObject.get("unique_entity_types"));
        return new C_5020978.C_8698496(entityPredicates, ints);
    }

    public void m_0240865(ServerPlayerEntity serverPlayerEntity, Collection<Entity> collection, int i) {
        C_5020978.C_7008954 c_7008954 = this.f_5924545.get(serverPlayerEntity.getAdvancements());
        if (c_7008954 != null) {
            c_7008954.m_1161488(serverPlayerEntity, collection, i);
        }
    }

    static class C_7008954 {
        private final PlayerAdvancements f_8035167;
        private final Set<CriterionTrigger.Listener<C_5020978.C_8698496>> f_0417150 = Sets.newHashSet();

        public C_7008954(PlayerAdvancements playerAdvancements) {
            this.f_8035167 = playerAdvancements;
        }

        public boolean m_6784342() {
            return this.f_0417150.isEmpty();
        }

        public void m_9911207(CriterionTrigger.Listener<C_5020978.C_8698496> listener) {
            this.f_0417150.add(listener);
        }

        public void m_9940276(CriterionTrigger.Listener<C_5020978.C_8698496> listener) {
            this.f_0417150.remove(listener);
        }

        public void m_1161488(ServerPlayerEntity serverPlayerEntity, Collection<Entity> collection, int i) {
            List<CriterionTrigger.Listener<C_5020978.C_8698496>> list = null;

            for (CriterionTrigger.Listener<C_5020978.C_8698496> listener : this.f_0417150) {
                if (listener.getTrigger().m_2554107(serverPlayerEntity, collection, i)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener);
                }
            }

            if (list != null) {
                for (CriterionTrigger.Listener<C_5020978.C_8698496> listener2 : list) {
                    listener2.run(this.f_8035167);
                }
            }
        }
    }

    public static class C_8698496 extends AbstractCriterionTriggerInstance {
        private final EntityPredicate[] f_2002720;
        private final NumberPredicate.Ints f_6177025;

        public C_8698496(EntityPredicate[] entityPredicates, NumberPredicate.Ints ints) {
            super(C_5020978.f_0862925);
            this.f_2002720 = entityPredicates;
            this.f_6177025 = ints;
        }

        public static C_5020978.C_8698496 m_7764228(EntityPredicate.Builder... builders) {
            EntityPredicate[] entityPredicates = new EntityPredicate[builders.length];

            for (int i = 0; i < builders.length; i++) {
                EntityPredicate.Builder builder = builders[i];
                entityPredicates[i] = builder.build();
            }

            return new C_5020978.C_8698496(entityPredicates, NumberPredicate.Ints.ANY);
        }

        public static C_5020978.C_8698496 m_5734482(NumberPredicate.Ints ints) {
            EntityPredicate[] entityPredicates = new EntityPredicate[0];
            return new C_5020978.C_8698496(entityPredicates, ints);
        }

        public boolean m_2554107(ServerPlayerEntity serverPlayerEntity, Collection<Entity> collection, int i) {
            if (this.f_2002720.length > 0) {
                List<Entity> list = new ArrayList<>(collection);

                for (EntityPredicate entityPredicate : this.f_2002720) {
                    boolean bl = false;
                    Iterator<Entity> iterator = list.iterator();

                    while (iterator.hasNext()) {
                        Entity entity = iterator.next();
                        if (entityPredicate.matches(serverPlayerEntity, entity)) {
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

            if (this.f_6177025 == NumberPredicate.Ints.ANY) {
                return true;
            }

            Set<EntityType> set = new HashSet<>();

            for (Entity entity2 : collection) {
                set.add(entity2.getType());
            }

            return this.f_6177025.test(set.size()) && this.f_6177025.test(i);
        }

        @Override
        public JsonElement toJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("victims", EntityPredicate.toJsonArray(this.f_2002720));
            jsonObject.add("unique_entity_types", this.f_6177025.toJson());
            return jsonObject;
        }
    }
}

