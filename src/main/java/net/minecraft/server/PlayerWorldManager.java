package net.minecraft.server;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.collection.LongObjectStorage;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.dimension.Dimension;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PlayerWorldManager {
    private static final Logger LOGGER = LogManager.getLogger();
    private final ServerWorld world;
    private final List players = Lists.newArrayList();
    private final LongObjectStorage playerInstancesById = new LongObjectStorage();
    private final List field_2792 = Lists.newArrayList();
    private final List playerInstances = Lists.newArrayList();
    private int viewDistance;
    private long field_6726;
    private final int[][] field_2794 = new int[][]{{1, 0}, {0, 1}, {-1, 0}, {0, -1}};

    public PlayerWorldManager(ServerWorld var1) {
        this.world = var1;
        this.applyViewDistance(var1.getServer().getPlayerManager().getViewDistance());
    }

    public ServerWorld getWorld() {
        return this.world;
    }

    public void method_2111() {
        long var1 = this.world.getLastUpdateTime();
        if (var1 - this.field_6726 > 8000L) {
            this.field_6726 = var1;

            for (int var3 = 0; var3 < this.playerInstances.size(); var3++) {
                ChunkPlayerManager var4 = (ChunkPlayerManager)this.playerInstances.get(var3);
                var4.method_8125();
                var4.method_8118();
            }
        } else {
            for (int var5 = 0; var5 < this.field_2792.size(); var5++) {
                ChunkPlayerManager var7 = (ChunkPlayerManager)this.field_2792.get(var5);
                var7.method_8125();
            }
        }

        this.field_2792.clear();
        if (this.players.isEmpty()) {
            Dimension var6 = this.world.dimension;
            if (!var6.containsWorldSpawn()) {
                this.world.chunkCache.unloadAll();
            }
        }
    }

    public boolean method_8116(int var1, int var2) {
        long var3 = var1 + 2147483647L | var2 + 2147483647L << 32;
        return this.playerInstancesById.get(var3) != null;
    }

    private ChunkPlayerManager method_2107(int var1, int var2, boolean var3) {
        long var4 = var1 + 2147483647L | var2 + 2147483647L << 32;
        ChunkPlayerManager var6 = (ChunkPlayerManager)this.playerInstancesById.get(var4);
        if (var6 == null && var3) {
            var6 = new ChunkPlayerManager(this, var1, var2);
            this.playerInstancesById.set(var4, var6);
            this.playerInstances.add(var6);
        }

        return var6;
    }

    public void method_10748(BlockPos var1) {
        int var2 = var1.getX() >> 4;
        int var3 = var1.getZ() >> 4;
        ChunkPlayerManager var4 = this.method_2107(var2, var3, false);
        if (var4 != null) {
            var4.method_8119(var1.getX() & 15, var1.getY(), var1.getZ() & 15);
        }
    }

    public void method_2109(ServerPlayerEntity var1) {
        int var2 = (int)var1.x >> 4;
        int var3 = (int)var1.z >> 4;
        var1.serverPosX = var1.x;
        var1.serverPosZ = var1.z;

        for (int var4 = var2 - this.viewDistance; var4 <= var2 + this.viewDistance; var4++) {
            for (int var5 = var3 - this.viewDistance; var5 <= var3 + this.viewDistance; var5++) {
                this.method_2107(var4, var5, true).addPlayer(var1);
            }
        }

        this.players.add(var1);
        this.method_2113(var1);
    }

    public void method_2113(ServerPlayerEntity var1) {
        ArrayList var2 = Lists.newArrayList(var1.loadedChunks);
        int var3 = 0;
        int var4 = this.viewDistance;
        int var5 = (int)var1.x >> 4;
        int var6 = (int)var1.z >> 4;
        int var7 = 0;
        int var8 = 0;
        ChunkPos var9 = ChunkPlayerManager.method_8123(this.method_2107(var5, var6, true));
        var1.loadedChunks.clear();
        if (var2.contains(var9)) {
            var1.loadedChunks.add(var9);
        }

        for (int var10 = 1; var10 <= var4 * 2; var10++) {
            for (int var11 = 0; var11 < 2; var11++) {
                int[] var12 = this.field_2794[var3++ % 4];

                for (int var13 = 0; var13 < var10; var13++) {
                    var7 += var12[0];
                    var8 += var12[1];
                    var9 = ChunkPlayerManager.method_8123(this.method_2107(var5 + var7, var6 + var8, true));
                    if (var2.contains(var9)) {
                        var1.loadedChunks.add(var9);
                    }
                }
            }
        }

        var3 %= 4;

        for (int var17 = 0; var17 < var4 * 2; var17++) {
            var7 += this.field_2794[var3][0];
            var8 += this.field_2794[var3][1];
            var9 = ChunkPlayerManager.method_8123(this.method_2107(var5 + var7, var6 + var8, true));
            if (var2.contains(var9)) {
                var1.loadedChunks.add(var9);
            }
        }
    }

    public void method_2115(ServerPlayerEntity var1) {
        int var2 = (int)var1.serverPosX >> 4;
        int var3 = (int)var1.serverPosZ >> 4;

        for (int var4 = var2 - this.viewDistance; var4 <= var2 + this.viewDistance; var4++) {
            for (int var5 = var3 - this.viewDistance; var5 <= var3 + this.viewDistance; var5++) {
                ChunkPlayerManager var6 = this.method_2107(var4, var5, false);
                if (var6 != null) {
                    var6.method_8127(var1);
                }
            }
        }

        this.players.remove(var1);
    }

    private boolean method_2106(int var1, int var2, int var3, int var4, int var5) {
        int var6 = var1 - var3;
        int var7 = var2 - var4;
        return var6 < -var5 || var6 > var5 ? false : var7 >= -var5 && var7 <= var5;
    }

    public void method_2116(ServerPlayerEntity var1) {
        int var2 = (int)var1.x >> 4;
        int var3 = (int)var1.z >> 4;
        double var4 = var1.serverPosX - var1.x;
        double var6 = var1.serverPosZ - var1.z;
        double var8 = var4 * var4 + var6 * var6;
        if (!(var8 < 64.0)) {
            int var10 = (int)var1.serverPosX >> 4;
            int var11 = (int)var1.serverPosZ >> 4;
            int var12 = this.viewDistance;
            int var13 = var2 - var10;
            int var14 = var3 - var11;
            if (var13 != 0 || var14 != 0) {
                for (int var15 = var2 - var12; var15 <= var2 + var12; var15++) {
                    for (int var16 = var3 - var12; var16 <= var3 + var12; var16++) {
                        if (!this.method_2106(var15, var16, var10, var11, var12)) {
                            this.method_2107(var15, var16, true).addPlayer(var1);
                        }

                        if (!this.method_2106(var15 - var13, var16 - var14, var2, var3, var12)) {
                            ChunkPlayerManager var17 = this.method_2107(var15 - var13, var16 - var14, false);
                            if (var17 != null) {
                                var17.method_8127(var1);
                            }
                        }
                    }
                }

                this.method_2113(var1);
                var1.serverPosX = var1.x;
                var1.serverPosZ = var1.z;
            }
        }
    }

    public boolean method_2110(ServerPlayerEntity var1, int var2, int var3) {
        ChunkPlayerManager var4 = this.method_2107(var2, var3, false);
        return var4 != null && ChunkPlayerManager.method_8126(var4).contains(var1) && !var1.loadedChunks.contains(ChunkPlayerManager.method_8123(var4));
    }

    public void applyViewDistance(int var1) {
        var1 = MathHelper.clamp(var1, 3, 32);
        if (var1 != this.viewDistance) {
            int var2 = var1 - this.viewDistance;

            for (ServerPlayerEntity var5 : Lists.newArrayList(this.players)) {
                int var6 = (int)var5.x >> 4;
                int var7 = (int)var5.z >> 4;
                if (var2 > 0) {
                    for (int var12 = var6 - var1; var12 <= var6 + var1; var12++) {
                        for (int var13 = var7 - var1; var13 <= var7 + var1; var13++) {
                            ChunkPlayerManager var10 = this.method_2107(var12, var13, true);
                            if (!ChunkPlayerManager.method_8126(var10).contains(var5)) {
                                var10.addPlayer(var5);
                            }
                        }
                    }
                } else {
                    for (int var8 = var6 - this.viewDistance; var8 <= var6 + this.viewDistance; var8++) {
                        for (int var9 = var7 - this.viewDistance; var9 <= var7 + this.viewDistance; var9++) {
                            if (!this.method_2106(var8, var9, var6, var7, var1)) {
                                this.method_2107(var8, var9, true).method_8127(var5);
                            }
                        }
                    }
                }
            }

            this.viewDistance = var1;
        }
    }

    public static int method_2104(int var0) {
        return var0 * 16 - 16;
    }
}

