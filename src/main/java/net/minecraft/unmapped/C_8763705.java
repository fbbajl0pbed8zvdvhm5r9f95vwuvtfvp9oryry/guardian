package net.minecraft.unmapped;

import net.minecraft.util.registry.Registry;
import net.minecraft.world.gen.structure.template.BlockRotProcessor;
import net.minecraft.world.gen.structure.template.StructureProcessor;

public interface C_8763705 extends C_6023402<StructureProcessor> {
    C_8763705 BLOCK_IGNORE = register("block_ignore", C_5922123::new);
    C_8763705 BLOCK_ROT = register("block_rot", BlockRotProcessor::new);
    C_8763705 GRAVITY = register("gravity", C_1189336::new);
    C_8763705 JIGSAW_REPLACEMENT = register("jigsaw_replacement", dynamic -> C_7692294.f_5872302);
    C_8763705 RULE = register("rule", C_5067287::new);
    C_8763705 NOP = register("nop", dynamic -> C_1987032.f_5818782);

    static C_8763705 register(String string, C_8763705 c_8763705) {
        return Registry.register(Registry.f_2367048, string, c_8763705);
    }
}

