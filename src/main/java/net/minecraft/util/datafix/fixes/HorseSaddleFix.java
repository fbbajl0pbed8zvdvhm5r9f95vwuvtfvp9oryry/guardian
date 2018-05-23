package net.minecraft.util.datafix.fixes;

import java.util.Optional;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_2062529;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_4742812;
import net.minecraft.unmapped.C_6128795;
import net.minecraft.unmapped.C_9475358;

public class HorseSaddleFix extends C_6128795 {
    public HorseSaddleFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl, "EntityHorseSaddleFix", C_3580359.f_1648932, "EntityHorse");
    }

    @Override
    protected C_2062529<?> m_1233574(C_2062529<?> c_2062529) {
        C_4742812<C_3327223<String, String>> c_4742812 = C_3580359.m_8534045("id", C_3580359.m_5125751(C_3580359.f_6399317.typeName(), C_3580359.m_0433448()));
        C_9475358<?> c_9475358 = this.m_6724949().m_5643107(C_3580359.f_3739301);
        C_4742812<?> c_47428122 = C_3580359.m_8534045("SaddleItem", c_9475358);
        Optional<? extends C_2062529<?>> optional = c_2062529.m_9067389(c_47428122);
        NbtCompound nbtCompound = c_2062529.m_9099615(C_3580359.m_4619061());
        if (!optional.isPresent() && nbtCompound.getBoolean("Saddle")) {
            C_2062529<?> c_20625292 = c_9475358.m_2938451().orElseThrow(IllegalStateException::new);
            c_20625292 = c_20625292.m_1112527(c_4742812, C_3327223.m_4516495(C_3580359.f_6399317.typeName(), "minecraft:saddle"));
            NbtCompound nbtCompound2 = new NbtCompound();
            nbtCompound2.putByte("Count", (byte)1);
            nbtCompound2.putShort("Damage", (short)0);
            c_20625292 = c_20625292.m_1112527(C_3580359.m_4619061(), nbtCompound2);
            nbtCompound.remove("Saddle");
            return c_2062529.m_2792316(c_47428122, c_20625292).m_1112527(C_3580359.m_4619061(), nbtCompound);
        } else {
            return c_2062529;
        }
    }
}

