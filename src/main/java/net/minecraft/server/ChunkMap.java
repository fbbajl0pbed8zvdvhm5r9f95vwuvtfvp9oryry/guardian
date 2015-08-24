package net.minecraft.server;

import com.google.common.collect.AbstractIterator;
import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BlocksUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ForgetWorldChunkS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldChunkS2CPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Long2ObjectHashMap;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.dimension.Dimension;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ChunkMap {
    private static final Logger LOGGER = LogManager.getLogger();
    private final ServerWorld world;
    private final List<ServerPlayerEntity> players = Lists.newArrayList();
    private final Long2ObjectHashMap<ChunkMap.ChunkHolder> chunksByPos = new Long2ObjectHashMap<>();
    private final List<ChunkMap.ChunkHolder> dirty = Lists.newArrayList();
    private final List<ChunkMap.ChunkHolder> chunks = Lists.newArrayList();
    private int chunkViewDistance;
    private long lastUpdateTime;
    private final int[][] adjacentChunkCoords = new int[][]{{1, 0}, {0, 1}, {-1, 0}, {0, -1}};

    public ChunkMap(ServerWorld serverWorld) {
        this.world = serverWorld;
        this.updateViewDistance(serverWorld.getServer().getPlayerManager().getChunkViewDistance());
    }

    public ServerWorld getWorld() {
        return this.world;
    }

    public Iterator<WorldChunk> getTickingChunks() {
        final Iterator<ChunkMap.ChunkHolder> iterator = this.chunks.iterator();
        return new AbstractIterator<WorldChunk>() {
            protected WorldChunk computeNext() {
                label29:
                while (iterator.hasNext()) {
                    ChunkMap.ChunkHolder chunkHolder = iterator.next();
                    WorldChunk worldChunk = ChunkMap.this.world.getChunkAt(chunkHolder.pos.x, chunkHolder.pos.z);
                    if (!worldChunk.isLightPopulated() && worldChunk.isTerrainPopulated()) {
                        return worldChunk;
                    }

                    if (!worldChunk.hasTicked()) {
                        return worldChunk;
                    }

                    Iterator iteratorx = chunkHolder.players.iterator();

                    ServerPlayerEntity serverPlayerEntity;
                    do {
                        if (!iteratorx.hasNext()) {
                            continue label29;
                        }

                        serverPlayerEntity = (ServerPlayerEntity)iteratorx.next();
                    } while (!(chunkHolder.pos.squaredDistanceTo(serverPlayerEntity) < 16384.0));

                    return worldChunk;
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
                ChunkMap.ChunkHolder chunkHolder = this.chunks.get(i);
                chunkHolder.sendChanges();
                chunkHolder.updateInhabitedTime();
            }
        } else {
            for (int j = 0; j < this.dirty.size(); j++) {
                ChunkMap.ChunkHolder chunkHolder2 = this.dirty.get(j);
                chunkHolder2.sendChanges();
            }
        }

        this.dirty.clear();
        if (this.players.isEmpty()) {
            Dimension dimension = this.world.dimension;
            if (!dimension.hasSpawnPoint()) {
                this.world.chunkCache.unloadAllChunks();
            }
        }
    }

    public boolean hasChunk(int i, int j) {
        long l = i + 2147483647L | j + 2147483647L << 32;
        return this.chunksByPos.get(l) != null;
    }

    private ChunkMap.ChunkHolder getChunk(int i, int j, boolean bl) {
        long l = i + 2147483647L | j + 2147483647L << 32;
        ChunkMap.ChunkHolder chunkHolder = this.chunksByPos.get(l);
        if (chunkHolder == null && bl) {
            chunkHolder = new ChunkMap.ChunkHolder(i, j);
            this.chunksByPos.put(l, chunkHolder);
            this.chunks.add(chunkHolder);
        }

        return chunkHolder;
    }

    public void onBlockChanged(BlockPos blockPos) {
        int i = blockPos.getX() >> 4;
        int j = blockPos.getZ() >> 4;
        ChunkMap.ChunkHolder chunkHolder = this.getChunk(i, j, false);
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
                this.getChunk(k, l, true).addPlayer(serverPlayerEntity);
            }
        }

        this.players.add(serverPlayerEntity);
        this.trackNewLoadedChunks(serverPlayerEntity);
    }

    public void trackNewLoadedChunks(ServerPlayerEntity serverPlayerEntity) {
        List<ChunkPos> list = Lists.newArrayList(serverPlayerEntity.pendingChunks);
        int i = 0;
        int j = this.chunkViewDistance;
        int k = (int)serverPlayerEntity.x >> 4;
        int l = (int)serverPlayerEntity.z >> 4;
        int m = 0;
        int n = 0;
        ChunkPos chunkPos = this.getChunk(k, l, true).pos;
        serverPlayerEntity.pendingChunks.clear();
        if (list.contains(chunkPos)) {
            serverPlayerEntity.pendingChunks.add(chunkPos);
        }

        for (int o = 1; o <= j * 2; o++) {
            for (int p = 0; p < 2; p++) {
                int[] is = this.adjacentChunkCoords[i++ % 4];

                for (int q = 0; q < o; q++) {
                    m += is[0];
                    n += is[1];
                    chunkPos = this.getChunk(k + m, l + n, true).pos;
                    if (list.contains(chunkPos)) {
                        serverPlayerEntity.pendingChunks.add(chunkPos);
                    }
                }
            }
        }

        i %= 4;

        for (int r = 0; r < j * 2; r++) {
            m += this.adjacentChunkCoords[i][0];
            n += this.adjacentChunkCoords[i][1];
            chunkPos = this.getChunk(k + m, l + n, true).pos;
            if (list.contains(chunkPos)) {
                serverPlayerEntity.pendingChunks.add(chunkPos);
            }
        }
    }

    public void removePlayer(ServerPlayerEntity serverPlayerEntity) {
        int i = (int)serverPlayerEntity.trackedX >> 4;
        int j = (int)serverPlayerEntity.trackedZ >> 4;

        for (int k = i - this.chunkViewDistance; k <= i + this.chunkViewDistance; k++) {
            for (int l = j - this.chunkViewDistance; l <= j + this.chunkViewDistance; l++) {
                ChunkMap.ChunkHolder chunkHolder = this.getChunk(k, l, false);
                if (chunkHolder != null) {
                    chunkHolder.removePlayer(serverPlayerEntity);
                }
            }
        }

        this.players.remove(serverPlayerEntity);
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
                            this.getChunk(p, q, true).addPlayer(serverPlayerEntity);
                        }

                        if (!this.isChunkWithinView(p - n, q - o, i, j, m)) {
                            ChunkMap.ChunkHolder chunkHolder = this.getChunk(p - n, q - o, false);
                            if (chunkHolder != null) {
                                chunkHolder.removePlayer(serverPlayerEntity);
                            }
                        }
                    }
                }

                this.trackNewLoadedChunks(serverPlayerEntity);
                serverPlayerEntity.trackedX = serverPlayerEntity.x;
                serverPlayerEntity.trackedZ = serverPlayerEntity.z;
            }
        }
    }

    public boolean isChunkWithinView(ServerPlayerEntity serverPlayerEntity, int i, int j) {
        ChunkMap.ChunkHolder chunkHolder = this.getChunk(i, j, false);
        return chunkHolder != null && chunkHolder.players.contains(serverPlayerEntity) && !serverPlayerEntity.pendingChunks.contains(chunkHolder.pos);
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
                            ChunkMap.ChunkHolder chunkHolder = this.getChunk(m, n, true);
                            if (!chunkHolder.players.contains(serverPlayerEntity)) {
                                chunkHolder.addPlayer(serverPlayerEntity);
                            }
                        }
                    }
                } else {
                    for (int o = k - this.chunkViewDistance; o <= k + this.chunkViewDistance; o++) {
                        for (int p = l - this.chunkViewDistance; p <= l + this.chunkViewDistance; p++) {
                            if (!this.isChunkWithinView(o, p, k, l, i)) {
                                this.getChunk(o, p, true).removePlayer(serverPlayerEntity);
                            }
                        }
                    }
                }
            }

            this.chunkViewDistance = i;
        }
    }

    public static int getViewDistance(int i) {
        return i * 16 - 16;
    }

    class ChunkHolder {
        private final List<ServerPlayerEntity> players = Lists.newArrayList();
        private final ChunkPos pos;
        private final short[] dirtyBlocks = new short[64];
        private int blocksChanged;
        private int dirtySections;
        private long lastUpdateTime;

        public ChunkHolder(int i, int j) {
            this.pos = new ChunkPos(i, j);
            ChunkMap.this.getWorld().chunkCache.loadChunk(i, j);
        }

        public void addPlayer(ServerPlayerEntity serverPlayerEntity) {
            if (this.players.contains(serverPlayerEntity)) {
                ChunkMap.LOGGER.debug("Failed to add player. {} already is in chunk {}, {}", serverPlayerEntity, this.pos.x, this.pos.z);
            } else {
                if (this.players.isEmpty()) {
                    this.lastUpdateTime = ChunkMap.this.world.getTime();
                }

                this.players.add(serverPlayerEntity);
                serverPlayerEntity.pendingChunks.add(this.pos);
            }
        }

        public void removePlayer(ServerPlayerEntity serverPlayerEntity) {
            if (this.players.contains(serverPlayerEntity)) {
                WorldChunk worldChunk = ChunkMap.this.world.getChunkAt(this.pos.x, this.pos.z);
                if (worldChunk.isPopulated()) {
                    serverPlayerEntity.networkHandler.sendPacket(new ForgetWorldChunkS2CPacket(worldChunk));
                }

                this.players.remove(serverPlayerEntity);
                serverPlayerEntity.pendingChunks.remove(this.pos);
                if (this.players.isEmpty()) {
                    long l = this.pos.x + 2147483647L | this.pos.z + 2147483647L << 32;
                    this.updateInhabitedTime(worldChunk);
                    ChunkMap.this.chunksByPos.remove(l);
                    ChunkMap.this.chunks.remove(this);
                    if (this.blocksChanged > 0) {
                        ChunkMap.this.dirty.remove(this);
                    }

                    ChunkMap.this.getWorld().chunkCache.unloadChunk(this.pos.x, this.pos.z);
                }
            }
        }

        public void updateInhabitedTime() {
            this.updateInhabitedTime(ChunkMap.this.world.getChunkAt(this.pos.x, this.pos.z));
        }

        private void updateInhabitedTime(WorldChunk worldChunk) {
            worldChunk.setInhabitedTime(worldChunk.getInhabitedTime() + ChunkMap.this.world.getTime() - this.lastUpdateTime);
            this.lastUpdateTime = ChunkMap.this.world.getTime();
        }

        public void onBlockChanged(int i, int j, int k) {
            if (this.blocksChanged == 0) {
                ChunkMap.this.dirty.add(this);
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

        public void sendPacket(Packet packet) {
            for (int i = 0; i < this.players.size(); i++) {
                ServerPlayerEntity serverPlayerEntity = this.players.get(i);
                if (!serverPlayerEntity.pendingChunks.contains(this.pos)) {
                    serverPlayerEntity.networkHandler.sendPacket(packet);
                }
            }
        }

        public void sendChanges() {
            if (this.blocksChanged != 0) {
                if (this.blocksChanged == 1) {
                    int i = (this.dirtyBlocks[0] >> 12 & 15) + this.pos.x * 16;
                    int j = this.dirtyBlocks[0] & 255;
                    int k = (this.dirtyBlocks[0] >> 8 & 15) + this.pos.z * 16;
                    BlockPos blockPos = new BlockPos(i, j, k);
                    this.sendPacket(new BlockUpdateS2CPacket(ChunkMap.this.world, blockPos));
                    if (ChunkMap.this.world.getBlockState(blockPos).getBlock().hasBlockEntity()) {
                        this.sendBlockEntityUpdate(ChunkMap.this.world.getBlockEntity(blockPos));
                    }
                } else if (this.blocksChanged == 64) {
                    int l = this.pos.x * 16;
                    int m = this.pos.z * 16;
                    this.sendPacket(new WorldChunkS2CPacket(ChunkMap.this.world.getChunkAt(this.pos.x, this.pos.z), false, this.dirtySections));

                    for (int n = 0; n < 16; n++) {
                        if ((this.dirtySections & 1 << n) != 0) {
                            int o = n << 4;
                            List<BlockEntity> list = ChunkMap.this.world.getBlockEntities(l, o, m, l + 16, o + 16, m + 16);

                            for (int p = 0; p < list.size(); p++) {
                                this.sendBlockEntityUpdate(list.get(p));
                            }
                        }
                    }
                } else {
                    this.sendPacket(new BlocksUpdateS2CPacket(this.blocksChanged, this.dirtyBlocks, ChunkMap.this.world.getChunkAt(this.pos.x, this.pos.z)));

                    for (int q = 0; q < this.blocksChanged; q++) {
                        int r = (this.dirtyBlocks[q] >> 12 & 15) + this.pos.x * 16;
                        int s = this.dirtyBlocks[q] & 255;
                        int t = (this.dirtyBlocks[q] >> 8 & 15) + this.pos.z * 16;
                        BlockPos blockPos2 = new BlockPos(r, s, t);
                        if (ChunkMap.this.world.getBlockState(blockPos2).getBlock().hasBlockEntity()) {
                            this.sendBlockEntityUpdate(ChunkMap.this.world.getBlockEntity(blockPos2));
                        }
                    }
                }

                this.blocksChanged = 0;
                this.dirtySections = 0;
            }
        }

        private void sendBlockEntityUpdate(BlockEntity blockEntity) {
            if (blockEntity != null) {
                Packet packet = blockEntity.createUpdatePacket();
                if (packet != null) {
                    this.sendPacket(packet);
                }
            }
        }
    }
}

