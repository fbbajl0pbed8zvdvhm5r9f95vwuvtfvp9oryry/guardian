package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.Heightmap;

public class GravityProcessor extends StructureProcessor {
    public static final Codec<GravityProcessor> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Heightmap.Types.CODEC.fieldOf("heightmap").orElse(Heightmap.Types.WORLD_SURFACE_WG).forGetter((gravityProcessor) -> {
            return gravityProcessor.heightmap;
        }), Codec.INT.fieldOf("offset").orElse(0).forGetter((gravityProcessor) -> {
            return gravityProcessor.offset;
        })).apply(instance, (BiFunction)(GravityProcessor::new));
    });
    private final Heightmap.Types heightmap;
    private final int offset;

    public GravityProcessor(Heightmap.Types types, int i) {
        this.heightmap = types;
        this.offset = i;
    }

    @Nullable
    public StructureTemplate.StructureBlockInfo processBlock(LevelReader levelReader, BlockPos blockPos, BlockPos blockPos2, StructureTemplate.StructureBlockInfo structureBlockInfo, StructureTemplate.StructureBlockInfo structureBlockInfo2, StructurePlaceSettings structurePlaceSettings) {
        Heightmap.Types types4;
        if (levelReader instanceof ServerLevel) {
            if (this.heightmap == Heightmap.Types.WORLD_SURFACE_WG) {
                types4 = Heightmap.Types.WORLD_SURFACE;
            } else if (this.heightmap == Heightmap.Types.OCEAN_FLOOR_WG) {
                types4 = Heightmap.Types.OCEAN_FLOOR;
            } else {
                types4 = this.heightmap;
            }
        } else {
            types4 = this.heightmap;
        }

        BlockPos blockPos3 = structureBlockInfo2.pos();
        int i = levelReader.getHeight(types4, blockPos3.getX(), blockPos3.getZ()) + this.offset;
        int j = structureBlockInfo.pos().getY();
        return new StructureTemplate.StructureBlockInfo(new BlockPos(blockPos3.getX(), i + j, blockPos3.getZ()), structureBlockInfo2.state(), structureBlockInfo2.nbt());
    }

    protected StructureProcessorType<?> getType() {
        return StructureProcessorType.GRAVITY;
    }
}

