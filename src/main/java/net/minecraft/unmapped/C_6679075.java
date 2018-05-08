package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

public class C_6679075 extends C_2367458 {
    public C_6679075() {
        super("V102");
    }

    @Override
    protected void m_9493160() {
        m_9231383(this, C_0555610.m_4992576(this), C_1585647.m_6609900(this));
    }

    public static void m_9231383(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, Map<String, Supplier<C_4932706>> map2) {
        C_0555610.m_4819408(c_2367458, map, map2);
        c_2367458.m_7997887(
            true,
            "item_stack",
            () -> C_3580359.m_3073695(
                C_3580359.m_5084778(
                    "id",
                    C_3580359.f_6399317.m_5264018(c_2367458),
                    "tag",
                    C_3580359.m_1135012(
                        "EntityTag",
                        C_3580359.f_5351318.m_5264018(c_2367458),
                        "BlockEntityTag",
                        C_3580359.f_2715054.m_5264018(c_2367458),
                        "CanDestroy",
                        C_3580359.m_7051433(C_3580359.f_8006064.m_5264018(c_2367458)),
                        "CanPlaceOn",
                        C_3580359.m_7051433(C_3580359.f_8006064.m_5264018(c_2367458))
                    )
                ),
                C_1585647.f_3205031,
                Function.identity()
            )
        );
    }
}

