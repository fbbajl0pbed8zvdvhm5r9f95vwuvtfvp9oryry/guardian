package net.minecraft.world.level;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.FeatureAccess;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;
import net.minecraft.world.level.levelgen.structure.StructureCheck;
import net.minecraft.world.level.levelgen.structure.StructureCheckResult;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;

public class StructureFeatureManager {
    private final LevelAccessor level;
    private final WorldGenSettings worldGenSettings;
    private final StructureCheck structureCheck;

    public StructureFeatureManager(LevelAccessor level, WorldGenSettings worldGenSettings, StructureCheck structureCheck) {
        this.level = level;
        this.worldGenSettings = worldGenSettings;
        this.structureCheck = structureCheck;
    }

    public StructureFeatureManager forWorldGenRegion(WorldGenRegion region) {
        if (region.getLevel() != this.level) {
            throw new IllegalStateException("Using invalid feature manager (source level: " + region.getLevel() + ", region: " + region);
        } else {
            return new StructureFeatureManager(region, this.worldGenSettings, this.structureCheck);
        }
    }

    public List<StructureStart> startsForFeature(SectionPos sectionPos, Predicate<ConfiguredStructureFeature<?, ?>> structurePredicate) {
        Map<ConfiguredStructureFeature<?, ?>, LongSet> map = this.level
            .getChunk(sectionPos.x(), sectionPos.z(), ChunkStatus.STRUCTURE_REFERENCES)
            .getAllReferences();
        Builder<StructureStart> builder = ImmutableList.builder();

        for (Entry<ConfiguredStructureFeature<?, ?>, LongSet> entry : map.entrySet()) {
            ConfiguredStructureFeature<?, ?> configuredStructureFeature = entry.getKey();
            if (structurePredicate.test(configuredStructureFeature)) {
                this.fillStartsForFeature(configuredStructureFeature, entry.getValue(), builder::add);
            }
        }

        return builder.build();
    }

    public List<StructureStart> startsForFeature(SectionPos sectionPos, ConfiguredStructureFeature<?, ?> structure) {
        LongSet longSet = this.level.getChunk(sectionPos.x(), sectionPos.z(), ChunkStatus.STRUCTURE_REFERENCES).getReferencesForFeature(structure);
        Builder<StructureStart> builder = ImmutableList.builder();
        this.fillStartsForFeature(structure, longSet, builder::add);
        return builder.build();
    }

    public void fillStartsForFeature(ConfiguredStructureFeature<?, ?> configured, LongSet structureRefs, Consumer<StructureStart> startConsumer) {
        for (long l : structureRefs) {
            SectionPos sectionPos = SectionPos.of(new ChunkPos(l), this.level.getMinSection());
            StructureStart structureStart = this.getStartForFeature(
                sectionPos, configured, this.level.getChunk(sectionPos.x(), sectionPos.z(), ChunkStatus.STRUCTURE_STARTS)
            );
            if (structureStart != null && structureStart.isValid()) {
                startConsumer.accept(structureStart);
            }
        }
    }

    @Nullable
    public StructureStart getStartForFeature(SectionPos sectionPos, ConfiguredStructureFeature<?, ?> structure, FeatureAccess reader) {
        return reader.getStartForFeature(structure);
    }

    public void setStartForFeature(SectionPos sectionPos, ConfiguredStructureFeature<?, ?> structure, StructureStart start, FeatureAccess reader) {
        reader.setStartForFeature(structure, start);
    }

    public void addReferenceForFeature(SectionPos sectionPos, ConfiguredStructureFeature<?, ?> structure, long chunkValue, FeatureAccess reader) {
        reader.addReferenceForFeature(structure, chunkValue);
    }

    public boolean shouldGenerateFeatures() {
        return this.worldGenSettings.generateFeatures();
    }

    public StructureStart getStructureAt(BlockPos pos, ConfiguredStructureFeature<?, ?> structure) {
        for (StructureStart structureStart : this.startsForFeature(SectionPos.of(pos), structure)) {
            if (structureStart.getBoundingBox().isInside(pos)) {
                return structureStart;
            }
        }

        return StructureStart.INVALID_START;
    }

    public StructureStart getStructureWithPieceAt(BlockPos pos, ResourceKey<ConfiguredStructureFeature<?, ?>> key) {
        ConfiguredStructureFeature<?, ?> configuredStructureFeature = this.registryAccess()
            .registryOrThrow(Registry.CONFIGURED_STRUCTURE_FEATURE_REGISTRY)
            .get(key);
        return configuredStructureFeature == null ? StructureStart.INVALID_START : this.getStructureWithPieceAt(pos, configuredStructureFeature);
    }

    public StructureStart getStructureWithPieceAt(BlockPos pos, ConfiguredStructureFeature<?, ?> configuredFeature) {
        for (StructureStart structureStart : this.startsForFeature(SectionPos.of(pos), configuredFeature)) {
            if (this.structureHasPieceAt(pos, structureStart)) {
                return structureStart;
            }
        }

        return StructureStart.INVALID_START;
    }

    public boolean structureHasPieceAt(BlockPos pos, StructureStart start) {
        for (StructurePiece structurePiece : start.getPieces()) {
            if (structurePiece.getBoundingBox().isInside(pos)) {
                return true;
            }
        }

        return false;
    }

    public boolean hasAnyStructureAt(BlockPos pos) {
        SectionPos sectionPos = SectionPos.of(pos);
        return this.level.getChunk(sectionPos.x(), sectionPos.z(), ChunkStatus.STRUCTURE_REFERENCES).hasAnyStructureReferences();
    }

    public Map<ConfiguredStructureFeature<?, ?>, LongSet> getAllStructuresAt(BlockPos pos) {
        SectionPos sectionPos = SectionPos.of(pos);
        return this.level.getChunk(sectionPos.x(), sectionPos.z(), ChunkStatus.STRUCTURE_REFERENCES).getAllReferences();
    }

    public StructureCheckResult checkStructurePresence(ChunkPos pos, ConfiguredStructureFeature<?, ?> configuredFeature, boolean skipKnownStructures) {
        return this.structureCheck.checkStart(pos, configuredFeature, skipKnownStructures);
    }

    public void addReference(StructureStart start) {
        start.addReference();
        this.structureCheck.incrementReference(start.getChunkPos(), start.getFeature());
    }

    public RegistryAccess registryAccess() {
        return this.level.registryAccess();
    }
}

