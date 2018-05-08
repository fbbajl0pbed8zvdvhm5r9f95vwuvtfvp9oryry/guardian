package net.minecraft.unmapped;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;
import net.minecraft.util.datafix.fixes.ItemBlockEntityTagFix;

public class C_1688157 extends NamespacedSchema {
    public C_1688157() {
        super("V808");
    }

    @Override
    protected void m_9493160() {
        C_3683466.m_8364098(this, C_3683466.m_3514547(this), m_5563887(this));
    }

    protected static void m_9013208(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, String string) {
        c_2367458.m_4735297(map, string, () -> C_3580359.m_6105835("Items", C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458))));
    }

    protected static Map<String, Supplier<C_4932706>> m_5563887(C_2367458 c_2367458) {
        Map<String, Supplier<C_4932706>> map = ItemBlockEntityTagFix.m_3905499(c_2367458);
        m_9013208(c_2367458, map, "minecraft:shulker_box");
        return map;
    }
}

