package net.minecraft.unmapped;

import net.minecraft.util.registry.Registry;
import net.minecraft.world.gen.structure.template.BlockRotProcessor;
import net.minecraft.world.gen.structure.template.StructureProcessor;

public interface C_8763705 extends C_6023402<StructureProcessor> {
    C_8763705 f_4867946 = m_9709376("block_ignore", C_5922123::new);
    C_8763705 f_6111528 = m_9709376("block_rot", BlockRotProcessor::new);
    C_8763705 f_3688866 = m_9709376("gravity", C_1189336::new);
    C_8763705 f_5175848 = m_9709376("jigsaw_replacement", dynamic -> C_7692294.f_5872302);
    C_8763705 f_5336621 = m_9709376("rule", C_5067287::new);
    C_8763705 f_2312531 = m_9709376("nop", dynamic -> C_1987032.f_5818782);

    static C_8763705 m_9709376(String string, C_8763705 c_8763705) {
        return Registry.register(Registry.f_2367048, string, c_8763705);
    }
}

