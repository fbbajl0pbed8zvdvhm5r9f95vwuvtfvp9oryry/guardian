package net.minecraft.server;

import com.google.common.base.Predicate;
import com.google.common.collect.AbstractIterator;
import com.google.common.collect.ComparisonChain;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.dimension.Dimension;

public class ChunkMap {
    private static final Predicate<ServerPlayerEntity> TICKS_CHUNKS = new Predicate<ServerPlayerEntity>() {
        public boolean apply(@Nullable ServerPlayerEntity serverPlayerEntity) {
            return serverPlayerEntity != null && !serverPlayerEntity.isSpectator();
        }
    };
    private static final Predicate<ServerPlayerEntity> GENERATES_CHUNKS = new Predicate<ServerPlayerEntity>() {
        public boolean apply(@Nullable ServerPlayerEntity serverPlayerEntity) {
            return serverPlayerEntity != null
                && (!serverPlayerEntity.isSpectator() || serverPlayerEntity.getServerWorld().getGameRules().getBoolean("spectatorsGenerateChunks"));
        }
    };
    private final ServerWorld world;
    private final List<ServerPlayerEntity> players = Lists.newArrayList();
    private final Long2ObjectMap<ChunkHolder> chunksByPos = new Long2ObjectOpenHashMap<>(4096);
    private final Set<ChunkHolder> dirty = Sets.newHashSet();
    private final List<ChunkHolder> populating = Lists.newLinkedList();
    private final List<ChunkHolder> loading = Lists.newLinkedList();
    private final List<ChunkHolder> chunks = Lists.newArrayList();
    private int chunkViewDistance;
    private long lastUpdateTime;
    private boolean sortLoading = true;
    private boolean sortPopulating = true;

    public ChunkMap(ServerWorld serverWorld) {
        this.world = serverWorld;
        this.updateViewDistance(serverWorld.getServer().getPlayerManager().getChunkViewDistance());
    }

    public ServerWorld getWorld() {
        return this.world;
    }

    public Iterator<WorldChunk> getTickingChunks() {
        final Iterator<ChunkHolder> iterator = this.chunks.iterator();
        return new AbstractIterator<WorldChunk>() {
            protected WorldChunk computeNext() {
                while (iterator.hasNext()) {
                    ChunkHolder chunkHolder = iterator.next();
                    WorldChunk worldChunk = chunkHolder.getChunk();
                    if (worldChunk != null) {
                        if (!worldChunk.isLightPopulated() && worldChunk.isTerrainPopulated()) {
                            return worldChunk;
                        }

                        if (!worldChunk.hasTicked()) {
                            return worldChunk;
                        }

                        if (chunkHolder.hasPlayer(128.0, ChunkMap.TICKS_CHUNKS)) {
                            return worldChunk;
                        }
                    }
                }

                return this.endOfData();
            }
        };
    }

