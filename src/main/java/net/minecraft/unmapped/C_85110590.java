package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameterSet;
import net.minecraft.world.gen.loot.LootTable;
import net.minecraft.world.gen.loot.conditions.LootItemConditions;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class C_85110590 implements LootEntityProperty {
    private final LootEntityProperty[] f_91479450;
    private final Predicate<LootContext> f_86237798;

    private C_85110590(LootEntityProperty[] lootEntityPropertys) {
        this.f_91479450 = lootEntityPropertys;
        this.f_86237798 = LootItemConditions.m_92398274(lootEntityPropertys);
    }

    public final boolean test(LootContext lootContext) {
        return this.f_86237798.test(lootContext);
    }

    @Override
    public void m_97027421(
        C_16997094 c_16997094, Function<Identifier, LootTable> function, Set<Identifier> set, LootContextParameterSet lootContextParameterSet
    ) {
        LootEntityProperty.super.m_97027421(c_16997094, function, set, lootContextParameterSet);

        for (int i = 0; i < this.f_91479450.length; i++) {
            this.f_91479450[i].m_97027421(c_16997094.m_45572165(".term[" + i + "]"), function, set, lootContextParameterSet);
        }
    }

    public static C_85110590.C_56911819 m_34747656(LootEntityProperty.C_99902508... c_99902508s) {
        return new C_85110590.C_56911819(c_99902508s);
    }

    public static class C_55849954 extends LootEntityProperty.C_76358819<C_85110590> {
        public C_55849954() {
            super(new Identifier("alternative"), C_85110590.class);
        }

        public void m_01152181(JsonObject jsonObject, C_85110590 c_85110590, JsonSerializationContext jsonSerializationContext) {
            jsonObject.add("terms", jsonSerializationContext.serialize(c_85110590.f_91479450));
        }

        public C_85110590 m_99683765(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            LootEntityProperty[] lootEntityPropertys = JsonUtils.deserialize(jsonObject, "terms", jsonDeserializationContext, LootEntityProperty[].class);
            return new C_85110590(lootEntityPropertys);
        }
    }

    public static class C_56911819 implements LootEntityProperty.C_99902508 {
        private final List<LootEntityProperty> f_04160030 = Lists.newArrayList();

        public C_56911819(LootEntityProperty.C_99902508... c_99902508s) {
            for (LootEntityProperty.C_99902508 c_99902508 : c_99902508s) {
                this.f_04160030.add(c_99902508.m_77536444());
            }
        }

        @Override
        public C_85110590.C_56911819 m_48750296(LootEntityProperty.C_99902508 c_99902508) {
            this.f_04160030.add(c_99902508.m_77536444());
            return this;
        }

        @Override
        public LootEntityProperty m_77536444() {
            return new C_85110590(this.f_04160030.toArray(new LootEntityProperty[0]));
        }
    }
}

