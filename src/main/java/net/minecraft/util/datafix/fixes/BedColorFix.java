package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_4742812;
import net.minecraft.unmapped.C_6383824;

public class BedColorFix extends C_2182729 {
    public BedColorFix(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_4742812<C_3327223<String, String>> c_4742812 = C_3580359.m_8534045("id", C_3580359.m_5125751("item_name", C_3580359.m_0433448()));
        C_4742812<NbtCompound> c_47428122 = C_3580359.m_3300846().m_5629522();
        return this.m_2540837("BedItemColorFix", this.m_6724949().m_2073957(C_3580359.f_3739301), c_2062529 -> {
            Optional<C_3327223<String, String>> optional = c_2062529.m_3064709(c_4742812);
            if (optional.isPresent() && Objects.equals(optional.get().m_2074969(), "minecraft:bed")) {
                NbtCompound nbtCompound = c_2062529.m_9099615(c_47428122);
                if (nbtCompound.getShort("Damage") == 0) {
                    nbtCompound.putShort("Damage", (short)14);
                    return c_2062529.m_1112527(c_47428122, nbtCompound);
                }
            }

            return c_2062529;
        });
    }
}