    public void tick() {
        long l = this.world.getTime();
        if (l - this.lastUpdateTime > 8000L) {
            this.lastUpdateTime = l;

            for (int i = 0; i < this.chunks.size(); i++) {
                ChunkHolder chunkHolder = this.chunks.get(i);
                chunkHolder.sendChanges();
                chunkHolder.updateInhabitedTime();
            }
        }

        if (!this.dirty.isEmpty()) {
            for (ChunkHolder chunkHolder2 : this.dirty) {
                chunkHolder2.sendChanges();
            }

            this.dirty.clear();
        }

        if (this.sortLoading && l % 4L == 0L) {
            this.sortLoading = false;
            Collections.sort(
                this.loading,
                new Comparator<ChunkHolder>() {
                    public int compare(ChunkHolder chunkHolder, ChunkHolder chunkHolder2) {
                        return ComparisonChain.start()
                            .compare(chunkHolder.squaredDistanceToNearestPlayer(), chunkHolder2.squaredDistanceToNearestPlayer())
                            .result();
                    }
                }
            );
        }

        if (this.sortPopulating && l % 4L == 2L) {
            this.sortPopulating = false;
            Collections.sort(
                this.populating,
                new Comparator<ChunkHolder>() {
                    public int compare(ChunkHolder chunkHolder, ChunkHolder chunkHolder2) {
                        return ComparisonChain.start()
                            .compare(chunkHolder.squaredDistanceToNearestPlayer(), chunkHolder2.squaredDistanceToNearestPlayer())
                            .result();
                    }
                }
            );
        }

        if (!this.loading.isEmpty()) {
            long m = System.nanoTime() + 50000000L;
            int j = 49;
            Iterator<ChunkHolder> iterator2 = this.loading.iterator();

            while (iterator2.hasNext()) {
                ChunkHolder chunkHolder3 = iterator2.next();
                if (chunkHolder3.getChunk() == null) {
                    boolean bl = chunkHolder3.hasPlayer(GENERATES_CHUNKS);
                    if (chunkHolder3.load(bl)) {
                        iterator2.remove();
                        if (chunkHolder3.populate()) {
                            this.populating.remove(chunkHolder3);
                        }

                        if (--j < 0 || System.nanoTime() > m) {
                            break;
                        }
                    }
                }
            }
        }

        if (!this.populating.isEmpty()) {
            int k = 81;
            Iterator<ChunkHolder> iterator3 = this.populating.iterator();

            while (iterator3.hasNext()) {
                ChunkHolder chunkHolder4 = iterator3.next();
                if (chunkHolder4.populate()) {
                    iterator3.remove();
                    if (--k < 0) {
                        break;
                    }
                }
            }
        }

        if (this.players.isEmpty()) {
            Dimension dimension = this.world.dimension;
            if (!dimension.hasSpawnPoint()) {
                this.world.getChunkSource().unloadAllChunks();
            }
        }
    }

    public boolean hasChunk(int i, int j) {
        long l = chunkPosToLong(i, j);
        return this.chunksByPos.get(l) != null;
    }

    @Nullable
    public ChunkHolder getChunk(int i, int j) {
        return this.chunksByPos.get(chunkPosToLong(i, j));
    }

    private ChunkHolder getOrAddChunk(int i, int j) {
        long l = chunkPosToLong(i, j);
        ChunkHolder chunkHolder = this.chunksByPos.get(l);
        if (chunkHolder == null) {
            chunkHolder = new ChunkHolder(this, i, j);
            this.chunksByPos.put(l, chunkHolder);
            this.chunks.add(chunkHolder);
            if (chunkHolder.getChunk() == null) {
                this.loading.add(chunkHolder);
            }

            if (!chunkHolder.populate()) {
                this.populating.add(chunkHolder);
            }
        }

        return chunkHolder;
    }

    public void onBlockChanged(BlockPos blockPos) {
        int i = blockPos.getX() >> 4;
        int j = blockPos.getZ() >> 4;
        ChunkHolder chunkHolder = this.getChunk(i, j);
        if (chunkHolder != null) {
            chunkHolder.onBlockChanged(blockPos.getX() & 15, blockPos.getY(), blockPos.getZ() & 15);
        }
    }

    public void addPlayer(ServerPlayerEntity serverPlayerEntity) {
        int i = (int)serverPlayerEntity.x >> 4;
        int j = (int)serverPlayerEntity.z >> 4;
        serverPlayerEntity.trackedX = serverPlayerEntity.x;
        serverPlayerEntity.trackedZ = serverPlayerEntity.z;

        for (int k = i - this.chunkViewDistance; k <= i + this.chunkViewDistance; k++) {
            for (int l = j - this.chunkViewDistance; l <= j + this.chunkViewDistance; l++) {
                this.getOrAddChunk(k, l).addPlayer(serverPlayerEntity);
            }
        }

        this.players.add(serverPlayerEntity);
        this.markNeedsSorting();
    }

    public void removePlayer(ServerPlayerEntity serverPlayerEntity) {
        int i = (int)serverPlayerEntity.trackedX >> 4;
        int j = (int)serverPlayerEntity.trackedZ >> 4;

        for (int k = i - this.chunkViewDistance; k <= i + this.chunkViewDistance; k++) {
            for (int l = j - this.chunkViewDistance; l <= j + this.chunkViewDistance; l++) {
                ChunkHolder chunkHolder = this.getChunk(k, l);
                if (chunkHolder != null) {
                    chunkHolder.removePlayer(serverPlayerEntity);
                }
            }
        }

        this.players.remove(serverPlayerEntity);
        this.markNeedsSorting();
    }

