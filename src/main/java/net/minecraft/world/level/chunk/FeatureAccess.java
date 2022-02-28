package net.minecraft.world.level.chunk;

import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;
import net.minecraft.world.level.levelgen.structure.StructureStart;

public interface FeatureAccess {
    @Nullable
    StructureStart getStartForFeature(ConfiguredStructureFeature<?, ?> structure);

    void setStartForFeature(ConfiguredStructureFeature<?, ?> structure, StructureStart start);

    LongSet getReferencesForFeature(ConfiguredStructureFeature<?, ?> structure);

    void addReferenceForFeature(ConfiguredStructureFeature<?, ?> structure, long reference);

    Map<ConfiguredStructureFeature<?, ?>, LongSet> getAllReferences();

    void setAllReferences(Map<ConfiguredStructureFeature<?, ?>, LongSet> structureReferences);
}

