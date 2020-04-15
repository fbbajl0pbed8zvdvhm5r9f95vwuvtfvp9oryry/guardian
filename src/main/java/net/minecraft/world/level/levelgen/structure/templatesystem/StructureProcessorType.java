package net.minecraft.world.level.levelgen.structure.templatesystem;

import net.minecraft.core.Registry;
import net.minecraft.util.Deserializer;

public interface StructureProcessorType extends Deserializer<StructureProcessor> {
    StructureProcessorType BLOCK_IGNORE = register("block_ignore", BlockIgnoreProcessor::new);
    StructureProcessorType BLOCK_ROT = register("block_rot", BlockRotProcessor::new);
    StructureProcessorType GRAVITY = register("gravity", GravityProcessor::new);
    StructureProcessorType JIGSAW_REPLACEMENT = register("jigsaw_replacement", (dynamic) -> {
        return JigsawReplacementProcessor.INSTANCE;
    });
    StructureProcessorType RULE = register("rule", RuleProcessor::new);
    StructureProcessorType NOP = register("nop", (dynamic) -> {
        return NopProcessor.INSTANCE;
    });
    StructureProcessorType BLOCK_AGE = register("block_age", BlockAgeProcessor::new);
    StructureProcessorType BLACKSTONE_REPLACE = register("blackstone_replace", (dynamic) -> {
        return BlackstoneReplaceProcessor.INSTANCE;
    });

    static StructureProcessorType register(String string, StructureProcessorType structureProcessorType) {
        return (StructureProcessorType)Registry.register(Registry.STRUCTURE_PROCESSOR, (String)string, structureProcessorType);
    }
}

