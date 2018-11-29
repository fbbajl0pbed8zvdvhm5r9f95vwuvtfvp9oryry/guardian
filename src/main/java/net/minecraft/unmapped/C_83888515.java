package net.minecraft.unmapped;

import net.minecraft.util.registry.Registry;

public interface C_83888515 extends C_70705804<C_63984096> {
    C_83888515 f_40111254 = m_84508636("single_pool_element", C_12705784::new);
    C_83888515 f_82834430 = m_84508636("list_pool_element", C_66833121::new);
    C_83888515 f_85062386 = m_84508636("feature_pool_element", C_27734795::new);
    C_83888515 f_83009047 = m_84508636("empty_pool_element", dynamic -> C_81259507.f_31301275);

    static C_83888515 m_84508636(String string, C_83888515 c_83888515) {
        return Registry.register(Registry.STRUCTURE_POOL_ELEMENT, string, c_83888515);
    }
}

