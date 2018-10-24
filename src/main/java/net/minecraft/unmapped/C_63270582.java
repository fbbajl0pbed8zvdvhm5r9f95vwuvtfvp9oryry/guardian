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

public class C_63270582 implements CriterionTrigger<C_63270582.C_07911462> {
    private static final Identifier f_84791085 = new Identifier("killed_by_crossbow");
    private final Map<PlayerAdvancements, C_63270582.C_87784621> f_45972547 = Maps.newHashMap();

    @Override
    public Identifier getId() {
        return f_84791085;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<C_63270582.C_07911462> listener) {
        C_63270582.C_87784621 c_87784621 = this.f_45972547.get(playerAdvancements);
        if (c_87784621 == null) {
            c_87784621 = new C_63270582.C_87784621(playerAdvancements);
            this.f_45972547.put(playerAdvancements, c_87784621);
        }

        c_87784621.m_52095595(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<C_63270582.C_07911462> listener) {
        C_63270582.C_87784621 c_87784621 = this.f_45972547.get(playerAdvancements);
        if (c_87784621 != null) {
            c_87784621.m_04749831(listener);
            if (c_87784621.m_84096246()) {
                this.f_45972547.remove(playerAdvancements);
            }
        }
    }

    @Override
    public void clearListeners(PlayerAdvancements playerAdvancements) {
        this.f_45972547.remove(playerAdvancements);
    }

    public C_63270582.C_07911462 m_19106305(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        EntityPredicate[] entityPredicates = EntityPredicate.fromJsonArray(jsonObject.get("victims"));
        NumberPredicate.Ints ints = NumberPredicate.Ints.fromJson(jsonObject.get("unique_entity_types"));
        return new C_63270582.C_07911462(entityPredicates, ints);
    }

    public void m_02102013(ServerPlayerEntity serverPlayerEntity, Collection<Entity> collection, int i) {
        C_63270582.C_87784621 c_87784621 = this.f_45972547.get(serverPlayerEntity.getAdvancements());
        if (c_87784621 != null) {
            c_87784621.m_38900315(serverPlayerEntity, collection, i);
        }
    }

    public static class C_07911462 extends AbstractCriterionTriggerInstance {
        private final EntityPredicate[] f_72474689;
        private final NumberPredicate.Ints f_73853634;

        public C_07911462(EntityPredicate[] entityPredicates, NumberPredicate.Ints ints) {
            super(C_63270582.f_84791085);
            this.f_72474689 = entityPredicates;
            this.f_73853634 = ints;
        }

        public static C_63270582.C_07911462 m_57482179(EntityPredicate.Builder... builders) {
            EntityPredicate[] entityPredicates = new EntityPredicate[builders.length];

            for (int i = 0; i < builders.length; i++) {
                EntityPredicate.Builder builder = builders[i];
                entityPredicates[i] = builder.build();
            }

            return new C_63270582.C_07911462(entityPredicates, NumberPredicate.Ints.ANY);
        }

        public static C_63270582.C_07911462 m_95969029(NumberPredicate.Ints ints) {
            EntityPredicate[] entityPredicates = new EntityPredicate[0];
            return new C_63270582.C_07911462(entityPredicates, ints);
        }

        public boolean m_33134868(ServerPlayerEntity serverPlayerEntity, Collection<Entity> collection, int i) {
            if (this.f_72474689.length > 0) {
                List<Entity> list = new ArrayList<>(collection);

                for (EntityPredicate entityPredicate : this.f_72474689) {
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

            if (this.f_73853634 == NumberPredicate.Ints.ANY) {
                return true;
            }

            Set<EntityType> set = new HashSet<>();

            for (Entity entity2 : collection) {
                set.add(entity2.getType());
            }

            return this.f_73853634.test(set.size()) && this.f_73853634.test(i);
        }

        @Override
        public JsonElement toJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("victims", EntityPredicate.toJsonArray(this.f_72474689));
            jsonObject.add("unique_entity_types", this.f_73853634.toJson());
            return jsonObject;
        }
    }

    static class C_87784621 {
        private final PlayerAdvancements f_76411653;
        private final Set<CriterionTrigger.Listener<C_63270582.C_07911462>> f_45937975 = Sets.newHashSet();

        public C_87784621(PlayerAdvancements playerAdvancements) {
            this.f_76411653 = playerAdvancements;
        }

        public boolean m_84096246() {
            return this.f_45937975.isEmpty();
        }

        public void m_52095595(CriterionTrigger.Listener<C_63270582.C_07911462> listener) {
            this.f_45937975.add(listener);
        }

        public void m_04749831(CriterionTrigger.Listener<C_63270582.C_07911462> listener) {
            this.f_45937975.remove(listener);
        }

        public void m_38900315(ServerPlayerEntity serverPlayerEntity, Collection<Entity> collection, int i) {
            List<CriterionTrigger.Listener<C_63270582.C_07911462>> list = null;

            for (CriterionTrigger.Listener<C_63270582.C_07911462> listener : this.f_45937975) {
                if (listener.getTrigger().m_33134868(serverPlayerEntity, collection, i)) {
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(listener);
                }
            }

            if (list != null) {
                for (CriterionTrigger.Listener<C_63270582.C_07911462> listener2 : list) {
                    listener2.run(this.f_76411653);
                }
            }
        }
    }
}

