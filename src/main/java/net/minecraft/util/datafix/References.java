package net.minecraft.util.datafix;

import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_4932706;
import net.minecraft.unmapped.C_9475358;

public enum References implements C_3580359.C_4939535, Schema {
    LEVEL("level"),
    PLAYER("player"),
    CHUNK("chunk"),
    BLOCK_ENTITY("block_entity"),
    ENTITY("entity"),
    f_0969557("item_stack"),
    f_7743046("hotbar"),
    OPTIONS("options"),
    STRUCTURE("structure"),
    f_0671132("block_state"),
    f_9812555("block_name"),
    f_3309528("stats"),
    f_7725569("saved_data"),
    f_8721246("untagged_spawner");

    private final String f_5816976;

    References(String string) {
        this.f_5816976 = string;
    }

    @Override
    public C_9475358<?> m_5800113(int i) {
        return DataFixes.m_8155768(i * 10).m_2073957(this);
    }

    @Override
    public C_4932706 m_5264018(C_2367458 c_2367458) {
        return c_2367458.m_3288887(this.f_5816976);
    }

    @Override
    public String typeName() {
        return this.f_5816976;
    }
}

