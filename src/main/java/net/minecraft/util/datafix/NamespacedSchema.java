package net.minecraft.util.datafix;

import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_9475358;

public abstract class NamespacedSchema extends C_2367458 {
    protected NamespacedSchema(String string) {
        super(string);
    }

    @Override
    public C_9475358<?> m_6278252(C_3580359.C_4939535 c_4939535, String string) {
        return super.m_6278252(c_4939535, m_3583339(string));
    }
}

