package net.minecraft.unmapped;

import net.minecraft.world.gen.loot.entries.LootPoolEntry;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class C_80214260 extends C_87434313 {
    C_80214260(LootPoolEntry[] lootPoolEntrys, LootEntityProperty[] lootEntityPropertys) {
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
                return c_90560885s[0].m_19427846(c_90560885s[1]);
            default:
                return (lootContext, consumer) -> {
                    for (C_90560885 c_90560885 : c_90560885s) {
                        if (!c_90560885.m_25495678(lootContext, consumer)) {
                            return false;
                        }
                    }

                    return true;
                };
        }
    }
}

