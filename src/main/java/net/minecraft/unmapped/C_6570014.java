package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.resource.Identifier;

public class C_6570014 {
    private final Map<Identifier, C_6553606> f_7492533 = Maps.newHashMap();

    public C_6570014() {
        this.m_6346789(C_6553606.f_1431785);
    }

    public void m_6346789(C_6553606 c_6553606) {
        this.f_7492533.put(c_6553606.m_1753174(), c_6553606);
    }

    public C_6553606 m_4360110(Identifier identifier) {
        C_6553606 c_6553606 = this.f_7492533.get(identifier);
        return c_6553606 != null ? c_6553606 : C_6553606.f_1431785;
    }
}

