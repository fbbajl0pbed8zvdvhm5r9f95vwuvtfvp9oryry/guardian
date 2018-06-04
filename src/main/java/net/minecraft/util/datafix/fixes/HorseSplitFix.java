package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtEnd;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_32811432;
import net.minecraft.unmapped.C_41040413;
import net.minecraft.unmapped.C_50967849;

public class HorseSplitFix extends C_41040413 {
    public HorseSplitFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    protected String m_97614322() {
        return "EntityHorseSplitFix";
    }

    @Override
    protected C_16692459<String, C_32811432<?>> m_77350499(String string, C_32811432<?> c_32811432) {
        NbtCompound nbtCompound = c_32811432.m_13619890(C_17592268.m_72489512());
        if (Objects.equals("EntityHorse", string)) {
            int i = nbtCompound.getInt("Type");
            String string2;
            switch (i) {
                case 0:
                default:
                    string2 = "Horse";
                    break;
                case 1:
                    string2 = "Donkey";
                    break;
                case 2:
                    string2 = "Mule";
                    break;
                case 3:
                    string2 = "ZombieHorse";
                    break;
                case 4:
                    string2 = "SkeletonHorse";
            }

            nbtCompound.remove("Type");
            C_50967849<?> c_50967849 = this.m_25473915().m_86566201(C_17592268.f_06849254).m_49908730().get(string2);
            return C_16692459.m_80240729(
                string2,
                c_50967849.m_85950793(c_32811432.m_48961936(new NbtEnd()))
                    .m_43755248()
                    .orElseThrow(() -> new IllegalStateException("Could not parse the new horse"))
            );
        } else {
            return C_16692459.m_80240729(string, c_32811432);
        }
    }
}

