package net.minecraft.unmapped;

import net.minecraft.world.gen.loot.entries.LootPoolEntry;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class C_2196367 extends C_1033325 {
    C_2196367(LootPoolEntry[] lootPoolEntrys, LootEntityProperty[] lootEntityPropertys) {
        super(lootPoolEntrys, lootEntityPropertys);
    }

    @Override
    protected C_4108241 m_1011385(C_4108241[] c_4108241s) {
        switch (c_4108241s.length) {
            case 0:
                return f_7108876;
            case 1:
                return c_4108241s[0];
            case 2:
                return c_4108241s[0].m_8928835(c_4108241s[1]);
            default:
                return (lootContext, consumer) -> {
                    for (C_4108241 c_4108241 : c_4108241s) {
                        if (!c_4108241.expand(lootContext, consumer)) {
                            return false;
                        }
                    }

                    return true;
                };
        }
    }
}