    private boolean isChunkWithinView(int i, int j, int k, int l, int m) {
        int n = i - k;
        int o = j - l;
        return n < -m || n > m ? false : o >= -m && o <= m;
    }

    public void movePlayer(ServerPlayerEntity serverPlayerEntity) {
        int i = (int)serverPlayerEntity.x >> 4;
        int j = (int)serverPlayerEntity.z >> 4;
        double d = serverPlayerEntity.trackedX - serverPlayerEntity.x;
        double e = serverPlayerEntity.trackedZ - serverPlayerEntity.z;
        double f = d * d + e * e;
        if (!(f < 64.0)) {
            int k = (int)serverPlayerEntity.trackedX >> 4;
            int l = (int)serverPlayerEntity.trackedZ >> 4;
            int m = this.chunkViewDistance;
            int n = i - k;
            int o = j - l;
            if (n != 0 || o != 0) {
                for (int p = i - m; p <= i + m; p++) {
                    for (int q = j - m; q <= j + m; q++) {
                        if (!this.isChunkWithinView(p, q, k, l, m)) {
                            this.getOrAddChunk(p, q).addPlayer(serverPlayerEntity);
                        }

                        if (!this.isChunkWithinView(p - n, q - o, i, j, m)) {
                            ChunkHolder chunkHolder = this.getChunk(p - n, q - o);
                            if (chunkHolder != null) {
                                chunkHolder.removePlayer(serverPlayerEntity);
                            }
                        }
                    }
                }

                serverPlayerEntity.trackedX = serverPlayerEntity.x;
                serverPlayerEntity.trackedZ = serverPlayerEntity.z;
                this.markNeedsSorting();
            }
        }
    }

    public boolean isChunkWithinView(ServerPlayerEntity serverPlayerEntity, int i, int j) {
        ChunkHolder chunkHolder = this.getChunk(i, j);
        return chunkHolder != null && chunkHolder.hasPlayer(serverPlayerEntity) && chunkHolder.isPopulated();
    }

    public void updateViewDistance(int i) {
        i = MathHelper.clamp(i, 3, 32);
        if (i != this.chunkViewDistance) {
            int j = i - this.chunkViewDistance;

            for (ServerPlayerEntity serverPlayerEntity : Lists.newArrayList(this.players)) {
                int k = (int)serverPlayerEntity.x >> 4;
                int l = (int)serverPlayerEntity.z >> 4;
                if (j > 0) {
                    for (int m = k - i; m <= k + i; m++) {
                        for (int n = l - i; n <= l + i; n++) {
                            ChunkHolder chunkHolder = this.getOrAddChunk(m, n);
                            if (!chunkHolder.hasPlayer(serverPlayerEntity)) {
                                chunkHolder.addPlayer(serverPlayerEntity);
                            }
                        }
                    }
                } else {
                    for (int o = k - this.chunkViewDistance; o <= k + this.chunkViewDistance; o++) {
                        for (int p = l - this.chunkViewDistance; p <= l + this.chunkViewDistance; p++) {
                            if (!this.isChunkWithinView(o, p, k, l, i)) {
                                this.getOrAddChunk(o, p).removePlayer(serverPlayerEntity);
                            }
                        }
                    }
                }
            }

            this.chunkViewDistance = i;
            this.markNeedsSorting();
        }
    }

    private void markNeedsSorting() {
        this.sortLoading = true;
        this.sortPopulating = true;
    }

    public static int getViewDistance(int i) {
        return i * 16 - 16;
    }

    private static long chunkPosToLong(int i, int j) {
        return i + 2147483647L | j + 2147483647L << 32;
    }

    public void markDirty(ChunkHolder chunkHolder) {
        this.dirty.add(chunkHolder);
    }

    public void unload(ChunkHolder chunkHolder) {
        ChunkPos chunkPos = chunkHolder.getPos();
        long l = chunkPosToLong(chunkPos.x, chunkPos.z);
        chunkHolder.updateInhabitedTime();
        this.chunksByPos.remove(l);
        this.chunks.remove(chunkHolder);
        this.dirty.remove(chunkHolder);
        this.populating.remove(chunkHolder);
        this.loading.remove(chunkHolder);
        WorldChunk worldChunk = chunkHolder.getChunk();
        if (worldChunk != null) {
            this.getWorld().getChunkSource().unloadChunk(worldChunk);
        }
    }
}

