package net.minecraft.server;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkDataS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.Chunk;

class ChunkPlayerManager {
    private final List players;
    private final ChunkPos chunkPos;
    private short[] field_8887;
    private int field_8888;
    private int field_8889;
    private long field_8890;

    public ChunkPlayerManager(PlayerWorldManager var1, int var2, int var3) {
        this.playerWorldManager = var1;
        this.players = new ArrayList();
        this.field_8887 = new short[64];
        this.chunkPos = new ChunkPos(var2, var3);
        var1.getWorld().chunkCache.getOrGenerateChunk(var2, var3);
    }

    public void addPlayer(ServerPlayerEntity var1) {
        if (this.players.contains(var1)) {
            PlayerWorldManager.method_8117().debug("Failed to add player. {} already is in chunk {}, {}", var1, this.chunkPos.x, this.chunkPos.z);
        } else {
            if (this.players.isEmpty()) {
                this.field_8890 = PlayerWorldManager.getWorld(this.playerWorldManager).getLastUpdateTime();
            }

            this.players.add(var1);
            var1.loadedChunks.add(this.chunkPos);
        }
    }

    public void method_8127(ServerPlayerEntity var1) {
        if (this.players.contains(var1)) {
            Chunk var2 = PlayerWorldManager.getWorld(this.playerWorldManager).getChunk(this.chunkPos.x, this.chunkPos.z);
            if (var2.isPopulated()) {
                var1.networkHandler.sendPacket(new ChunkDataS2CPacket(var2, true, 0));
            }

            this.players.remove(var1);
            var1.loadedChunks.remove(this.chunkPos);
            if (this.players.isEmpty()) {
                long var3 = this.chunkPos.x + 2147483647L | this.chunkPos.z + 2147483647L << 32;
                this.method_8121(var2);
                PlayerWorldManager.getPlayerInstancesByIdMap(this.playerWorldManager).remove(var3);
                PlayerWorldManager.method_6063(this.playerWorldManager).remove(this);
                if (this.field_8888 > 0) {
                    PlayerWorldManager.method_2114(this.playerWorldManager).remove(this);
                }

                this.playerWorldManager.getWorld().chunkCache.scheduleUnload(this.chunkPos.x, this.chunkPos.z);
            }
        }
    }

    public void method_8118() {
        this.method_8121(PlayerWorldManager.getWorld(this.playerWorldManager).getChunk(this.chunkPos.x, this.chunkPos.z));
    }

    private void method_8121(Chunk var1) {
        var1.inhabitedTime = var1.inhabitedTime + (PlayerWorldManager.getWorld(this.playerWorldManager).getLastUpdateTime() - this.field_8890);
        this.field_8890 = PlayerWorldManager.getWorld(this.playerWorldManager).getLastUpdateTime();
    }

    public void method_8119(int var1, int var2, int var3) {
        if (this.field_8888 == 0) {
            PlayerWorldManager.method_2114(this.playerWorldManager).add(this);
        }

        this.field_8889 |= 1 << (var2 >> 4);
        if (this.field_8888 < 64) {
            short var4 = (short)(var1 << 12 | var3 << 8 | var2);

            for (int var5 = 0; var5 < this.field_8888; var5++) {
                if (this.field_8887[var5] == var4) {
                    return;
                }
            }

            this.field_8887[this.field_8888++] = var4;
        }
    }

    public void method_8122(Packet var1) {
        for (int var2 = 0; var2 < this.players.size(); var2++) {
            ServerPlayerEntity var3 = (ServerPlayerEntity)this.players.get(var2);
            if (!var3.loadedChunks.contains(this.chunkPos)) {
                var3.networkHandler.sendPacket(var1);
            }
        }
    }

    public void method_8125() {
        if (this.field_8888 != 0) {
            if (this.field_8888 == 1) {
                int var1 = this.chunkPos.x * 16 + (this.field_8887[0] >> 12 & 15);
                int var2 = this.field_8887[0] & 255;
                int var3 = this.chunkPos.z * 16 + (this.field_8887[0] >> 8 & 15);
                this.method_8122(new BlockUpdateS2CPacket(var1, var2, var3, PlayerWorldManager.getWorld(this.playerWorldManager)));
                if (PlayerWorldManager.getWorld(this.playerWorldManager).getBlock(var1, var2, var3).hasBlockEntity()) {
                    this.method_8120(PlayerWorldManager.getWorld(this.playerWorldManager).getBlockEntity(var1, var2, var3));
                }
            } else if (this.field_8888 == 64) {
                int var7 = this.chunkPos.x * 16;
                int var9 = this.chunkPos.z * 16;
                this.method_8122(
                    new ChunkDataS2CPacket(
                        PlayerWorldManager.getWorld(this.playerWorldManager).getChunk(this.chunkPos.x, this.chunkPos.z), false, this.field_8889
                    )
                );

                for (int var11 = 0; var11 < 16; var11++) {
                    if ((this.field_8889 & 1 << var11) != 0) {
                        int var4 = var11 << 4;
                        List var5 = PlayerWorldManager.getWorld(this.playerWorldManager).method_2134(var7, var4, var9, var7 + 16, var4 + 16, var9 + 16);

                        for (int var6 = 0; var6 < var5.size(); var6++) {
                            this.method_8120((BlockEntity)var5.get(var6));
                        }
                    }
                }
            } else {
                this.method_8122(
                    new ChunkDeltaUpdateS2CPacket(
                        this.field_8888, this.field_8887, PlayerWorldManager.getWorld(this.playerWorldManager).getChunk(this.chunkPos.x, this.chunkPos.z)
                    )
                );

                for (int var8 = 0; var8 < this.field_8888; var8++) {
                    int var10 = this.chunkPos.x * 16 + (this.field_8887[var8] >> 12 & 15);
                    int var12 = this.field_8887[var8] & 255;
                    int var13 = this.chunkPos.z * 16 + (this.field_8887[var8] >> 8 & 15);
                    if (PlayerWorldManager.getWorld(this.playerWorldManager).getBlock(var10, var12, var13).hasBlockEntity()) {
                        this.method_8120(PlayerWorldManager.getWorld(this.playerWorldManager).getBlockEntity(var10, var12, var13));
                    }
                }
            }

            this.field_8888 = 0;
            this.field_8889 = 0;
        }
    }

    private void method_8120(BlockEntity var1) {
        if (var1 != null) {
            Packet var2 = var1.getPacket();
            if (var2 != null) {
                this.method_8122(var2);
            }
        }
    }
}

