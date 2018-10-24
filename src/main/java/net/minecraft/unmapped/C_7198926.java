package net.minecraft.unmapped;

import net.minecraft.world.gen.loot.entries.LootPoolEntry;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class C_7198926 extends C_1033325 {
    C_7198926(LootPoolEntry[] lootPoolEntrys, LootEntityProperty[] lootEntityPropertys) {
        super(lootPoolEntrys, lootEntityPropertys);
    }

    @Override
    protected C_4108241 m_1011385(C_4108241[] c_4108241s) {
        switch (c_4108241s.length) {
            case 0:
                return ALWAYS_TRUE;
            case 1:
                return c_4108241s[0];
            case 2:
                C_4108241 c_4108241 = c_4108241s[0];
                C_4108241 c_41082412 = c_4108241s[1];
                return (lootContext, consumer) -> {
                    c_4108241.expand(lootContext, consumer);
                    c_41082412.expand(lootContext, consumer);
                    return true;
                };
            default:
                return (lootContext, consumer) -> {
                    for (C_4108241 c_4108241x : c_4108241s) {
                        c_4108241x.expand(lootContext, consumer);
                    }

                    return true;
                };
        }
    }
}

