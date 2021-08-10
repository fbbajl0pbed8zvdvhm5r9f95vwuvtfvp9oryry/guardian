package net.minecraft.world.level;

import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2FloatMap;
import it.unimi.dsi.fastutil.objects.Object2FloatOpenHashMap;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.entity.EntityAccess;

public class LocalMobCapTracker {
    final Long2ObjectMap<List<EntityAccess>> playersNearChunk = new Long2ObjectOpenHashMap();
    final HashMap<EntityAccess, MobCounts> playerMobCounts = Maps.newHashMap();
    private final ChunkMap chunkMap;
    private final ServerLevel level;

    public LocalMobCapTracker(ChunkMap chunkMap, ServerLevel serverLevel) {
        this.chunkMap = chunkMap;
        this.level = serverLevel;
    }

    private List<EntityAccess> getPlayersNear(long l) {
        return (List)this.playersNearChunk.computeIfAbsent(l, (lx) -> {
            return this.chunkMap.getPlayersInMobSpawningRadius(new ChunkPos(lx));
        });
    }

    public void addMob(long l, MobCategory mobCategory) {
        List<EntityAccess> list = this.getPlayersNear(l);
        float f = 1.0F / (float)mobCategory.getMaxInstancesPerChunk();
        Iterator var6 = list.iterator();

        while(var6.hasNext()) {
            EntityAccess entityAccess = (EntityAccess)var6.next();
            MobCounts mobCounts = (MobCounts)this.playerMobCounts.computeIfAbsent(entityAccess, (entityAccessx) -> {
                return new MobCounts();
            });
            mobCounts.add(mobCategory, f);
        }

    }

    public boolean canSpawn(MobCategory mobCategory, ChunkPos chunkPos) {
        return this.getPlayersNear(chunkPos.toLong()).stream().anyMatch((entityAccess) -> {
            return this.canSpawn(entityAccess, mobCategory);
        });
    }

    private boolean canSpawn(EntityAccess entityAccess, MobCategory mobCategory) {
        MobCounts mobCounts = (MobCounts)this.playerMobCounts.get(entityAccess);
        return mobCounts == null || mobCounts.canSpawn(mobCategory);
    }

    private class MobCounts {
        private final Object2FloatMap<MobCategory> counts = new Object2FloatOpenHashMap(MobCategory.values().length);

        MobCounts() {
        }

        public void add(MobCategory mobCategory, float f) {
            float g = this.counts.getOrDefault(mobCategory, 0.0F);
            this.counts.put(mobCategory, g + f);
        }

        public boolean canSpawn(MobCategory mobCategory) {
            return this.counts.getOrDefault(mobCategory, 0.0F) < 1.0F;
        }
    }
}

