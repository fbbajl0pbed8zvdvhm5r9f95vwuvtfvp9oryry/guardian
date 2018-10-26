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
import net.minecraft.unmapped.C_04050123;
import net.minecraft.unmapped.C_08834914;
import net.minecraft.unmapped.C_71214466;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.WorldChunk;

public class ChunkHolder {
    private static final ChunkStatus[] f_53490783 = ChunkStatus.values();
    private static final ChunkHolder.C_75441385[] f_33747362 = ChunkHolder.C_75441385.values();
    private final Map<ChunkStatus, CompletableFuture<ChunkAccess>> f_26594164 = Maps.newEnumMap(ChunkStatus.class);
    @Nullable
    private CompletableFuture<WorldChunk> f_51113260;
    @Nullable
    private CompletableFuture<WorldChunk> f_01061166;
    private int f_60002653;
    private final C_71214466 f_45375066;
    private final ChunkPos pos;
    private final short[] dirtyBlocks = new short[64];
    private int blocksChanged;
    private int dirtySections;
    private int f_47381544;
    private int f_01509105;
    private int f_29580497;
    private final C_04050123 f_52229468;

    public ChunkHolder(ChunkPos chunkPos, int i, C_04050123 c_04050123, C_71214466 c_71214466) {
        this.pos = chunkPos;
        this.f_52229468 = c_04050123;
        this.f_45375066 = c_71214466;
        this.m_80984410(i);
    }

    @Nullable
    public CompletableFuture<ChunkAccess> m_10026509(ChunkStatus chunkStatus) {
        return this.f_26594164.get(chunkStatus);
    }

    @Nullable
    public CompletableFuture<ChunkAccess> m_96207847(ChunkStatus chunkStatus) {
        return m_18316989(this.f_60002653).isAtLeast(chunkStatus) ? this.f_26594164.get(chunkStatus) : null;
    }

    @Nullable
    public CompletableFuture<WorldChunk> m_49953931() {
        return this.f_51113260;
    }

    @Nullable
    public CompletableFuture<WorldChunk> m_55678831() {
        return this.f_01061166;
    }

    @Nullable
    public WorldChunk m_80853977() {
        CompletableFuture<WorldChunk> completableFuture = this.f_51113260;
        return completableFuture == null ? null : completableFuture.getNow(null);
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public ChunkStatus m_43429543() {
        for (int i = f_53490783.length - 1; i >= 0; i--) {
            ChunkStatus chunkStatus = f_53490783[i];
            CompletableFuture<ChunkAccess> completableFuture = this.f_26594164.get(chunkStatus);
            if (completableFuture != null) {
                return chunkStatus;
            }
        }

        return null;
    }

    @Nullable
    public ChunkAccess m_07544169() {
        for (int i = f_53490783.length - 1; i >= 0; i--) {
            ChunkStatus chunkStatus = f_53490783[i];
            CompletableFuture<ChunkAccess> completableFuture = this.f_26594164.get(chunkStatus);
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
        WorldChunk worldChunk = this.m_80853977();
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

    public void m_88239860(LightType lightType, int i) {
        WorldChunk worldChunk = this.m_80853977();
        if (worldChunk != null) {
            if (lightType == LightType.SKY) {
                this.f_29580497 |= 1 << i - -1;
            } else {
                this.f_01509105 |= 1 << i - -1;
            }
        }
    }

    public void sendChanges(WorldChunk worldChunk, int i) {
        if (this.blocksChanged != 0 || this.f_29580497 != 0 || this.f_01509105 != 0) {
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
                this.f_47381544 = this.dirtySections << 1;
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
            if (this.f_29580497 != 0 || this.f_01509105 != 0) {
                this.sendPacket(
                    new C_08834914(worldChunk.getPos(), this.f_52229468, this.f_29580497 & ~this.f_47381544, this.f_01509105 & ~this.f_47381544), true, i
                );
                int q = this.f_29580497 & this.f_47381544;
                int r = this.f_01509105 & this.f_47381544;
                if (q != 0 || r != 0) {
                    this.sendPacket(new C_08834914(worldChunk.getPos(), this.f_52229468, q, r), false, i);
                }

                this.f_29580497 = 0;
                this.f_01509105 = 0;
                this.f_47381544 = this.f_47381544 & ~(this.f_29580497 & this.f_01509105);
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
        this.f_45375066.m_31487869(this.pos.toLong()).forEach(serverPlayerEntity -> {
            int j = ServerChunkCache.m_97828905(this.pos, serverPlayerEntity);
            if (j <= i) {
                if (!bl || j >= i) {
                    serverPlayerEntity.networkHandler.sendPacket(packet);
                }
            }
        });
    }

    public CompletableFuture<ChunkAccess> m_76831749(ChunkStatus chunkStatus, ServerChunkCache serverChunkCache) {
        CompletableFuture<ChunkAccess> completableFuture = this.f_26594164.get(chunkStatus);
        if (completableFuture != null) {
            return completableFuture;
        }

        CompletableFuture<ChunkAccess> completableFuture2 = serverChunkCache.m_52741985(this.pos, this.f_60002653, chunkStatus);
        return this.f_26594164.computeIfAbsent(chunkStatus, chunkStatusx -> completableFuture2);
    }

    public ChunkPos getPos() {
        return this.pos;
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public ChunkHolder.C_75441385 m_05387600() {
        return m_60429249(this.f_60002653);
    }

    public int m_45095840() {
        return this.f_60002653;
    }

    public void m_80984410(int i) {
        this.f_60002653 = i;
    }

    protected void m_98696975(ServerChunkCache serverChunkCache) {
        if (this.f_60002653 <= ServerChunkCache.f_31875654) {
            this.m_76831749(m_18316989(this.f_60002653), serverChunkCache);
        }

        ChunkHolder.C_75441385 c_75441385 = m_60429249(this.f_60002653);
        boolean bl = this.f_51113260 != null;
        boolean bl2 = c_75441385.m_68311977(ChunkHolder.C_75441385.TICKING);
        if (!bl && bl2) {
            CompletableFuture<ChunkAccess> completableFuture = this.m_76831749(ChunkStatus.FULL_CHUNK, serverChunkCache);
            this.f_51113260 = completableFuture.thenCompose(chunkAccess -> serverChunkCache.m_22019512((WorldChunk)chunkAccess));
        }

        if (bl && !bl2) {
            this.f_51113260 = null;
        }

        boolean bl3 = this.f_01061166 != null;
        boolean bl4 = c_75441385.m_68311977(ChunkHolder.C_75441385.ENTITY_TICKING);
        if (!bl3 && bl4) {
            this.f_01061166 = serverChunkCache.m_97798409(this.pos);
        }

        if (bl3 && !bl4) {
            this.f_01061166 = null;
        }
    }

    public static ChunkStatus m_18316989(int i) {
        return i <= 33 ? f_53490783[f_53490783.length - 1] : ChunkStatus.m_36707625(i - 33 - 1);
    }

    public static ChunkHolder.C_75441385 m_60429249(int i) {
        return f_33747362[MathHelper.clamp(33 - i, 0, f_33747362.length - 1)];
    }

    public enum C_75441385 {
        BORDER,
        TICKING,
        ENTITY_TICKING;

        public boolean m_68311977(ChunkHolder.C_75441385 c_75441385) {
            return this.ordinal() >= c_75441385.ordinal();
        }
    }
}

