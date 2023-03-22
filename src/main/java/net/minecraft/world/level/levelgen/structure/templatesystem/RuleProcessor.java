package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.mojang.serialization.Codec;
import java.util.Collection;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

public class RuleProcessor extends StructureProcessor {
    public static final Codec<RuleProcessor> CODEC;
    private final ImmutableList<ProcessorRule> rules;

    public RuleProcessor(List<? extends ProcessorRule> list) {
        this.rules = ImmutableList.copyOf((Collection)list);
    }

    @Nullable
    public StructureTemplate.StructureBlockInfo processBlock(LevelReader levelReader, BlockPos blockPos, BlockPos blockPos2, StructureTemplate.StructureBlockInfo structureBlockInfo, StructureTemplate.StructureBlockInfo structureBlockInfo2, StructurePlaceSettings structurePlaceSettings) {
        RandomSource randomSource = RandomSource.create(Mth.getSeed(structureBlockInfo2.pos()));
        BlockState blockState = levelReader.getBlockState(structureBlockInfo2.pos());
        UnmodifiableIterator var9 = this.rules.iterator();

        ProcessorRule processorRule;
        do {
            if (!var9.hasNext()) {
                return structureBlockInfo2;
            }

            processorRule = (ProcessorRule)var9.next();
        } while(!processorRule.test(structureBlockInfo2.state(), blockState, structureBlockInfo.pos(), structureBlockInfo2.pos(), blockPos2, randomSource));

        return new StructureTemplate.StructureBlockInfo(structureBlockInfo2.pos(), processorRule.getOutputState(), processorRule.getOutputTag(randomSource, structureBlockInfo2.nbt()));
    }

    protected StructureProcessorType<?> getType() {
        return StructureProcessorType.RULE;
    }

    static {
        CODEC = ProcessorRule.CODEC.listOf().fieldOf("rules").xmap(RuleProcessor::new, (ruleProcessor) -> {
            return ruleProcessor.rules;
        }).codec();
    }
}

