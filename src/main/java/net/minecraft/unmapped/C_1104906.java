package net.minecraft.unmapped;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.nbt.NbtCompound;

public class C_1104906 extends C_2182729 {
    public C_1104906(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_6724949().m_2073957(C_3580359.f_3739301);
        C_9475358<?> c_94753582 = c_9475358.m_7960740("tag");
        C_4742812<NbtCompound> c_4742812 = C_3580359.m_3300846().m_5629522();
        C_4742812<C_3327223<String, String>> c_47428122 = C_3580359.m_8534045("id", C_3580359.m_5125751("item_name", C_3580359.m_0433448()));
        C_4742812<?> c_47428123 = C_3580359.m_8534045("tag", c_94753582);
        return this.m_2540837("ItemInstanceMapIdFix", c_9475358, c_2062529 -> {
            Optional<C_3327223<String, String>> optional = c_2062529.m_3064709(c_47428122);
            if (optional.isPresent() && Objects.equals(optional.get().m_2074969(), "minecraft:filled_map")) {
                NbtCompound nbtCompound = c_2062529.m_9099615(c_4742812);
                C_2062529<?> c_20625292 = c_2062529.m_2355268(c_47428123);
                NbtCompound nbtCompound2 = c_20625292.m_9099615(c_4742812);
                nbtCompound2.putInt("map", nbtCompound.getInt("Damage"));
                return c_2062529.m_2792316(c_47428123, c_20625292.m_1112527(c_4742812, nbtCompound2));
            } else {
                return c_2062529;
            }
        });
    }
}

