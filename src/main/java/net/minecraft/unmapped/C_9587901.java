package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;

public class C_9587901 extends C_2367458 {
    public C_9587901() {
        super("V703");
    }

    @Override
    protected void m_9493160() {
        C_7684347.m_7887164(this, m_6968685(this), C_1585647.m_6609900(this));
    }

    protected static Map<String, Supplier<C_4932706>> m_6968685(C_2367458 c_2367458) {
        Map<String, Supplier<C_4932706>> map = C_8761757.m_5841305(c_2367458);
        map.remove("EntityHorse");
        c_2367458.m_4735297(
            map,
            "Horse",
            () -> C_3580359.m_7709974(
                "ArmorItem", C_3580359.f_3739301.m_5264018(c_2367458), "SaddleItem", C_3580359.f_3739301.m_5264018(c_2367458), C_0555610.m_2827522(c_2367458)
            )
        );
        c_2367458.m_4735297(
            map,
            "Donkey",
            () -> C_3580359.m_7709974(
                "Items",
                C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458)),
                "SaddleItem",
                C_3580359.f_3739301.m_5264018(c_2367458),
                C_0555610.m_2827522(c_2367458)
            )
        );
        c_2367458.m_4735297(
            map,
            "Mule",
            () -> C_3580359.m_7709974(
                "Items",
                C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458)),
                "SaddleItem",
                C_3580359.f_3739301.m_5264018(c_2367458),
                C_0555610.m_2827522(c_2367458)
            )
        );
        c_2367458.m_4735297(
            map, "ZombieHorse", () -> C_3580359.m_6069340("SaddleItem", C_3580359.f_3739301.m_5264018(c_2367458), C_0555610.m_2827522(c_2367458))
        );
        c_2367458.m_4735297(
            map, "SkeletonHorse", () -> C_3580359.m_6069340("SaddleItem", C_3580359.f_3739301.m_5264018(c_2367458), C_0555610.m_2827522(c_2367458))
        );
        return map;
    }
}

