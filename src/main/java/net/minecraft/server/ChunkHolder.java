package net.minecraft.server;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BlocksUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldChunkS2CPacket;
import net.minecraft.server.world.chunk.ServerChunkCache;
import net.minecraft.unmapped.C_3480970;
import net.minecraft.unmapped.C_5079592;
import net.minecraft.unmapped.C_8168133;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.WorldChunk;

public class ChunkHolder {
    private static final ChunkStatus[] f_3457449 = ChunkStatus.values();
    private static final ChunkHolder.C_7318955[] f_9328317 = ChunkHolder.C_7318955.values();
    private final Map<ChunkStatus, CompletableFuture<ChunkAccess>> f_1274282 = Maps.newEnumMap(ChunkStatus.class);
    @Nullable
    private CompletableFuture<WorldChunk> f_3798792;
    @Nullable
    private CompletableFuture<WorldChunk> f_5336675;
    private int f_6764509;
    private final C_3480970 f_6968682;
    private final ChunkPos pos;
    private final short[] dirtyBlocks = new short[64];
    private int blocksChanged;
    private int dirtySections;
    private int f_2562304;
    private int f_2987176;
    private int f_2906100;
    private final C_5079592 f_5147223;

    public ChunkHolder(ChunkPos chunkPos, int i, C_5079592 c_5079592, C_3480970 c_3480970) {
        this.pos = chunkPos;
        this.f_5147223 = c_5079592;
        this.f_6968682 = c_3480970;
        this.m_9637996(i);
    }

    @Nullable
    public CompletableFuture<ChunkAccess> m_2902443(ChunkStatus chunkStatus) {
        return this.f_1274282.get(chunkStatus);
    }

    @Nullable
    public CompletableFuture<ChunkAccess> m_7793487(ChunkStatus chunkStatus) {
        return m_6605507(this.f_6764509).isAtLeast(chunkStatus) ? this.f_1274282.get(chunkStatus) : null;
    }

    @Nullable
    public CompletableFuture<WorldChunk> m_1243352() {
        return this.f_3798792;
    }

    @Nullable
    public CompletableFuture<WorldChunk> m_6544019() {
        return this.f_5336675;
    }

