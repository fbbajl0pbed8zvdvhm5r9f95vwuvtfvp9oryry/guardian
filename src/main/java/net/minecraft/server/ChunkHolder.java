package net.minecraft.server;

import com.google.common.base.Predicate;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BlocksUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ForgetWorldChunkS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldChunkS2CPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ChunkHolder {
    private static final Logger LOGGER = LogManager.getLogger();
    private final ChunkMap chunkMap;
    private final List<ServerPlayerEntity> players = Lists.newArrayList();
    private final ChunkPos pos;
    private final short[] dirtyBlocks = new short[64];
    @Nullable
    private WorldChunk chunk;
    private int blocksChanged;
    private int dirtySections;
    private long lastUpdateTime;
    private boolean populated;

    public ChunkHolder(ChunkMap chunkMap, int i, int j) {
        this.chunkMap = chunkMap;
        this.pos = new ChunkPos(i, j);
        this.chunk = chunkMap.getWorld().getChunkSource().getGeneratedChunk(i, j);
    }

    public ChunkPos getPos() {
        return this.pos;
    }

    public void addPlayer(ServerPlayerEntity serverPlayerEntity) {
        if (this.players.contains(serverPlayerEntity)) {
            LOGGER.debug("Failed to add player. {} already is in chunk {}, {}", serverPlayerEntity, this.pos.x, this.pos.z);
        } else {
            if (this.players.isEmpty()) {
                this.lastUpdateTime = this.chunkMap.getWorld().getTime();
            }

            this.players.add(serverPlayerEntity);
            if (this.populated) {
                this.sendChunk(serverPlayerEntity);
            }
        }
    }

    public void removePlayer(ServerPlayerEntity serverPlayerEntity) {
        if (this.players.contains(serverPlayerEntity)) {
            if (this.populated) {
                serverPlayerEntity.networkHandler.sendPacket(new ForgetWorldChunkS2CPacket(this.pos.x, this.pos.z));
            }

            this.players.remove(serverPlayerEntity);
            if (this.players.isEmpty()) {
                this.chunkMap.unload(this);
            }
        }
    }

    public boolean load(boolean bl) {
        if (this.chunk != null) {
            return true;
        }

        if (bl) {
            this.chunk = this.chunkMap.getWorld().getChunkSource().getChunk(this.pos.x, this.pos.z);
        } else {
            this.chunk = this.chunkMap.getWorld().getChunkSource().getGeneratedChunk(this.pos.x, this.pos.z);
        }

        return this.chunk != null;
    }

    public boolean populate() {
        if (this.populated) {
            return true;
        }

        if (this.chunk == null) {
            return false;
        }

        if (!this.chunk.isPopulated()) {
            return false;
        }

        this.blocksChanged = 0;
        this.dirtySections = 0;
        this.populated = true;
        List<BlockEntity> list = Lists.newArrayList(
            this.chunkMap.getWorld().getBlockEntities(this.pos.x * 16, 0, this.pos.z * 16, this.pos.x * 16 + 16, 256, this.pos.z * 16 + 16)
        );
        WorldChunkS2CPacket worldChunkS2CPacket = new WorldChunkS2CPacket(this.chunk, true, 65535);

        for (ServerPlayerEntity serverPlayerEntity : this.players) {
            serverPlayerEntity.networkHandler.sendPacket(worldChunkS2CPacket);

            for (BlockEntity blockEntity : list) {
                Packet<?> packet = blockEntity.createUpdatePacket();
                if (packet != null) {
                    serverPlayerEntity.networkHandler.sendPacket(packet);
                }
            }

            this.chunkMap.getWorld().getEntityMap().addPlayer(serverPlayerEntity, this.chunk);
        }

        return true;
    }

    public void sendChunk(ServerPlayerEntity serverPlayerEntity) {
        if (this.populated) {
            serverPlayerEntity.networkHandler.sendPacket(new WorldChunkS2CPacket(this.chunk, true, 65535));

            for (BlockEntity blockEntity : this.chunkMap
                .getWorld()
                .getBlockEntities(this.pos.x * 16, 0, this.pos.z * 16, this.pos.x * 16 + 16, 256, this.pos.z * 16 + 16)) {
                Packet<?> packet = blockEntity.createUpdatePacket();
                if (packet != null) {
                    serverPlayerEntity.networkHandler.sendPacket(packet);
                }
            }

            this.chunkMap.getWorld().getEntityMap().addPlayer(serverPlayerEntity, this.chunk);
        }
    }

    public void updateInhabitedTime() {
        if (this.chunk != null) {
            this.chunk.setInhabitedTime(this.chunk.getInhabitedTime() + this.chunkMap.getWorld().getTime() - this.lastUpdateTime);
        }

        this.lastUpdateTime = this.chunkMap.getWorld().getTime();
    }

    public void onBlockChanged(int i, int j, int k) {
        if (this.populated) {
            if (this.blocksChanged == 0) {
                this.chunkMap.markDirty(this);
            }

            this.dirtySections |= 1 << (j >> 4);
            if (this.blocksChanged < 64) {
                short s = (short)(i << 12 | k << 8 | j);

                for (int l = 0; l < this.blocksChanged; l++) {
                    if (this.dirtyBlocks[l] == s) {
                        return;
                    }
                }

                this.dirtyBlocks[this.blocksChanged++] = s;
            }
        }
    }

    public void sendPacket(Packet<?> packet) {
        if (this.populated) {
            for (int i = 0; i < this.players.size(); i++) {
                this.players.get(i).networkHandler.sendPacket(packet);
            }
        }
    }

    public void sendChanges() {
        if (this.populated && this.chunk != null) {
            if (this.blocksChanged != 0) {
                if (this.blocksChanged == 1) {
                    int i = (this.dirtyBlocks[0] >> 12 & 15) + this.pos.x * 16;
                    int j = this.dirtyBlocks[0] & 255;
                    int k = (this.dirtyBlocks[0] >> 8 & 15) + this.pos.z * 16;
                    BlockPos blockPos = new BlockPos(i, j, k);
                    this.sendPacket(new BlockUpdateS2CPacket(this.chunkMap.getWorld(), blockPos));
                    if (this.chunkMap.getWorld().getBlockState(blockPos).getBlock().hasBlockEntity()) {
                        this.sendBlockEntityUpdate(this.chunkMap.getWorld().getBlockEntity(blockPos));
                    }
                } else if (this.blocksChanged == 64) {
                    int l = this.pos.x * 16;
                    int m = this.pos.z * 16;
                    this.sendPacket(new WorldChunkS2CPacket(this.chunk, false, this.dirtySections));

                    for (int n = 0; n < 16; n++) {
                        if ((this.dirtySections & 1 << n) != 0) {
                            int o = n << 4;
                            List<BlockEntity> list = this.chunkMap.getWorld().getBlockEntities(l, o, m, l + 16, o + 16, m + 16);

                            for (int p = 0; p < list.size(); p++) {
                                this.sendBlockEntityUpdate(list.get(p));
                            }
                        }
                    }
                } else {
                    this.sendPacket(new BlocksUpdateS2CPacket(this.blocksChanged, this.dirtyBlocks, this.chunk));

                    for (int q = 0; q < this.blocksChanged; q++) {
                        int r = (this.dirtyBlocks[q] >> 12 & 15) + this.pos.x * 16;
                        int s = this.dirtyBlocks[q] & 255;
                        int t = (this.dirtyBlocks[q] >> 8 & 15) + this.pos.z * 16;
                        BlockPos blockPos2 = new BlockPos(r, s, t);
                        if (this.chunkMap.getWorld().getBlockState(blockPos2).getBlock().hasBlockEntity()) {
                            this.sendBlockEntityUpdate(this.chunkMap.getWorld().getBlockEntity(blockPos2));
                        }
                    }
                }

                this.blocksChanged = 0;
                this.dirtySections = 0;
            }
        }
    }

    private void sendBlockEntityUpdate(@Nullable BlockEntity blockEntity) {
        if (blockEntity != null) {
            Packet<?> packet = blockEntity.createUpdatePacket();
            if (packet != null) {
                this.sendPacket(packet);
            }
        }
    }

    public boolean hasPlayer(ServerPlayerEntity serverPlayerEntity) {
        return this.players.contains(serverPlayerEntity);
    }

    public boolean hasPlayer(Predicate<ServerPlayerEntity> predicate) {
        return Iterables.tryFind(this.players, predicate).isPresent();
    }

    public boolean hasPlayer(double d, Predicate<ServerPlayerEntity> predicate) {
        int i = 0;

        for (int j = this.players.size(); i < j; i++) {
            ServerPlayerEntity serverPlayerEntity = this.players.get(i);
            if (predicate.apply(serverPlayerEntity) && this.pos.squaredDistanceTo(serverPlayerEntity) < d * d) {
                return true;
            }
        }

        return false;
    }

    public boolean isPopulated() {
        return this.populated;
    }

    @Nullable
    public WorldChunk getChunk() {
        return this.chunk;
    }

    public double squaredDistanceToNearestPlayer() {
        double d = Double.MAX_VALUE;

        for (ServerPlayerEntity serverPlayerEntity : this.players) {
            double e = this.pos.squaredDistanceTo(serverPlayerEntity);
            if (e < d) {
                d = e;
            }
        }

        return d;
    }
}

