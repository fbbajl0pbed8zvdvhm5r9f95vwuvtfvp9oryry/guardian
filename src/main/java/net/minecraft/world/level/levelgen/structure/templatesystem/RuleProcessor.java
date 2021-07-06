package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

public class RuleProcessor extends StructureProcessor {
    public static final Codec<RuleProcessor> CODEC = ProcessorRule.CODEC
        .listOf()
        .fieldOf("rules")
        .xmap(RuleProcessor::new, ruleProcessor -> ruleProcessor.rules)
        .codec();
    private final ImmutableList<ProcessorRule> rules;

    public RuleProcessor(List<? extends ProcessorRule> rules) {
        this.rules = ImmutableList.copyOf(rules);
    }

    @Nullable
    @Override
    public StructureTemplate.StructureBlockInfo processBlock(
        LevelReader level,
        BlockPos blockPos,
        BlockPos pos,
        StructureTemplate.StructureBlockInfo blockInfo,
        StructureTemplate.StructureBlockInfo relativeBlockInfo,
        StructurePlaceSettings settings
    ) {
        Random random = new Random(Mth.getSeed(relativeBlockInfo.pos));
        BlockState blockState = level.getBlockState(relativeBlockInfo.pos);

        for (ProcessorRule processorRule : this.rules) {
            if (processorRule.test(relativeBlockInfo.state, blockState, blockInfo.pos, relativeBlockInfo.pos, pos, random)) {
                return new StructureTemplate.StructureBlockInfo(relativeBlockInfo.pos, processorRule.getOutputState(), processorRule.getOutputTag());
            }
        }

        return relativeBlockInfo;
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return StructureProcessorType.RULE;
    }
}

