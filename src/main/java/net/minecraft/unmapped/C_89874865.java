package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_89874865 extends NamespacedSchema {
    public C_89874865(int i, C_16776919 c_16776919) {
        super(i, c_16776919);
    }

    @Override
    protected void m_08817192(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, Map<String, Supplier<C_00455740>> map2) {
        super.m_08817192(c_16776919, map, map2);
        Supplier<C_00455740> supplier = () -> C_17592268.m_52305011(
            C_17592268.f_88183208.m_97104800(c_16776919), C_17592268.m_55339833(C_17592268.m_79412863())
        );
        c_16776919.m_36778807(
            false,
            C_17592268.f_35772802,
            () -> C_17592268.m_52596825(
                "stats",
                C_17592268.m_26034755(
                    "minecraft:mined",
                    C_17592268.m_52305011(C_17592268.f_92231324.m_97104800(c_16776919), C_17592268.m_55339833(C_17592268.m_79412863())),
                    "minecraft:crafted",
                    supplier.get(),
                    "minecraft:used",
                    supplier.get(),
                    "minecraft:broken",
                    supplier.get(),
                    "minecraft:picked_up",
                    supplier.get(),
                    C_17592268.m_01880754(
                        "minecraft:dropped",
                        supplier.get(),
                        "minecraft:killed",
                        C_17592268.m_52305011(C_17592268.m_55339833(C_17592268.m_73240577()), C_17592268.m_55339833(C_17592268.m_79412863())),
                        "minecraft:killed_by",
                        C_17592268.m_52305011(C_17592268.m_55339833(C_17592268.m_73240577()), C_17592268.m_55339833(C_17592268.m_79412863())),
                        "minecraft:custom",
                        C_17592268.m_52305011(C_17592268.m_55339833(C_17592268.m_73240577()), C_17592268.m_55339833(C_17592268.m_79412863()))
                    )
                )
            )
        );
    }
}

