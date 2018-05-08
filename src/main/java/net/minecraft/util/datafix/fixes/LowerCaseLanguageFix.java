package net.minecraft.util.datafix.fixes;

import java.util.Locale;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_4742812;
import net.minecraft.unmapped.C_6383824;

public class LowerCaseLanguageFix extends C_2182729 {
    public LowerCaseLanguageFix(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_4742812<NbtCompound> c_4742812 = C_3580359.m_3300846().m_5629522();
        return this.m_2540837("OptionsLowerCaseLanguageFix", this.m_6724949().m_2073957(C_3580359.f_8066837), c_2062529 -> {
            NbtCompound nbtCompound = c_2062529.m_9099615(c_4742812);
            if (nbtCompound.contains("lang", 8)) {
                nbtCompound.putString("lang", nbtCompound.getString("lang").toLowerCase(Locale.ROOT));
            }

            return c_2062529.m_1112527(c_4742812, nbtCompound);
        });
    }
}

