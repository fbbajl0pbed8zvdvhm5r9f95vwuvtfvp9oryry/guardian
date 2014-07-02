package net.minecraft.server;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BlocksUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldChunkS2CPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;

class ChunkMap__ChunkHolder {
    private final List players;
    private final ChunkPos pos;
    private short[] dirtyBlocks;
    private int blocksChanged;
    private int dirtySections;
    private long lastUpdateTime;

    public ChunkMap__ChunkHolder(ChunkMap var1, int var2, int var3) {
        this.f_46746473 = var1;
        this.players = Lists.newArrayList();
        this.dirtyBlocks = new short[64];
        this.pos = new ChunkPos(var2, var3);
        var1.getWorld().chunkCache.loadChunk(var2, var3);
    }

    public void addPlayer(ServerPlayerEntity var1) {
        if (this.players.contains(var1)) {
            ChunkMap.m_09035696().debug("Failed to add player. {} already is in chunk {}, {}", var1, this.pos.x, this.pos.z);
        } else {
            if (this.players.isEmpty()) {
                this.lastUpdateTime = ChunkMap.m_13109868(this.f_46746473).getTime();
            }

            this.players.add(var1);
            var1.pendingChunks.add(this.pos);
        }
    }

    public void removePlayer(ServerPlayerEntity var1) {
        if (this.players.contains(var1)) {
            WorldChunk var2 = ChunkMap.m_13109868(this.f_46746473).getChunkAt(this.pos.x, this.pos.z);
            if (var2.isPopulated()) {
                var1.networkHandler.sendPacket(new WorldChunkS2CPacket(var2, true, 0));
            }

            this.players.remove(var1);
            var1.pendingChunks.remove(this.pos);
            if (this.players.isEmpty()) {
                long var3 = this.pos.x + 2147483647L | this.pos.z + 2147483647L << 32;
                this.updateInhabitedTime(var2);
                ChunkMap.m_37805459(this.f_46746473).remove(var3);
                ChunkMap.m_31266169(this.f_46746473).remove(this);
                if (this.blocksChanged > 0) {
                    ChunkMap.m_79544610(this.f_46746473).remove(this);
                }

                this.f_46746473.getWorld().chunkCache.unloadChunk(this.pos.x, this.pos.z);
            }
        }
    }

    public void updateInhabitedTime() {
        this.updateInhabitedTime(ChunkMap.m_13109868(this.f_46746473).getChunkAt(this.pos.x, this.pos.z));
    }

    private void updateInhabitedTime(WorldChunk var1) {
        var1.setInhabitedTime(var1.getInhabitedTime() + ChunkMap.m_13109868(this.f_46746473).getTime() - this.lastUpdateTime);
        this.lastUpdateTime = ChunkMap.m_13109868(this.f_46746473).getTime();
    }

    public void onBlockChanged(int var1, int var2, int var3) {
        if (this.blocksChanged == 0) {
            ChunkMap.m_79544610(this.f_46746473).add(this);
        }

        this.dirtySections |= 1 << (var2 >> 4);
        if (this.blocksChanged < 64) {
            short var4 = (short)(var1 << 12 | var3 << 8 | var2);

            for (int var5 = 0; var5 < this.blocksChanged; var5++) {
                if (this.dirtyBlocks[var5] == var4) {
                    return;
                }
            }

            this.dirtyBlocks[this.blocksChanged++] = var4;
        }
    }

    public void sendPacket(Packet var1) {
        for (int var2 = 0; var2 < this.players.size(); var2++) {
            ServerPlayerEntity var3 = (ServerPlayerEntity)this.players.get(var2);
            if (!var3.pendingChunks.contains(this.pos)) {
                var3.networkHandler.sendPacket(var1);
            }
        }
    }

    public void sendChanges() {
        if (this.blocksChanged != 0) {
            if (this.blocksChanged == 1) {
                int var1 = (this.dirtyBlocks[0] >> 12 & 15) + this.pos.x * 16;
                int var2 = this.dirtyBlocks[0] & 255;
                int var3 = (this.dirtyBlocks[0] >> 8 & 15) + this.pos.z * 16;
                BlockPos var4 = new BlockPos(var1, var2, var3);
                this.sendPacket(new BlockUpdateS2CPacket(ChunkMap.m_13109868(this.f_46746473), var4));
                if (ChunkMap.m_13109868(this.f_46746473).getBlockState(var4).getBlock().hasBlockEntity()) {
                    this.sendBlockEntityUpdate(ChunkMap.m_13109868(this.f_46746473).getBlockEntity(var4));
                }
            } else if (this.blocksChanged == 64) {
                int var7 = this.pos.x * 16;
                int var9 = this.pos.z * 16;
                this.sendPacket(new WorldChunkS2CPacket(ChunkMap.m_13109868(this.f_46746473).getChunkAt(this.pos.x, this.pos.z), false, this.dirtySections));

                for (int var11 = 0; var11 < 16; var11++) {
                    if ((this.dirtySections & 1 << var11) != 0) {
                        int var13 = var11 << 4;
                        List var5 = ChunkMap.m_13109868(this.f_46746473).getBlockEntities(var7, var13, var9, var7 + 16, var13 + 16, var9 + 16);

                        for (int var6 = 0; var6 < var5.size(); var6++) {
                            this.sendBlockEntityUpdate((BlockEntity)var5.get(var6));
                        }
                    }
                }
            } else {
                this.sendPacket(
                    new BlocksUpdateS2CPacket(this.blocksChanged, this.dirtyBlocks, ChunkMap.m_13109868(this.f_46746473).getChunkAt(this.pos.x, this.pos.z))
                );

                for (int var8 = 0; var8 < this.blocksChanged; var8++) {
                    int var10 = (this.dirtyBlocks[var8] >> 12 & 15) + this.pos.x * 16;
                    int var12 = this.dirtyBlocks[var8] & 255;
                    int var14 = (this.dirtyBlocks[var8] >> 8 & 15) + this.pos.z * 16;
                    BlockPos var15 = new BlockPos(var10, var12, var14);
                    if (ChunkMap.m_13109868(this.f_46746473).getBlockState(var15).getBlock().hasBlockEntity()) {
                        this.sendBlockEntityUpdate(ChunkMap.m_13109868(this.f_46746473).getBlockEntity(var15));
                    }
                }
            }

            this.blocksChanged = 0;
            this.dirtySections = 0;
        }
    }

    private void sendBlockEntityUpdate(BlockEntity var1) {
        if (var1 != null) {
            Packet var2 = var1.createUpdatePacket();
            if (var2 != null) {
                this.sendPacket(var2);
            }
        }
    }
}

