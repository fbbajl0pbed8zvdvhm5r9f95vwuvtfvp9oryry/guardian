package net.minecraft.util.datafix.fixes;

import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_4742812;
import net.minecraft.unmapped.C_6383824;

public class StringUuidFix extends C_2182729 {
    public StringUuidFix(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_4742812<NbtCompound> c_4742812 = C_3580359.m_3300846().m_5629522();
        return this.m_2540837(
            "EntityStringUuidFix",
            this.m_6724949().m_2073957(C_3580359.f_1648932),
            c_2062529 -> c_2062529.m_5404462(c_4742812, C_3580359.m_3300846(), nbtCompound -> {
                if (nbtCompound.contains("UUID", 8)) {
                    nbtCompound.putUuid("UUID", UUID.fromString(nbtCompound.getString("UUID")));
                }

                return nbtCompound;
            }, false)
        );
    }
}

