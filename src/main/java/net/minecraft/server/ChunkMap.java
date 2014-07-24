package net.minecraft.server;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Long2ObjectHashMap;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.dimension.Dimension;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ChunkMap {
    private static final Logger LOGGER = LogManager.getLogger();
    private final ServerWorld world;
    private final List players = Lists.newArrayList();
    private final Long2ObjectHashMap chunksByPos = new Long2ObjectHashMap();
    private final List dirty = Lists.newArrayList();
    private final List chunks = Lists.newArrayList();
    private int chunkViewDistance;
    private long lastUpdateTime;
    private final int[][] adjacentChunkCoords = new int[][]{{1, 0}, {0, 1}, {-1, 0}, {0, -1}};

    public ChunkMap(ServerWorld var1) {
        this.world = var1;
        this.updateViewDistance(var1.getServer().getPlayerManager().getChunkViewDistance());
    }

    public ServerWorld getWorld() {
        return this.world;
    }

    public void tick() {
        long var1 = this.world.getTime();
        if (var1 - this.lastUpdateTime > 8000L) {
            this.lastUpdateTime = var1;

            for (int var3 = 0; var3 < this.chunks.size(); var3++) {
                ChunkMap__ChunkHolder var4 = (ChunkMap__ChunkHolder)this.chunks.get(var3);
                var4.sendChanges();
                var4.updateInhabitedTime();
            }
        } else {
            for (int var5 = 0; var5 < this.dirty.size(); var5++) {
                ChunkMap__ChunkHolder var7 = (ChunkMap__ChunkHolder)this.dirty.get(var5);
                var7.sendChanges();
            }
        }

        this.dirty.clear();
        if (this.players.isEmpty()) {
            Dimension var6 = this.world.dimension;
            if (!var6.hasSpawnPoint()) {
                this.world.chunkCache.unloadAllChunks();
            }
        }
    }

    public boolean hasChunk(int var1, int var2) {
        long var3 = var1 + 2147483647L | var2 + 2147483647L << 32;
        return this.chunksByPos.get(var3) != null;
    }

    private ChunkMap__ChunkHolder getChunk(int var1, int var2, boolean var3) {
        long var4 = var1 + 2147483647L | var2 + 2147483647L << 32;
        ChunkMap__ChunkHolder var6 = (ChunkMap__ChunkHolder)this.chunksByPos.get(var4);
        if (var6 == null && var3) {
            var6 = new ChunkMap__ChunkHolder(this, var1, var2);
            this.chunksByPos.put(var4, var6);
            this.chunks.add(var6);
        }

        return var6;
    }

    public void onBlockChanged(BlockPos var1) {
        int var2 = var1.getX() >> 4;
        int var3 = var1.getZ() >> 4;
        ChunkMap__ChunkHolder var4 = this.getChunk(var2, var3, false);
        if (var4 != null) {
            var4.onBlockChanged(var1.getX() & 15, var1.getY(), var1.getZ() & 15);
        }
    }

    public void addPlayer(ServerPlayerEntity var1) {
        int var2 = (int)var1.x >> 4;
        int var3 = (int)var1.z >> 4;
        var1.trackedX = var1.x;
        var1.trackedZ = var1.z;

        for (int var4 = var2 - this.chunkViewDistance; var4 <= var2 + this.chunkViewDistance; var4++) {
            for (int var5 = var3 - this.chunkViewDistance; var5 <= var3 + this.chunkViewDistance; var5++) {
                this.getChunk(var4, var5, true).addPlayer(var1);
            }
        }

        this.players.add(var1);
        this.trackNewLoadedChunks(var1);
    }

    public void trackNewLoadedChunks(ServerPlayerEntity var1) {
        ArrayList var2 = Lists.newArrayList(var1.pendingChunks);
        int var3 = 0;
        int var4 = this.chunkViewDistance;
        int var5 = (int)var1.x >> 4;
        int var6 = (int)var1.z >> 4;
        int var7 = 0;
        int var8 = 0;
        ChunkPos var9 = ChunkMap__ChunkHolder.getChunkpOS(this.getChunk(var5, var6, true));
        var1.pendingChunks.clear();
        if (var2.contains(var9)) {
            var1.pendingChunks.add(var9);
        }

        for (int var10 = 1; var10 <= var4 * 2; var10++) {
            for (int var11 = 0; var11 < 2; var11++) {
                int[] var12 = this.adjacentChunkCoords[var3++ % 4];

                for (int var13 = 0; var13 < var10; var13++) {
                    var7 += var12[0];
                    var8 += var12[1];
                    var9 = ChunkMap__ChunkHolder.getChunkpOS(this.getChunk(var5 + var7, var6 + var8, true));
                    if (var2.contains(var9)) {
                        var1.pendingChunks.add(var9);
                    }
                }
            }
        }

        var3 %= 4;

        for (int var17 = 0; var17 < var4 * 2; var17++) {
            var7 += this.adjacentChunkCoords[var3][0];
            var8 += this.adjacentChunkCoords[var3][1];
            var9 = ChunkMap__ChunkHolder.getChunkpOS(this.getChunk(var5 + var7, var6 + var8, true));
            if (var2.contains(var9)) {
                var1.pendingChunks.add(var9);
            }
        }
    }

    public void removePlayer(ServerPlayerEntity var1) {
        int var2 = (int)var1.trackedX >> 4;
        int var3 = (int)var1.trackedZ >> 4;

        for (int var4 = var2 - this.chunkViewDistance; var4 <= var2 + this.chunkViewDistance; var4++) {
            for (int var5 = var3 - this.chunkViewDistance; var5 <= var3 + this.chunkViewDistance; var5++) {
                ChunkMap__ChunkHolder var6 = this.getChunk(var4, var5, false);
                if (var6 != null) {
                    var6.removePlayer(var1);
                }
            }
        }

        this.players.remove(var1);
    }

    private boolean isChunkWithinView(int var1, int var2, int var3, int var4, int var5) {
        int var6 = var1 - var3;
        int var7 = var2 - var4;
        return var6 < -var5 || var6 > var5 ? false : var7 >= -var5 && var7 <= var5;
    }

    public void movePlayer(ServerPlayerEntity var1) {
        int var2 = (int)var1.x >> 4;
        int var3 = (int)var1.z >> 4;
        double var4 = var1.trackedX - var1.x;
        double var6 = var1.trackedZ - var1.z;
        double var8 = var4 * var4 + var6 * var6;
        if (!(var8 < 64.0)) {
            int var10 = (int)var1.trackedX >> 4;
            int var11 = (int)var1.trackedZ >> 4;
            int var12 = this.chunkViewDistance;
            int var13 = var2 - var10;
            int var14 = var3 - var11;
            if (var13 != 0 || var14 != 0) {
                for (int var15 = var2 - var12; var15 <= var2 + var12; var15++) {
                    for (int var16 = var3 - var12; var16 <= var3 + var12; var16++) {
                        if (!this.isChunkWithinView(var15, var16, var10, var11, var12)) {
                            this.getChunk(var15, var16, true).addPlayer(var1);
                        }

                        if (!this.isChunkWithinView(var15 - var13, var16 - var14, var2, var3, var12)) {
                            ChunkMap__ChunkHolder var17 = this.getChunk(var15 - var13, var16 - var14, false);
                            if (var17 != null) {
                                var17.removePlayer(var1);
                            }
                        }
                    }
                }

                this.trackNewLoadedChunks(var1);
                var1.trackedX = var1.x;
                var1.trackedZ = var1.z;
            }
        }
    }

    public boolean isChunkWithinView(ServerPlayerEntity var1, int var2, int var3) {
        ChunkMap__ChunkHolder var4 = this.getChunk(var2, var3, false);
        return var4 != null && ChunkMap__ChunkHolder.getPlayers(var4).contains(var1) && !var1.pendingChunks.contains(ChunkMap__ChunkHolder.getChunkpOS(var4));
    }

    public void updateViewDistance(int var1) {
        var1 = MathHelper.clamp(var1, 3, 32);
        if (var1 != this.chunkViewDistance) {
            int var2 = var1 - this.chunkViewDistance;

            for (ServerPlayerEntity var5 : Lists.newArrayList(this.players)) {
                int var6 = (int)var5.x >> 4;
                int var7 = (int)var5.z >> 4;
                if (var2 > 0) {
                    for (int var12 = var6 - var1; var12 <= var6 + var1; var12++) {
                        for (int var13 = var7 - var1; var13 <= var7 + var1; var13++) {
                            ChunkMap__ChunkHolder var10 = this.getChunk(var12, var13, true);
                            if (!ChunkMap__ChunkHolder.getPlayers(var10).contains(var5)) {
                                var10.addPlayer(var5);
                            }
                        }
                    }
                } else {
                    for (int var8 = var6 - this.chunkViewDistance; var8 <= var6 + this.chunkViewDistance; var8++) {
                        for (int var9 = var7 - this.chunkViewDistance; var9 <= var7 + this.chunkViewDistance; var9++) {
                            if (!this.isChunkWithinView(var8, var9, var6, var7, var1)) {
                                this.getChunk(var8, var9, true).removePlayer(var5);
                            }
                        }
                    }
                }
            }

            this.chunkViewDistance = var1;
        }
    }

    public static int getViewDistance(int var0) {
        return var0 * 16 - 16;
    }
}

