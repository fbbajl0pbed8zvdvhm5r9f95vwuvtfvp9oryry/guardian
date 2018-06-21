package net.minecraft.unmapped;

import java.util.Objects;
import java.util.Optional;

public class C_1104906 extends C_2182729 {
    public C_1104906(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_6724949().m_2073957(C_3580359.f_3739301);
        C_4742812<C_3327223<String, String>> c_4742812 = C_3580359.m_8534045("id", C_3580359.m_5125751(C_3580359.f_6399317.typeName(), C_3580359.m_0433448()));
        C_4742812<?> c_47428122 = c_9475358.m_7558365("tag");
        return this.m_2540837("ItemInstanceMapIdFix", c_9475358, c_2062529 -> {
            Optional<C_3327223<String, String>> optional = c_2062529.m_3064709(c_4742812);
            if (optional.isPresent() && Objects.equals(optional.get().m_2074969(), "minecraft:filled_map")) {
                C_8215692<?> c_8215692 = c_2062529.m_9099615(C_3580359.m_4619061());
                C_2062529<?> c_20625292 = c_2062529.m_2355268(c_47428122);
                C_8215692<?> c_82156922 = c_20625292.m_9099615(C_3580359.m_4619061());
                c_82156922 = c_82156922.m_8354728("map", c_82156922.m_2000097(c_8215692.m_5130177("Damage")));
                return c_2062529.m_2792316(c_47428122, c_20625292.m_1112527(C_3580359.m_4619061(), c_82156922));
            } else {
                return c_2062529;
            }
        });
    }
}

