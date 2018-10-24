package net.minecraft.unmapped;

import net.minecraft.world.gen.loot.entries.LootPoolEntry;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class C_20818361 extends C_87434313 {
    C_20818361(LootPoolEntry[] lootPoolEntrys, LootEntityProperty[] lootEntityPropertys) {
        super(lootPoolEntrys, lootEntityPropertys);
    }

    @Override
    protected C_90560885 m_40883450(C_90560885[] c_90560885s) {
        switch (c_90560885s.length) {
            case 0:
                return f_56256204;
            case 1:
                return c_90560885s[0];
            case 2:
                C_90560885 c_90560885 = c_90560885s[0];
                C_90560885 c_905608852 = c_90560885s[1];
                return (lootContext, consumer) -> {
                    c_90560885.m_25495678(lootContext, consumer);
                    c_905608852.m_25495678(lootContext, consumer);
                    return true;
                };
            default:
                return (lootContext, consumer) -> {
                    for (C_90560885 c_90560885x : c_90560885s) {
                        c_90560885x.m_25495678(lootContext, consumer);
                    }

                    return true;
                };
        }
    }
}

