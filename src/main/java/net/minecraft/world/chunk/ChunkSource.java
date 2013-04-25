package net.minecraft.world.chunk;

import java.util.List;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public interface ChunkSource {
    boolean hasChunk(int i, int j);

    WorldChunk getChunk(int i, int j);

    WorldChunk loadChunk(int i, int j);

    void populateChunk(ChunkSource chunkSource, int i, int j);

    boolean save(boolean bl, ProgressListener progressListener);

    boolean tick();

    boolean shouldSave();

    String getDebugInfo();

    List getSpawnEntries(MobCategory mobCategory, int i, int j, int k);

    BlockPos findNearestStructure(World world, String string, int i, int j, int k);

    int size();

    void placeStructures(int i, int j);

    void flush();
}

