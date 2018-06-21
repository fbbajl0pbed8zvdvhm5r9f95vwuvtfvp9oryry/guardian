package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_6660364 extends NamespacedSchema {
    public C_6660364(int i, C_2367458 c_2367458) {
        super(i, c_2367458);
    }

    @Override
    protected void m_7004238(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, Map<String, Supplier<C_4932706>> map2) {
        super.m_7004238(c_2367458, map, map2);
        Supplier<C_4932706> supplier = () -> C_3580359.m_6716858(C_3580359.f_6399317.m_5264018(c_2367458), C_3580359.m_7181426(C_3580359.m_2631574()));
        c_2367458.m_7997887(
            false,
            C_3580359.f_1489295,
            () -> C_3580359.m_6105835(
                "stats",
                C_3580359.m_9844912(
                    "minecraft:mined",
                    C_3580359.m_6716858(C_3580359.f_8006064.m_5264018(c_2367458), C_3580359.m_7181426(C_3580359.m_2631574())),
                    "minecraft:crafted",
                    supplier.get(),
                    "minecraft:used",
                    supplier.get(),
                    "minecraft:broken",
                    supplier.get(),
                    "minecraft:picked_up",
                    supplier.get(),
                    C_3580359.m_1135012(
                        "minecraft:dropped",
                        supplier.get(),
                        "minecraft:killed",
                        C_3580359.m_6716858(C_3580359.m_7181426(C_3580359.m_0433448()), C_3580359.m_7181426(C_3580359.m_2631574())),
                        "minecraft:killed_by",
                        C_3580359.m_6716858(C_3580359.m_7181426(C_3580359.m_0433448()), C_3580359.m_7181426(C_3580359.m_2631574())),
                        "minecraft:custom",
                        C_3580359.m_6716858(C_3580359.m_7181426(C_3580359.m_0433448()), C_3580359.m_7181426(C_3580359.m_2631574()))
                    )
                )
            )
        );
    }
}

