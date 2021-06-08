package net.minecraft.world.level;

import com.mojang.datafixers.DataFixUtils;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.FeatureAccess;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.structure.StructureStart;

public class StructureFeatureManager {
    private final LevelAccessor level;
    private final WorldGenSettings worldGenSettings;

    public StructureFeatureManager(LevelAccessor level, WorldGenSettings worldGenSettings) {
        this.level = level;
        this.worldGenSettings = worldGenSettings;
    }

    public StructureFeatureManager forWorldGenRegion(WorldGenRegion region) {
        if (region.getLevel() != this.level) {
            throw new IllegalStateException("Using invalid feature manager (source level: " + region.getLevel() + ", region: " + region);
        } else {
            return new StructureFeatureManager(region, this.worldGenSettings);
        }
    }

    public Stream<? extends StructureStart<?>> startsForFeature(SectionPos pos, StructureFeature<?> structure) {
        return this.level
            .getChunk(pos.x(), pos.z(), ChunkStatus.STRUCTURE_REFERENCES)
            .getReferencesForFeature(structure)
            .stream()
            .map(long_ -> SectionPos.of(new ChunkPos(long_), this.level.getMinSection()))
            .map(
                sectionPos -> this.getStartForFeature(sectionPos, structure, this.level.getChunk(sectionPos.x(), sectionPos.z(), ChunkStatus.STRUCTURE_STARTS))
            )
            .filter(structureStart -> structureStart != null && structureStart.isValid());
    }

    @Nullable
    public StructureStart<?> getStartForFeature(SectionPos sectionPos, StructureFeature<?> structure, FeatureAccess reader) {
        return reader.getStartForFeature(structure);
    }

    public void setStartForFeature(SectionPos sectionPos, StructureFeature<?> structure, StructureStart<?> start, FeatureAccess reader) {
        reader.setStartForFeature(structure, start);
    }

    public void addReferenceForFeature(SectionPos sectionPos, StructureFeature<?> structure, long chunkValue, FeatureAccess reader) {
        reader.addReferenceForFeature(structure, chunkValue);
    }

    public boolean shouldGenerateFeatures() {
        return this.worldGenSettings.generateFeatures();
    }

    public StructureStart<?> getStructureAt(BlockPos pos, boolean bl, StructureFeature<?> structure) {
        return DataFixUtils.orElse(
            this.startsForFeature(SectionPos.of(pos), structure)
                .filter(
                    structureStart -> bl
                        ? structureStart.getPieces().stream().anyMatch(structurePiece -> structurePiece.getBoundingBox().isInside(pos))
                        : structureStart.getBoundingBox().isInside(pos)
                )
                .findFirst(),
            StructureStart.INVALID_START
        );
    }
}

