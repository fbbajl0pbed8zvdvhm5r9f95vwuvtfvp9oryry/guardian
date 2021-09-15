package net.minecraft.world.level;

import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobCategory;

public class LocalMobCapCalculator {
    private final Long2ObjectMap<List<ServerPlayer>> playersNearChunk = new Long2ObjectOpenHashMap();
    private final Map<ServerPlayer, MobCounts> playerMobCounts = Maps.newHashMap();
    private final ChunkMap chunkMap;

    public LocalMobCapCalculator(ChunkMap chunkMap) {
        this.chunkMap = chunkMap;
    }

    private List<ServerPlayer> getPlayersNear(ChunkPos chunkPos) {
        return (List)this.playersNearChunk.computeIfAbsent(chunkPos.toLong(), (l) -> {
            return this.chunkMap.getPlayersCloseForSpawning(chunkPos).toList();
        });
    }

    public void addMob(ChunkPos chunkPos, MobCategory mobCategory) {
        Iterator var3 = this.getPlayersNear(chunkPos).iterator();

        while(var3.hasNext()) {
            ServerPlayer serverPlayer = (ServerPlayer)var3.next();
            ((MobCounts)this.playerMobCounts.computeIfAbsent(serverPlayer, (serverPlayerx) -> {
                return new MobCounts();
            })).add(mobCategory);
        }

    }

    public boolean canSpawn(MobCategory mobCategory, ChunkPos chunkPos) {
        Iterator var3 = this.getPlayersNear(chunkPos).iterator();

        MobCounts mobCounts;
        do {
            if (!var3.hasNext()) {
                return false;
            }

            ServerPlayer serverPlayer = (ServerPlayer)var3.next();
            mobCounts = (MobCounts)this.playerMobCounts.get(serverPlayer);
        } while(mobCounts != null && !mobCounts.canSpawn(mobCategory));

        return true;
    }

    static class MobCounts {
        private final Object2IntMap<MobCategory> counts = new Object2IntOpenHashMap(MobCategory.values().length);

        public void add(MobCategory mobCategory) {
            this.counts.computeInt(mobCategory, (mobCategoryx, integer) -> {
                return integer == null ? 1 : integer + 1;
            });
        }

        public boolean canSpawn(MobCategory mobCategory) {
            return this.counts.getOrDefault(mobCategory, 0) < mobCategory.getMaxInstancesPerChunk();
        }
    }
}

