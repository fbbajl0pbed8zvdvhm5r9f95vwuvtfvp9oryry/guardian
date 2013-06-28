package net.minecraft.server;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkBlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkUpdateS2CPacket;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.Chunk;

class class_793 {
    private final List field_2796;
    private final ChunkPos field_2797;
    private short[] field_2798;
    private int field_2799;
    private int field_2800;
    private long field_6727;

    public class_793(PlayerWorldManager var1, int var2, int var3) {
        this.field_2795 = var1;
        this.field_2796 = new ArrayList();
        this.field_2798 = new short[64];
        this.field_2797 = new ChunkPos(var2, var3);
        var1.getWorld().chunkCache.getOrGenerateChunk(var2, var3);
    }

    public void method_2122(ServerPlayerEntity var1) {
        if (this.field_2796.contains(var1)) {
            throw new IllegalStateException("Failed to add player. " + var1 + " already is in chunk " + this.field_2797.x + ", " + this.field_2797.z);
        }

        if (this.field_2796.isEmpty()) {
            this.field_6727 = PlayerWorldManager.getWorld(this.field_2795).getLastUpdateTime();
        }

        this.field_2796.add(var1);
        var1.loadedChunks.add(this.field_2797);
    }

    public void method_2124(ServerPlayerEntity var1) {
        if (this.field_2796.contains(var1)) {
            Chunk var2 = PlayerWorldManager.getWorld(this.field_2795).getChunk(this.field_2797.x, this.field_2797.z);
            var1.field_2823.sendPacket(new ChunkUpdateS2CPacket(var2, true, 0));
            this.field_2796.remove(var1);
            var1.loadedChunks.remove(this.field_2797);
            if (this.field_2796.isEmpty()) {
                long var3 = this.field_2797.x + 2147483647L | this.field_2797.z + 2147483647L << 32;
                this.method_6065(var2);
                PlayerWorldManager.getPlayerInstancesByIdMap(this.field_2795).remove(var3);
                PlayerWorldManager.method_6063(this.field_2795).remove(this);
                if (this.field_2799 > 0) {
                    PlayerWorldManager.method_2114(this.field_2795).remove(this);
                }

                this.field_2795.getWorld().chunkCache.scheduleUnload(this.field_2797.x, this.field_2797.z);
            }
        }
    }

    public void method_6064() {
        this.method_6065(PlayerWorldManager.getWorld(this.field_2795).getChunk(this.field_2797.x, this.field_2797.z));
    }

    private void method_6065(Chunk var1) {
        var1.inhabitedTime = var1.inhabitedTime + (PlayerWorldManager.getWorld(this.field_2795).getLastUpdateTime() - this.field_6727);
        this.field_6727 = PlayerWorldManager.getWorld(this.field_2795).getLastUpdateTime();
    }

    public void method_2118(int var1, int var2, int var3) {
        if (this.field_2799 == 0) {
            PlayerWorldManager.method_2114(this.field_2795).add(this);
        }

        this.field_2800 |= 1 << (var2 >> 4);
        if (this.field_2799 < 64) {
            short var4 = (short)(var1 << 12 | var3 << 8 | var2);

            for (int var5 = 0; var5 < this.field_2799; var5++) {
                if (this.field_2798[var5] == var4) {
                    return;
                }
            }

            this.field_2798[this.field_2799++] = var4;
        }
    }

    public void method_2120(Packet var1) {
        for (int var2 = 0; var2 < this.field_2796.size(); var2++) {
            ServerPlayerEntity var3 = (ServerPlayerEntity)this.field_2796.get(var2);
            if (!var3.loadedChunks.contains(this.field_2797)) {
                var3.field_2823.sendPacket(var1);
            }
        }
    }

    public void method_2117() {
        if (this.field_2799 != 0) {
            if (this.field_2799 == 1) {
                int var1 = this.field_2797.x * 16 + (this.field_2798[0] >> 12 & 15);
                int var2 = this.field_2798[0] & 255;
                int var3 = this.field_2797.z * 16 + (this.field_2798[0] >> 8 & 15);
                this.method_2120(new BlockUpdateS2CPacket(var1, var2, var3, PlayerWorldManager.getWorld(this.field_2795)));
                if (PlayerWorldManager.getWorld(this.field_2795).hasBlockEntity(var1, var2, var3)) {
                    this.method_2119(PlayerWorldManager.getWorld(this.field_2795).getBlockEntity(var1, var2, var3));
                }
            } else if (this.field_2799 == 64) {
                int var7 = this.field_2797.x * 16;
                int var9 = this.field_2797.z * 16;
                this.method_2120(
                    new ChunkUpdateS2CPacket(
                        PlayerWorldManager.getWorld(this.field_2795).getChunk(this.field_2797.x, this.field_2797.z), false, this.field_2800
                    )
                );

                for (int var11 = 0; var11 < 16; var11++) {
                    if ((this.field_2800 & 1 << var11) != 0) {
                        int var4 = var11 << 4;
                        List var5 = PlayerWorldManager.getWorld(this.field_2795).method_2134(var7, var4, var9, var7 + 16, var4 + 16, var9 + 16);

                        for (int var6 = 0; var6 < var5.size(); var6++) {
                            this.method_2119((BlockEntity)var5.get(var6));
                        }
                    }
                }
            } else {
                this.method_2120(
                    new ChunkBlockUpdateS2CPacket(
                        this.field_2797.x, this.field_2797.z, this.field_2798, this.field_2799, PlayerWorldManager.getWorld(this.field_2795)
                    )
                );

                for (int var8 = 0; var8 < this.field_2799; var8++) {
                    int var10 = this.field_2797.x * 16 + (this.field_2798[var8] >> 12 & 15);
                    int var12 = this.field_2798[var8] & 255;
                    int var13 = this.field_2797.z * 16 + (this.field_2798[var8] >> 8 & 15);
                    if (PlayerWorldManager.getWorld(this.field_2795).hasBlockEntity(var10, var12, var13)) {
                        this.method_2119(PlayerWorldManager.getWorld(this.field_2795).getBlockEntity(var10, var12, var13));
                    }
                }
            }

            this.field_2799 = 0;
            this.field_2800 = 0;
        }
    }

    private void method_2119(BlockEntity var1) {
        if (var1 != null) {
            Packet var2 = var1.getPacket();
            if (var2 != null) {
                this.method_2120(var2);
            }
        }
    }
}

