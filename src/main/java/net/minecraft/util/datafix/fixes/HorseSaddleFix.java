package net.minecraft.util.datafix.fixes;

import java.util.Optional;
import net.minecraft.unmapped.C_2062529;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_4742812;
import net.minecraft.unmapped.C_6128795;
import net.minecraft.unmapped.C_8215692;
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
        C_8215692<?> c_8215692 = c_2062529.m_9099615(C_3580359.m_4619061());
        if (!optional.isPresent() && c_8215692.m_1542783("Saddle")) {
            C_2062529<?> c_20625292 = c_9475358.m_2938451(c_2062529.m_1031470()).orElseThrow(IllegalStateException::new);
            c_20625292 = c_20625292.m_1112527(c_4742812, C_3327223.m_4516495(C_3580359.f_6399317.typeName(), "minecraft:saddle"));
            C_8215692<?> c_82156922 = new C_8215692<>(c_2062529.m_1031470());
            c_82156922 = c_82156922.m_8354728("Count", c_82156922.m_5470005((byte)1));
            c_82156922 = c_82156922.m_8354728("Damage", c_82156922.m_5370300((short)0));
            c_20625292 = c_20625292.m_1112527(C_3580359.m_4619061(), c_82156922);
            c_8215692.m_4282120("Saddle");
            return c_2062529.m_2792316(c_47428122, c_20625292).m_1112527(C_3580359.m_4619061(), c_8215692);
        } else {
            return c_2062529;
        }
    }
}

