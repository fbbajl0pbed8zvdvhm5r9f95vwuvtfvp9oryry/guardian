package net.minecraft.unmapped;

import net.minecraft.util.registry.Registry;

public interface C_3914457 extends C_6023402<C_3694724> {
    C_3914457 f_5993236 = m_3904966("single_pool_element", C_2328505::new);
    C_3914457 f_8182907 = m_3904966("list_pool_element", C_8745078::new);
    C_3914457 f_2959514 = m_3904966("feature_pool_element", C_2999487::new);
    C_3914457 f_3634746 = m_3904966("empty_pool_element", dynamic -> C_2181907.f_7456984);

    static C_3914457 m_3904966(String string, C_3914457 c_3914457) {
        return Registry.register(Registry.f_4129840, string, c_3914457);
    }
}

