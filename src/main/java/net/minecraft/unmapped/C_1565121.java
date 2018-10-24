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

public class C_1565121 extends C_1033325 {
    C_1565121(LootPoolEntry[] lootPoolEntrys, LootEntityProperty[] lootEntityPropertys) {
        super(lootPoolEntrys, lootEntityPropertys);
    }

    @Override
    protected C_4108241 m_1011385(C_4108241[] c_4108241s) {
        switch (c_4108241s.length) {
            case 0:
                return ALWAYS_FALSE;
            case 1:
                return c_4108241s[0];
            case 2:
                return c_4108241s[0].m_6936951(c_4108241s[1]);
            default:
                return (lootContext, consumer) -> {
                    for (C_4108241 c_4108241 : c_4108241s) {
                        if (c_4108241.expand(lootContext, consumer)) {
                            return true;
                        }
                    }

                    return false;
                };
        }
    }

    @Override
    public void m_3932842(C_1059317 c_1059317, Function<Identifier, LootTable> function, Set<Identifier> set, LootContextParameterSet lootContextParameterSet) {
        super.m_3932842(c_1059317, function, set, lootContextParameterSet);

        for (int i = 0; i < this.f_1308199.length - 1; i++) {
            if (ArrayUtils.isEmpty(this.f_1308199[i].f_8061209)) {
                c_1059317.m_8785516("Unreachable entry!");
            }
        }
    }

    public static C_1565121.C_1411505 m_9583768(LootPoolEntry.C_6897528<?>... c_6897528s) {
        return new C_1565121.C_1411505(c_6897528s);
    }

    public static class C_1411505 extends LootPoolEntry.C_6897528<C_1565121.C_1411505> {
        private final List<LootPoolEntry> f_0884205 = Lists.newArrayList();

        public C_1411505(LootPoolEntry.C_6897528<?>... c_6897528s) {
            for (LootPoolEntry.C_6897528<?> c_6897528 : c_6897528s) {
                this.f_0884205.add(c_6897528.m_7349783());
            }
        }

        protected C_1565121.C_1411505 m_3803876() {
            return this;
        }

        @Override
        public C_1565121.C_1411505 m_9377052(LootPoolEntry.C_6897528<?> c_6897528) {
            this.f_0884205.add(c_6897528.m_7349783());
            return this;
        }

        @Override
        public LootPoolEntry m_7349783() {
            return new C_1565121(this.f_0884205.toArray(new LootPoolEntry[0]), this.m_6452808());
        }
    }
}

