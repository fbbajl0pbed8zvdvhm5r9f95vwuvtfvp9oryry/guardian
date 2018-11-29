package net.minecraft.unmapped;

import net.minecraft.util.registry.Registry;

public interface C_3914457 extends C_6023402<C_3694724> {
    C_3914457 SINGLE = register("single_pool_element", C_2328505::new);
    C_3914457 LIST = register("list_pool_element", C_8745078::new);
    C_3914457 FEATURE = register("feature_pool_element", C_2999487::new);
    C_3914457 EMPTY = register("empty_pool_element", dynamic -> C_2181907.f_7456984);

    static C_3914457 register(String string, C_3914457 c_3914457) {
        return Registry.register(Registry.f_4129840, string, c_3914457);
    }
}

