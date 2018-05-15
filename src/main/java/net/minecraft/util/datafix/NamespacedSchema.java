package net.minecraft.util.datafix;

import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_50967849;

public class NamespacedSchema extends C_16776919 {
    public NamespacedSchema(int i, C_16776919 c_16776919) {
        super(i, c_16776919);
    }

    @Override
    public C_50967849<?> m_93744930(C_17592268.C_73437414 c_73437414, String string) {
        return super.m_93744930(c_73437414, m_37335615(string));
    }
}

