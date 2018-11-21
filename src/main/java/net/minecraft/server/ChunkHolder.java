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
    public static final Either<ChunkAccess, ChunkHolder.C_7867660> f_3066090 = Either.right(ChunkHolder.C_7867660.f_7337344);
    public static final CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> f_8524750 = CompletableFuture.completedFuture(f_3066090);
    public static final Either<WorldChunk, ChunkHolder.C_7867660> f_2456820 = Either.right(ChunkHolder.C_7867660.f_7337344);
    private static final CompletableFuture<Either<WorldChunk, ChunkHolder.C_7867660>> f_7263965 = CompletableFuture.completedFuture(f_2456820);
    private static final List<ChunkStatus> f_3457449 = ChunkStatus.m_3027297();
    private static final ChunkHolder.C_7318955[] f_9328317 = ChunkHolder.C_7318955.values();
    private final AtomicReferenceArray<CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>>> f_2323887 = new AtomicReferenceArray<>(f_3457449.size());
    @Nullable
    private volatile CompletableFuture<Either<WorldChunk, ChunkHolder.C_7867660>> f_3798792;
    @Nullable
    private volatile CompletableFuture<Either<WorldChunk, ChunkHolder.C_7867660>> f_5336675;
    private CompletableFuture<ChunkAccess> f_1772007 = CompletableFuture.completedFuture(null);
    private int f_0662022;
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
        this.f_0662022 = ServerChunkCache.f_8714914 + 1;
        this.m_9637996(i);
    }

    public CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> m_3248288(ChunkStatus chunkStatus) {
        CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> completableFuture = this.f_2323887.get(chunkStatus.m_0881561());
        return completableFuture == null ? f_8524750 : completableFuture;
    }

    public CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> m_7793487(ChunkStatus chunkStatus) {
        return m_6605507(this.f_6764509).isAtLeast(chunkStatus) ? this.m_3248288(chunkStatus) : f_8524750;
    }

    public CompletableFuture<Either<WorldChunk, ChunkHolder.C_7867660>> m_5038132() {
        CompletableFuture<Either<WorldChunk, ChunkHolder.C_7867660>> completableFuture = this.f_3798792;
        return completableFuture == null ? f_7263965 : completableFuture;
    }

    public CompletableFuture<Either<WorldChunk, ChunkHolder.C_7867660>> m_6544019() {
        CompletableFuture<Either<WorldChunk, ChunkHolder.C_7867660>> completableFuture = this.f_5336675;
        return completableFuture == null ? f_7263965 : completableFuture;
    }

    @Nullable
    public WorldChunk m_7951067() {
        CompletableFuture<Either<WorldChunk, ChunkHolder.C_7867660>> completableFuture = this.m_5038132();
        Either<WorldChunk, ChunkHolder.C_7867660> either = completableFuture.getNow(null);
        return either == null ? null : either.left().orElse(null);
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public ChunkStatus m_6053616() {
        for (int i = f_3457449.size() - 1; i >= 0; i--) {
            ChunkStatus chunkStatus = f_3457449.get(i);
            CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> completableFuture = this.m_3248288(chunkStatus);
            if (completableFuture.getNow(f_3066090).left().isPresent()) {
                return chunkStatus;
            }
        }

        return null;
    }

    @Nullable
    public ChunkAccess m_1358760() {
        for (int i = f_3457449.size() - 1; i >= 0; i--) {
            ChunkStatus chunkStatus = f_3457449.get(i);
            CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> completableFuture = this.m_3248288(chunkStatus);
            if (!completableFuture.isCompletedExceptionally()) {
                Optional<ChunkAccess> optional = completableFuture.getNow(f_3066090).left();
                if (optional.isPresent()) {
                    return optional.get();
                }
            }
        }

        return null;
    }

    public CompletableFuture<ChunkAccess> m_1243352() {
        return this.f_1772007;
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

    public CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> m_0883002(ChunkStatus chunkStatus, ServerChunkCache serverChunkCache) {
        int i = chunkStatus.m_0881561();
        CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> completableFuture = this.f_2323887.get(i);
        if (completableFuture != null) {
            return completableFuture;
        } else if (m_6605507(this.f_6764509).isAtLeast(chunkStatus)) {
            CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> completableFuture2 = serverChunkCache.m_3092206(this.pos, this.f_6764509, chunkStatus);
            this.m_4988585(completableFuture2);
            this.f_2323887.set(i, completableFuture2);
            return completableFuture2;
        } else {
            return f_8524750;
        }
    }

    private void m_4988585(CompletableFuture<? extends Either<? extends ChunkAccess, ChunkHolder.C_7867660>> completableFuture) {
        this.f_1772007 = this.f_1772007
            .thenCombine(completableFuture, (chunkAccess, either) -> either.map(chunkAccessx -> chunkAccessx, c_7867660 -> (ChunkAccess)chunkAccess));
    }

    public ChunkPos getPos() {
        return this.pos;
    }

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
        ChunkStatus chunkStatus = m_6605507(this.f_0662022);
        ChunkStatus chunkStatus2 = m_6605507(this.f_6764509);
        if (this.f_6764509 <= ServerChunkCache.f_8714914) {
            for (int i = chunkStatus.m_0881561() + 1; i <= chunkStatus2.m_0881561(); i++) {
                this.m_0883002(f_3457449.get(i), serverChunkCache);
            }
        }

        ChunkHolder.C_7318955 c_7318955 = m_8368201(this.f_0662022);
        ChunkHolder.C_7318955 c_73189552 = m_8368201(this.f_6764509);
        boolean bl = c_7318955.m_0692230(ChunkHolder.C_7318955.f_8197177);
        boolean bl2 = c_73189552.m_0692230(ChunkHolder.C_7318955.f_8197177);
        if (!bl && bl2) {
            this.f_3798792 = serverChunkCache.m_4020588(this.pos);
            this.m_4988585(this.f_3798792);
        }

        if (bl && !bl2) {
            this.f_3798792 = f_7263965;
        }

        boolean bl3 = c_7318955.m_0692230(ChunkHolder.C_7318955.f_0392508);
        boolean bl4 = c_73189552.m_0692230(ChunkHolder.C_7318955.f_0392508);
        if (!bl3 && bl4) {
            this.f_5336675 = serverChunkCache.m_5270310(this.pos);
            this.m_4988585(this.f_5336675);
        }

        if (bl3 && !bl4) {
            this.f_5336675 = f_7263965;
        }

        this.f_0662022 = this.f_6764509;
    }

    public static ChunkStatus m_6605507(int i) {
        return i <= 33 ? ChunkStatus.FULL_CHUNK : ChunkStatus.m_8278601(i - 33 - 1);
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

    interface C_7867660 {
        ChunkHolder.C_7867660 f_7337344 = new ChunkHolder.C_7867660() {
            @Override
            public String toString() {
                return "UNLOADED";
            }
        };
    }
}

