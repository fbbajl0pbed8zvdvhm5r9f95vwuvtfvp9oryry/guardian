package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.resource.Identifier;
import net.minecraft.world.gen.loot.LootContextParameterSet;
import net.minecraft.world.gen.loot.LootTable;
import net.minecraft.world.gen.loot.entries.LootPoolEntry;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;
import org.apache.commons.lang3.ArrayUtils;

public class C_36232424 extends C_87434313 {
    C_36232424(LootPoolEntry[] lootPoolEntrys, LootEntityProperty[] lootEntityPropertys) {
        super(lootPoolEntrys, lootEntityPropertys);
    }

    @Override
    protected C_90560885 m_40883450(C_90560885[] c_90560885s) {
        switch (c_90560885s.length) {
            case 0:
                return f_11651989;
            case 1:
                return c_90560885s[0];
            case 2:
                return c_90560885s[0].m_87119577(c_90560885s[1]);
            default:
                return (lootContext, consumer) -> {
                    for (C_90560885 c_90560885 : c_90560885s) {
                        if (c_90560885.m_25495678(lootContext, consumer)) {
                            return true;
                        }
                    }

                    return false;
                };
        }
    }

    @Override
    public void m_45896906(
        C_16997094 c_16997094, Function<Identifier, LootTable> function, Set<Identifier> set, LootContextParameterSet lootContextParameterSet
    ) {
        super.m_45896906(c_16997094, function, set, lootContextParameterSet);

        for (int i = 0; i < this.f_09358362.length - 1; i++) {
            if (ArrayUtils.isEmpty(this.f_09358362[i].f_44727441)) {
                c_16997094.m_42554070("Unreachable entry!");
            }
        }
    }

    public static C_36232424.C_15234881 m_93312085(LootPoolEntry.C_09689338<?>... c_09689338s) {
        return new C_36232424.C_15234881(c_09689338s);
    }

    public static class C_15234881 extends LootPoolEntry.C_09689338<C_36232424.C_15234881> {
        private final List<LootPoolEntry> f_29986815 = Lists.newArrayList();

        public C_15234881(LootPoolEntry.C_09689338<?>... c_09689338s) {
            for (LootPoolEntry.C_09689338<?> c_09689338 : c_09689338s) {
                this.f_29986815.add(c_09689338.m_28485357());
            }
        }

        protected C_36232424.C_15234881 m_47267911() {
            return this;
        }

        @Override
        public C_36232424.C_15234881 m_54230100(LootPoolEntry.C_09689338<?> c_09689338) {
            this.f_29986815.add(c_09689338.m_28485357());
            return this;
        }

        @Override
        public LootPoolEntry m_28485357() {
            return new C_36232424(this.f_29986815.toArray(new LootPoolEntry[0]), this.m_38227923());
        }
    }
}

