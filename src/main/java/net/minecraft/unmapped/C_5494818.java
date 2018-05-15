package net.minecraft.unmapped;

import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtEnd;

public class C_5494818 extends C_2182729 {
    public C_5494818(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_6724949().m_2073957(C_3580359.f_4002796);
        C_9475358<?> c_94753582 = this.m_5723448().m_2073957(C_3580359.f_4002796);
        return this.m_0921830("added shoulder entities to players", c_9475358, c_94753582, c_2062529 -> {
            NbtElement nbtElement = c_2062529.m_0909115(new NbtEnd());
            return c_94753582.m_9921340(nbtElement).m_2074969().orElseThrow(() -> new IllegalStateException("Could not parse new player type"));
        });
    }
}

