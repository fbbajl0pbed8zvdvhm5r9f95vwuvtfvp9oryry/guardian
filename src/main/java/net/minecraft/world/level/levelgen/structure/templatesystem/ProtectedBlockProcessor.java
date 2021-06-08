package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.Codec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.feature.Feature;

public class ProtectedBlockProcessor extends StructureProcessor {
    public final ResourceLocation cannotReplace;
    public static final Codec<ProtectedBlockProcessor> CODEC = ResourceLocation.CODEC
        .xmap(ProtectedBlockProcessor::new, protectedBlockProcessor -> protectedBlockProcessor.cannotReplace);

    public ProtectedBlockProcessor(ResourceLocation cannotReplace) {
        this.cannotReplace = cannotReplace;
    }

    @Nullable
    @Override
    public StructureTemplate.StructureBlockInfo processBlock(
        LevelReader level,
        BlockPos blockPos,
        BlockPos blockPos2,
        StructureTemplate.StructureBlockInfo structureBlockInfo,
        StructureTemplate.StructureBlockInfo structureBlockInfo2,
        StructurePlaceSettings settings
    ) {
        return Feature.isReplaceable(this.cannotReplace).test(level.getBlockState(structureBlockInfo2.pos)) ? structureBlockInfo2 : null;
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return StructureProcessorType.PROTECTED_BLOCKS;
    }
}

