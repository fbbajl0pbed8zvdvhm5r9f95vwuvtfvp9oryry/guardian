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

public class C_8700495 implements LootEntityProperty {
    private final LootEntityProperty[] f_5434476;
    private final Predicate<LootContext> f_4883161;

    private C_8700495(LootEntityProperty[] lootEntityPropertys) {
        this.f_5434476 = lootEntityPropertys;
        this.f_4883161 = LootItemConditions.m_5051460(lootEntityPropertys);
    }

    public final boolean test(LootContext lootContext) {
        return this.f_4883161.test(lootContext);
    }

    @Override
    public void m_9901852(C_1059317 c_1059317, Function<Identifier, LootTable> function, Set<Identifier> set, LootContextParameterSet lootContextParameterSet) {
        LootEntityProperty.super.m_9901852(c_1059317, function, set, lootContextParameterSet);

        for (int i = 0; i < this.f_5434476.length; i++) {
            this.f_5434476[i].m_9901852(c_1059317.m_8655495(".term[" + i + "]"), function, set, lootContextParameterSet);
        }
    }

    public static C_8700495.C_3677767 m_3992811(LootEntityProperty.C_4630898... c_4630898s) {
        return new C_8700495.C_3677767(c_4630898s);
    }

    public static class C_3677767 implements LootEntityProperty.C_4630898 {
        private final List<LootEntityProperty> f_0733762 = Lists.newArrayList();

        public C_3677767(LootEntityProperty.C_4630898... c_4630898s) {
            for (LootEntityProperty.C_4630898 c_4630898 : c_4630898s) {
                this.f_0733762.add(c_4630898.build());
            }
        }

        @Override
        public C_8700495.C_3677767 m_8399160(LootEntityProperty.C_4630898 c_4630898) {
            this.f_0733762.add(c_4630898.build());
            return this;
        }

        @Override
        public LootEntityProperty build() {
            return new C_8700495(this.f_0733762.toArray(new LootEntityProperty[0]));
        }
    }

    public static class C_7180818 extends LootEntityProperty.C_8711434<C_8700495> {
        public C_7180818() {
            super(new Identifier("alternative"), C_8700495.class);
        }

        public void m_7088413(JsonObject jsonObject, C_8700495 c_8700495, JsonSerializationContext jsonSerializationContext) {
            jsonObject.add("terms", jsonSerializationContext.serialize(c_8700495.f_5434476));
        }

        public C_8700495 m_6542729(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            LootEntityProperty[] lootEntityPropertys = JsonUtils.deserialize(jsonObject, "terms", jsonDeserializationContext, LootEntityProperty[].class);
            return new C_8700495(lootEntityPropertys);
        }
    }
}

