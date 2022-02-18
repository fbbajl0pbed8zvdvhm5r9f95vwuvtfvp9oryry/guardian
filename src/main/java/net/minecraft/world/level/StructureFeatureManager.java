package net.minecraft.world.level;

import com.google.common.collect.ImmutableList;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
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

    public StructureFeatureManager(LevelAccessor levelAccessor, WorldGenSettings worldGenSettings, StructureCheck structureCheck) {
        this.level = levelAccessor;
        this.worldGenSettings = worldGenSettings;
        this.structureCheck = structureCheck;
    }

    public StructureFeatureManager forWorldGenRegion(WorldGenRegion worldGenRegion) {
        if (worldGenRegion.getLevel() != this.level) {
            ServerLevel var10002 = worldGenRegion.getLevel();
            throw new IllegalStateException("Using invalid feature manager (source level: " + var10002 + ", region: " + worldGenRegion);
        } else {
            return new StructureFeatureManager(worldGenRegion, this.worldGenSettings, this.structureCheck);
        }
    }

    public List<StructureStart> startsForFeature(SectionPos sectionPos, Predicate<ConfiguredStructureFeature<?, ?>> predicate) {
        Map<ConfiguredStructureFeature<?, ?>, LongSet> map = this.level.getChunk(sectionPos.x(), sectionPos.z(), ChunkStatus.STRUCTURE_REFERENCES).getAllReferences();
        ImmutableList.Builder<StructureStart> builder = ImmutableList.builder();
        Iterator var5 = map.entrySet().iterator();

        while(var5.hasNext()) {
            Map.Entry<ConfiguredStructureFeature<?, ?>, LongSet> entry = (Map.Entry)var5.next();
            ConfiguredStructureFeature<?, ?> configuredStructureFeature = (ConfiguredStructureFeature)entry.getKey();
            if (predicate.test(configuredStructureFeature)) {
                LongSet var10002 = (LongSet)entry.getValue();
                Objects.requireNonNull(builder);
                this.fillStartsForFeature(configuredStructureFeature, var10002, builder::add);
            }
        }

        return builder.build();
    }

    public List<StructureStart> startsForFeature(SectionPos sectionPos, ConfiguredStructureFeature<?, ?> configuredStructureFeature) {
        LongSet longSet = this.level.getChunk(sectionPos.x(), sectionPos.z(), ChunkStatus.STRUCTURE_REFERENCES).getReferencesForFeature(configuredStructureFeature);
        ImmutableList.Builder<StructureStart> builder = ImmutableList.builder();
        Objects.requireNonNull(builder);
        this.fillStartsForFeature(configuredStructureFeature, longSet, builder::add);
        return builder.build();
    }

    public void fillStartsForFeature(ConfiguredStructureFeature<?, ?> configuredStructureFeature, LongSet longSet, Consumer<StructureStart> consumer) {
        LongIterator var4 = longSet.iterator();

        while(var4.hasNext()) {
            long l = (Long)var4.next();
            SectionPos sectionPos = SectionPos.of(new ChunkPos(l), this.level.getMinSection());
            StructureStart structureStart = this.getStartForFeature(sectionPos, configuredStructureFeature, this.level.getChunk(sectionPos.x(), sectionPos.z(), ChunkStatus.STRUCTURE_STARTS));
            if (structureStart != null && structureStart.isValid()) {
                consumer.accept(structureStart);
            }
        }

    }

    @Nullable
    public StructureStart getStartForFeature(SectionPos sectionPos, ConfiguredStructureFeature<?, ?> configuredStructureFeature, FeatureAccess featureAccess) {
        return featureAccess.getStartForFeature(configuredStructureFeature);
    }

    public void setStartForFeature(SectionPos sectionPos, ConfiguredStructureFeature<?, ?> configuredStructureFeature, StructureStart structureStart, FeatureAccess featureAccess) {
        featureAccess.setStartForFeature(configuredStructureFeature, structureStart);
    }

    public void addReferenceForFeature(SectionPos sectionPos, ConfiguredStructureFeature<?, ?> configuredStructureFeature, long l, FeatureAccess featureAccess) {
        featureAccess.addReferenceForFeature(configuredStructureFeature, l);
    }

    public boolean shouldGenerateFeatures() {
        return this.worldGenSettings.generateFeatures();
    }

    public StructureStart getStructureAt(BlockPos blockPos, ConfiguredStructureFeature<?, ?> configuredStructureFeature) {
        Iterator var3 = this.startsForFeature(SectionPos.of(blockPos), configuredStructureFeature).iterator();

        StructureStart structureStart;
        do {
            if (!var3.hasNext()) {
                return StructureStart.INVALID_START;
            }

            structureStart = (StructureStart)var3.next();
        } while(!structureStart.getBoundingBox().isInside(blockPos));

        return structureStart;
    }

    public StructureStart getStructureWithPieceAt(BlockPos blockPos, ResourceKey<ConfiguredStructureFeature<?, ?>> resourceKey) {
        ConfiguredStructureFeature<?, ?> configuredStructureFeature = (ConfiguredStructureFeature)this.registryAccess().registryOrThrow(Registry.CONFIGURED_STRUCTURE_FEATURE_REGISTRY).get(resourceKey);
        return configuredStructureFeature == null ? StructureStart.INVALID_START : this.getStructureWithPieceAt(blockPos, configuredStructureFeature);
    }

    public StructureStart getStructureWithPieceAt(BlockPos blockPos, ConfiguredStructureFeature<?, ?> configuredStructureFeature) {
        Iterator var3 = this.startsForFeature(SectionPos.of(blockPos), configuredStructureFeature).iterator();

        StructureStart structureStart;
        do {
            if (!var3.hasNext()) {
                return StructureStart.INVALID_START;
            }

            structureStart = (StructureStart)var3.next();
        } while(!this.structureHasPieceAt(blockPos, structureStart));

        return structureStart;
    }

    public boolean structureHasPieceAt(BlockPos blockPos, StructureStart structureStart) {
        Iterator var3 = structureStart.getPieces().iterator();

        StructurePiece structurePiece;
        do {
            if (!var3.hasNext()) {
                return false;
            }

            structurePiece = (StructurePiece)var3.next();
        } while(!structurePiece.getBoundingBox().isInside(blockPos));

        return true;
    }

    public boolean hasAnyStructureAt(BlockPos blockPos) {
        SectionPos sectionPos = SectionPos.of(blockPos);
        return this.level.getChunk(sectionPos.x(), sectionPos.z(), ChunkStatus.STRUCTURE_REFERENCES).hasAnyStructureReferences();
    }

    public Map<ConfiguredStructureFeature<?, ?>, LongSet> getAllStructuresAt(BlockPos blockPos) {
        SectionPos sectionPos = SectionPos.of(blockPos);
        return this.level.getChunk(sectionPos.x(), sectionPos.z(), ChunkStatus.STRUCTURE_REFERENCES).getAllReferences();
    }

    public StructureCheckResult checkStructurePresence(ChunkPos chunkPos, ConfiguredStructureFeature<?, ?> configuredStructureFeature, boolean bl) {
        return this.structureCheck.checkStart(chunkPos, configuredStructureFeature, bl);
    }

    public void addReference(StructureStart structureStart) {
        structureStart.addReference();
        this.structureCheck.incrementReference(structureStart.getChunkPos(), structureStart.getFeature());
    }

    public RegistryAccess registryAccess() {
        return this.level.registryAccess();
    }
}