    @Nullable
    public WorldChunk m_7951067() {
        CompletableFuture<WorldChunk> completableFuture = this.f_3798792;
        return completableFuture == null ? null : completableFuture.getNow(null);
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public ChunkStatus m_6053616() {
        for (int i = f_3457449.length - 1; i >= 0; i--) {
            ChunkStatus chunkStatus = f_3457449[i];
            CompletableFuture<ChunkAccess> completableFuture = this.f_1274282.get(chunkStatus);
            if (completableFuture != null) {
                return chunkStatus;
            }
        }

        return null;
    }

    @Nullable
    public ChunkAccess m_1358760() {
        for (int i = f_3457449.length - 1; i >= 0; i--) {
            ChunkStatus chunkStatus = f_3457449[i];
            CompletableFuture<ChunkAccess> completableFuture = this.f_1274282.get(chunkStatus);
            if (completableFuture != null) {
                ChunkAccess chunkAccess = completableFuture.getNow(null);
                if (chunkAccess != null) {
                    return chunkAccess;
                }
            }
        }

        return null;
    }

    public void onBlockChanged(int i, int j, int k) {
        WorldChunk worldChunk = this.m_7951067();
        if (worldChunk != null) {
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

    public void m_8575060(LightType lightType, int i) {
        WorldChunk worldChunk = this.m_7951067();
        if (worldChunk != null) {
            if (lightType == LightType.SKY) {
                this.f_2906100 |= 1 << i - -1;
            } else {
                this.f_2987176 |= 1 << i - -1;
            }
        }
    }

    public void sendChanges(WorldChunk worldChunk, int i) {
        if (this.blocksChanged != 0 || this.f_2906100 != 0 || this.f_2987176 != 0) {
            World world = worldChunk.getWorld();
            if (this.blocksChanged == 1) {
                int j = (this.dirtyBlocks[0] >> 12 & 15) + this.pos.x * 16;
                int k = this.dirtyBlocks[0] & 255;
                int l = (this.dirtyBlocks[0] >> 8 & 15) + this.pos.z * 16;
                BlockPos blockPos = new BlockPos(j, k, l);
                this.sendPacket(new BlockUpdateS2CPacket(world, blockPos), false, i);
                if (world.getBlockState(blockPos).getBlock().hasBlockEntity()) {
                    this.sendBlockEntityUpdate(world, blockPos, i);
                }
            } else if (this.blocksChanged == 64) {
                this.sendPacket(new WorldChunkS2CPacket(worldChunk, this.dirtySections), false, i);
                this.f_2562304 = this.dirtySections << 1;
            } else if (this.blocksChanged != 0) {
                this.sendPacket(new BlocksUpdateS2CPacket(this.blocksChanged, this.dirtyBlocks, worldChunk), false, i);

                for (int m = 0; m < this.blocksChanged; m++) {
                    int n = (this.dirtyBlocks[m] >> 12 & 15) + this.pos.x * 16;
                    int o = this.dirtyBlocks[m] & 255;
                    int p = (this.dirtyBlocks[m] >> 8 & 15) + this.pos.z * 16;
                    BlockPos blockPos2 = new BlockPos(n, o, p);
                    if (world.getBlockState(blockPos2).getBlock().hasBlockEntity()) {
                        this.sendBlockEntityUpdate(world, blockPos2, i);
                    }
                }
            }

            this.blocksChanged = 0;
            this.dirtySections = 0;
            if (this.f_2906100 != 0 || this.f_2987176 != 0) {
                this.sendPacket(new C_8168133(worldChunk.getPos(), this.f_5147223, this.f_2906100 & ~this.f_2562304, this.f_2987176 & ~this.f_2562304), true, i);
                int q = this.f_2906100 & this.f_2562304;
                int r = this.f_2987176 & this.f_2562304;
                if (q != 0 || r != 0) {
                    this.sendPacket(new C_8168133(worldChunk.getPos(), this.f_5147223, q, r), false, i);
                }

                this.f_2906100 = 0;
                this.f_2987176 = 0;
                this.f_2562304 = this.f_2562304 & ~(this.f_2906100 & this.f_2987176);
            }
        }
    }

    private void sendBlockEntityUpdate(World world, BlockPos blockPos, int i) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity != null) {
            BlockEntityUpdateS2CPacket blockEntityUpdateS2CPacket = blockEntity.createUpdatePacket();
            if (blockEntityUpdateS2CPacket != null) {
                this.sendPacket(blockEntityUpdateS2CPacket, false, i);
            }
        }
    }

    private void sendPacket(Packet<?> packet, boolean bl, int i) {
        this.f_6968682.m_7910441(this.pos.toLong()).forEach(serverPlayerEntity -> {
            int j = ServerChunkCache.m_7366936(this.pos, serverPlayerEntity);
            if (j <= i) {
                if (!bl || j >= i) {
                    serverPlayerEntity.networkHandler.sendPacket(packet);
                }
            }
        });
    }

    public CompletableFuture<ChunkAccess> m_0883002(ChunkStatus chunkStatus, ServerChunkCache serverChunkCache) {
        CompletableFuture<ChunkAccess> completableFuture = this.f_1274282.get(chunkStatus);
        if (completableFuture != null) {
            return completableFuture;
        }

        CompletableFuture<ChunkAccess> completableFuture2 = serverChunkCache.m_3273364(this.pos, this.f_6764509, chunkStatus);
        return this.f_1274282.computeIfAbsent(chunkStatus, chunkStatusx -> completableFuture2);
    }

    public ChunkPos getPos() {
        return this.pos;
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public ChunkHolder.C_7318955 m_1602626() {
        return m_8368201(this.f_6764509);
    }

    public int m_1169452() {
        return this.f_6764509;
    }

    public void m_9637996(int i) {
        this.f_6764509 = i;
    }

    protected void m_1911196(ServerChunkCache serverChunkCache) {
        if (this.f_6764509 <= ServerChunkCache.f_8714914) {
            this.m_0883002(m_6605507(this.f_6764509), serverChunkCache);
        }

        ChunkHolder.C_7318955 c_7318955 = m_8368201(this.f_6764509);
        boolean bl = this.f_3798792 != null;
        boolean bl2 = c_7318955.m_0692230(ChunkHolder.C_7318955.f_8197177);
        if (!bl && bl2) {
            CompletableFuture<ChunkAccess> completableFuture = this.m_0883002(ChunkStatus.FULL_CHUNK, serverChunkCache);
            this.f_3798792 = completableFuture.thenCompose(chunkAccess -> serverChunkCache.m_9768002((WorldChunk)chunkAccess));
        }

        if (bl && !bl2) {
            this.f_3798792 = null;
        }

        boolean bl3 = this.f_5336675 != null;
        boolean bl4 = c_7318955.m_0692230(ChunkHolder.C_7318955.f_0392508);
        if (!bl3 && bl4) {
            this.f_5336675 = serverChunkCache.m_5270310(this.pos);
        }

        if (bl3 && !bl4) {
            this.f_5336675 = null;
        }
    }

    public static ChunkStatus m_6605507(int i) {
        return i <= 33 ? f_3457449[f_3457449.length - 1] : ChunkStatus.m_8278601(i - 33 - 1);
    }

    public static ChunkHolder.C_7318955 m_8368201(int i) {
        return f_9328317[MathHelper.clamp(33 - i, 0, f_9328317.length - 1)];
    }

    public enum C_7318955 {
        f_9927043,
        f_8197177,
        f_0392508;

        public boolean m_0692230(ChunkHolder.C_7318955 c_7318955) {
            return this.ordinal() >= c_7318955.ordinal();
        }
    }
}

