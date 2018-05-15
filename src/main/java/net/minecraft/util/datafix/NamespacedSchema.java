package net.minecraft.util.datafix;

import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_9475358;

public class NamespacedSchema extends C_2367458 {
    public NamespacedSchema(int i, C_2367458 c_2367458) {
        super(i, c_2367458);
    }

    @Override
    public C_9475358<?> m_6278252(C_3580359.C_4939535 c_4939535, String string) {
        return super.m_6278252(c_4939535, m_3583339(string));
    }
}

