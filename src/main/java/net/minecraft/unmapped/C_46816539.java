package net.minecraft.unmapped;

import net.minecraft.util.registry.Registry;
import net.minecraft.world.gen.structure.template.BlockRotProcessor;
import net.minecraft.world.gen.structure.template.StructureProcessor;

public interface C_46816539 extends C_70705804<StructureProcessor> {
    C_46816539 f_00103339 = m_53383502("block_ignore", C_53712645::new);
    C_46816539 f_98310896 = m_53383502("block_rot", BlockRotProcessor::new);
    C_46816539 f_42618318 = m_53383502("gravity", C_64783930::new);
    C_46816539 f_69247984 = m_53383502("jigsaw_replacement", dynamic -> C_95901371.f_92798144);
    C_46816539 f_92991329 = m_53383502("rule", C_13235141::new);
    C_46816539 f_95896017 = m_53383502("nop", dynamic -> C_21732297.f_40589825);

    static C_46816539 m_53383502(String string, C_46816539 c_46816539) {
        return Registry.register(Registry.STRUCTURE_PROCESSOR, string, c_46816539);
    }
}

