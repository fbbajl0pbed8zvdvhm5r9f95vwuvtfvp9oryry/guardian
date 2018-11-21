package net.minecraft.server;

import com.mojang.datafixers.util.Either;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReferenceArray;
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
    public static final Either<ChunkAccess, ChunkHolder.C_79647026> f_84074002 = Either.right(ChunkHolder.C_79647026.f_11849484);
    public static final CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> f_32075045 = CompletableFuture.completedFuture(f_84074002);
    public static final Either<WorldChunk, ChunkHolder.C_79647026> f_18643398 = Either.right(ChunkHolder.C_79647026.f_11849484);
    private static final CompletableFuture<Either<WorldChunk, ChunkHolder.C_79647026>> f_66359703 = CompletableFuture.completedFuture(f_18643398);
    private static final List<ChunkStatus> f_53490783 = ChunkStatus.m_82504149();
    private static final ChunkHolder.C_75441385[] f_33747362 = ChunkHolder.C_75441385.values();
    private final AtomicReferenceArray<CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>>> f_15330780 = new AtomicReferenceArray<>(
        f_53490783.size()
    );
    @Nullable
    private volatile CompletableFuture<Either<WorldChunk, ChunkHolder.C_79647026>> f_51113260;
    @Nullable
    private volatile CompletableFuture<Either<WorldChunk, ChunkHolder.C_79647026>> f_01061166;
    private CompletableFuture<ChunkAccess> f_97175645 = CompletableFuture.completedFuture(null);
    private int f_55513535;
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
        this.f_55513535 = ServerChunkCache.f_31875654 + 1;
        this.m_80984410(i);
    }

    public CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> m_41494639(ChunkStatus chunkStatus) {
        CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> completableFuture = this.f_15330780.get(chunkStatus.m_10947423());
        return completableFuture == null ? f_32075045 : completableFuture;
    }

    public CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> m_96207847(ChunkStatus chunkStatus) {
        return m_18316989(this.f_60002653).isAtLeast(chunkStatus) ? this.m_41494639(chunkStatus) : f_32075045;
    }

    public CompletableFuture<Either<WorldChunk, ChunkHolder.C_79647026>> m_37476313() {
        CompletableFuture<Either<WorldChunk, ChunkHolder.C_79647026>> completableFuture = this.f_51113260;
        return completableFuture == null ? f_66359703 : completableFuture;
    }

    public CompletableFuture<Either<WorldChunk, ChunkHolder.C_79647026>> m_55678831() {
        CompletableFuture<Either<WorldChunk, ChunkHolder.C_79647026>> completableFuture = this.f_01061166;
        return completableFuture == null ? f_66359703 : completableFuture;
    }

    @Nullable
    public WorldChunk m_80853977() {
        CompletableFuture<Either<WorldChunk, ChunkHolder.C_79647026>> completableFuture = this.m_37476313();
        Either<WorldChunk, ChunkHolder.C_79647026> either = completableFuture.getNow(null);
        return either == null ? null : either.left().orElse(null);
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public ChunkStatus m_43429543() {
        for (int i = f_53490783.size() - 1; i >= 0; i--) {
            ChunkStatus chunkStatus = f_53490783.get(i);
            CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> completableFuture = this.m_41494639(chunkStatus);
            if (completableFuture.getNow(f_84074002).left().isPresent()) {
                return chunkStatus;
            }
        }

        return null;
    }

    @Nullable
    public ChunkAccess m_07544169() {
        for (int i = f_53490783.size() - 1; i >= 0; i--) {
            ChunkStatus chunkStatus = f_53490783.get(i);
            CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> completableFuture = this.m_41494639(chunkStatus);
            if (!completableFuture.isCompletedExceptionally()) {
                Optional<ChunkAccess> optional = completableFuture.getNow(f_84074002).left();
                if (optional.isPresent()) {
                    return optional.get();
                }
            }
        }

        return null;
    }

    public CompletableFuture<ChunkAccess> m_49953931() {
        return this.f_97175645;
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

    public CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> m_76831749(ChunkStatus chunkStatus, ServerChunkCache serverChunkCache) {
        int i = chunkStatus.m_10947423();
        CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> completableFuture = this.f_15330780.get(i);
        if (completableFuture != null) {
            return completableFuture;
        } else if (m_18316989(this.f_60002653).isAtLeast(chunkStatus)) {
            CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> completableFuture2 = serverChunkCache.m_20520904(
                this.pos, this.f_60002653, chunkStatus
            );
            this.m_96011250(completableFuture2);
            this.f_15330780.set(i, completableFuture2);
            return completableFuture2;
        } else {
            return f_32075045;
        }
    }

    private void m_96011250(CompletableFuture<? extends Either<? extends ChunkAccess, ChunkHolder.C_79647026>> completableFuture) {
        this.f_97175645 = this.f_97175645
            .thenCombine(completableFuture, (chunkAccess, either) -> either.map(chunkAccessx -> chunkAccessx, c_79647026 -> (ChunkAccess)chunkAccess));
    }

    public ChunkPos getPos() {
        return this.pos;
    }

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
        ChunkStatus chunkStatus = m_18316989(this.f_55513535);
        ChunkStatus chunkStatus2 = m_18316989(this.f_60002653);
        if (this.f_60002653 <= ServerChunkCache.f_31875654) {
            for (int i = chunkStatus.m_10947423() + 1; i <= chunkStatus2.m_10947423(); i++) {
                this.m_76831749(f_53490783.get(i), serverChunkCache);
            }
        }

        ChunkHolder.C_75441385 c_75441385 = m_60429249(this.f_55513535);
        ChunkHolder.C_75441385 c_754413852 = m_60429249(this.f_60002653);
        boolean bl = c_75441385.m_68311977(ChunkHolder.C_75441385.TICKING);
        boolean bl2 = c_754413852.m_68311977(ChunkHolder.C_75441385.TICKING);
        if (!bl && bl2) {
            this.f_51113260 = serverChunkCache.m_19244780(this.pos);
            this.m_96011250(this.f_51113260);
        }

        if (bl && !bl2) {
            this.f_51113260 = f_66359703;
        }

        boolean bl3 = c_75441385.m_68311977(ChunkHolder.C_75441385.ENTITY_TICKING);
        boolean bl4 = c_754413852.m_68311977(ChunkHolder.C_75441385.ENTITY_TICKING);
        if (!bl3 && bl4) {
            this.f_01061166 = serverChunkCache.m_97798409(this.pos);
            this.m_96011250(this.f_01061166);
        }

        if (bl3 && !bl4) {
            this.f_01061166 = f_66359703;
        }

        this.f_55513535 = this.f_60002653;
    }

    public static ChunkStatus m_18316989(int i) {
        return i <= 33 ? ChunkStatus.FULL_CHUNK : ChunkStatus.m_36707625(i - 33 - 1);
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

    interface C_79647026 {
        ChunkHolder.C_79647026 f_11849484 = new ChunkHolder.C_79647026() {
            @Override
            public String toString() {
                return "UNLOADED";
            }
        };
    }
}

