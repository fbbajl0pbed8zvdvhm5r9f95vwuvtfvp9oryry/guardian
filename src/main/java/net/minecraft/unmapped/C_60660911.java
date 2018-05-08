package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

public class C_60660911 extends C_16776919 {
    public C_60660911() {
        super("V102");
    }

    @Override
    protected void m_38279574() {
        m_35494675(this, C_35606293.m_23887048(this), C_69176614.m_04362351(this));
    }

    public static void m_35494675(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, Map<String, Supplier<C_00455740>> map2) {
        C_35606293.m_51737856(c_16776919, map, map2);
        c_16776919.m_36778807(
            true,
            "item_stack",
            () -> C_17592268.m_85802030(
                C_17592268.m_60011126(
                    "id",
                    C_17592268.f_88183208.m_97104800(c_16776919),
                    "tag",
                    C_17592268.m_01880754(
                        "EntityTag",
                        C_17592268.f_56349174.m_97104800(c_16776919),
                        "BlockEntityTag",
                        C_17592268.f_52617100.m_97104800(c_16776919),
                        "CanDestroy",
                        C_17592268.m_99867739(C_17592268.f_92231324.m_97104800(c_16776919)),
                        "CanPlaceOn",
                        C_17592268.m_99867739(C_17592268.f_92231324.m_97104800(c_16776919))
                    )
                ),
                C_69176614.f_80846155,
                Function.identity()
            )
        );
    }
}

