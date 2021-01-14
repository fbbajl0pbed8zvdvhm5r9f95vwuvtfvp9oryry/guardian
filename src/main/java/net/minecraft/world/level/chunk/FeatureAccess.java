package net.minecraft.world.level.chunk;

import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.structure.StructureStart;

public interface FeatureAccess {
    @Nullable
    StructureStart<?> getStartForFeature(StructureFeature<?> structure);

    void setStartForFeature(StructureFeature<?> structure, StructureStart<?> start);

    LongSet getReferencesForFeature(StructureFeature<?> structure);

    void addReferenceForFeature(StructureFeature<?> structure, long chunkValue);

    Map<StructureFeature<?>, LongSet> getAllReferences();

    void setAllReferences(Map<StructureFeature<?>, LongSet> structureReferences);
}

