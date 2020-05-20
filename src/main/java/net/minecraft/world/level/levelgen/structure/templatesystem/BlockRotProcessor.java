package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.Codec;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;

public class BlockRotProcessor extends StructureProcessor {
    public static final Codec<BlockRotProcessor> CODEC;
    private final float integrity;

    public BlockRotProcessor(float f) {
        this.integrity = f;
    }

    @Nullable
    public StructureTemplate.StructureBlockInfo processBlock(LevelReader levelReader, BlockPos blockPos, BlockPos blockPos2, StructureTemplate.StructureBlockInfo structureBlockInfo, StructureTemplate.StructureBlockInfo structureBlockInfo2, StructurePlaceSettings structurePlaceSettings) {
        Random random = structurePlaceSettings.getRandom(structureBlockInfo2.pos);
        return !(this.integrity >= 1.0F) && !(random.nextFloat() <= this.integrity) ? null : structureBlockInfo2;
    }

    protected StructureProcessorType<?> getType() {
        return StructureProcessorType.BLOCK_ROT;
    }

    static {
        CODEC = Codec.FLOAT.fieldOf("integrity").withDefault((Object)1.0F).xmap(BlockRotProcessor::new, (blockRotProcessor) -> {
            return blockRotProcessor.integrity;
        }).codec();
    }
}

