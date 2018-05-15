package net.minecraft.unmapped;

import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtEnd;

public class C_59179484 extends C_78351241 {
    public C_59179484(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        C_50967849<?> c_50967849 = this.m_72622138().m_12844247(C_17592268.f_67382933);
        C_50967849<?> c_509678492 = this.m_25473915().m_12844247(C_17592268.f_67382933);
        return this.m_17688254("added shoulder entities to players", c_50967849, c_509678492, c_32811432 -> {
            NbtElement nbtElement = c_32811432.m_48961936(new NbtEnd());
            return c_509678492.m_85950793(nbtElement).m_43755248().orElseThrow(() -> new IllegalStateException("Could not parse new player type"));
        });
    }
}

