package net.minecraft.server;

import com.mojang.datafixers.util.Either;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BlocksUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldChunkS2CPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.unmapped.C_5079592;
import net.minecraft.unmapped.C_6792903;
import net.minecraft.unmapped.C_8168133;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.ImposterProtoChunk;
import net.minecraft.world.chunk.ProtoChunk;
import net.minecraft.world.chunk.WorldChunk;

public class ChunkHolder {
    public static final Either<ChunkAccess, ChunkHolder.C_7867660> f_3066090 = Either.right(ChunkHolder.C_7867660.f_7337344);
    public static final CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> f_8524750 = CompletableFuture.completedFuture(f_3066090);
    public static final Either<WorldChunk, ChunkHolder.C_7867660> f_2456820 = Either.right(ChunkHolder.C_7867660.f_7337344);
    private static final CompletableFuture<Either<WorldChunk, ChunkHolder.C_7867660>> f_7263965 = CompletableFuture.completedFuture(f_2456820);
    private static final List<ChunkStatus> f_3457449 = ChunkStatus.m_3027297();
    private static final ChunkHolder.C_7318955[] f_9328317 = ChunkHolder.C_7318955.values();
    private final AtomicReferenceArray<CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>>> f_2323887 = new AtomicReferenceArray<>(f_3457449.size());
    private volatile CompletableFuture<Either<WorldChunk, ChunkHolder.C_7867660>> f_3798792 = f_7263965;
    private volatile CompletableFuture<Either<WorldChunk, ChunkHolder.C_7867660>> f_9142248 = f_7263965;
    private volatile CompletableFuture<Either<WorldChunk, ChunkHolder.C_7867660>> f_5336675 = f_7263965;
    private CompletableFuture<ChunkAccess> f_1772007 = CompletableFuture.completedFuture(null);
    private int f_0662022;
    private int f_6764509;
    private int f_5491172;
    private final ChunkPos pos;
    private final short[] dirtyBlocks = new short[64];
    private int blocksChanged;
    private int dirtySections;
    private int f_2562304;
    private int f_2987176;
    private int f_2906100;
    private final C_5079592 f_5147223;
    private final ChunkHolder.C_5701759 f_3466690;
    private final ChunkHolder.C_0417715 f_4709506;
    private boolean f_5781891;

    public ChunkHolder(ChunkPos chunkPos, int i, C_5079592 c_5079592, ChunkHolder.C_5701759 c_5701759, ChunkHolder.C_0417715 c_0417715) {
        this.pos = chunkPos;
        this.f_5147223 = c_5079592;
        this.f_3466690 = c_5701759;
        this.f_4709506 = c_0417715;
        this.f_0662022 = C_6792903.f_6981430 + 1;
        this.f_6764509 = this.f_0662022;
        this.f_5491172 = this.f_0662022;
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
        return this.f_9142248;
    }

    public CompletableFuture<Either<WorldChunk, ChunkHolder.C_7867660>> m_6544019() {
        return this.f_5336675;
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
    @Environment(EnvType.CLIENT)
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
            worldChunk.setDirty(true);
            if (lightType == LightType.SKY) {
                this.f_2906100 |= 1 << i - -1;
            } else {
                this.f_2987176 |= 1 << i - -1;
            }
        }
    }

    public void sendChanges(WorldChunk worldChunk) {
        if (this.blocksChanged != 0 || this.f_2906100 != 0 || this.f_2987176 != 0) {
            World world = worldChunk.getWorld();
            if (this.blocksChanged == 64) {
                this.f_2562304 = -1;
            }

            if (this.f_2906100 != 0 || this.f_2987176 != 0) {
                this.sendPacket(new C_8168133(worldChunk.getPos(), this.f_5147223, this.f_2906100 & ~this.f_2562304, this.f_2987176 & ~this.f_2562304), true);
                int i = this.f_2906100 & this.f_2562304;
                int j = this.f_2987176 & this.f_2562304;
                if (i != 0 || j != 0) {
                    this.sendPacket(new C_8168133(worldChunk.getPos(), this.f_5147223, i, j), false);
                }

                this.f_2906100 = 0;
                this.f_2987176 = 0;
                this.f_2562304 = this.f_2562304 & ~(this.f_2906100 & this.f_2987176);
            }

            if (this.blocksChanged == 1) {
                int k = (this.dirtyBlocks[0] >> 12 & 15) + this.pos.x * 16;
                int l = this.dirtyBlocks[0] & 255;
                int m = (this.dirtyBlocks[0] >> 8 & 15) + this.pos.z * 16;
                BlockPos blockPos = new BlockPos(k, l, m);
                this.sendPacket(new BlockUpdateS2CPacket(world, blockPos), false);
                if (world.getBlockState(blockPos).getBlock().hasBlockEntity()) {
                    this.sendBlockEntityUpdate(world, blockPos);
                }
            } else if (this.blocksChanged == 64) {
                this.sendPacket(new WorldChunkS2CPacket(worldChunk, this.dirtySections), false);
            } else if (this.blocksChanged != 0) {
                this.sendPacket(new BlocksUpdateS2CPacket(this.blocksChanged, this.dirtyBlocks, worldChunk), false);

                for (int n = 0; n < this.blocksChanged; n++) {
                    int o = (this.dirtyBlocks[n] >> 12 & 15) + this.pos.x * 16;
                    int p = this.dirtyBlocks[n] & 255;
                    int q = (this.dirtyBlocks[n] >> 8 & 15) + this.pos.z * 16;
                    BlockPos blockPos2 = new BlockPos(o, p, q);
                    if (world.getBlockState(blockPos2).getBlock().hasBlockEntity()) {
                        this.sendBlockEntityUpdate(world, blockPos2);
                    }
                }
            }

            this.blocksChanged = 0;
            this.dirtySections = 0;
        }
    }

    private void sendBlockEntityUpdate(World world, BlockPos blockPos) {
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity != null) {
            BlockEntityUpdateS2CPacket blockEntityUpdateS2CPacket = blockEntity.createUpdatePacket();
            if (blockEntityUpdateS2CPacket != null) {
                this.sendPacket(blockEntityUpdateS2CPacket, false);
            }
        }
    }

    private void sendPacket(Packet<?> packet, boolean bl) {
        this.f_4709506.m_0510253(this.pos, bl).forEach(serverPlayerEntity -> serverPlayerEntity.networkHandler.sendPacket(packet));
    }

    public CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> m_0883002(ChunkStatus chunkStatus, C_6792903 c_6792903) {
        int i = chunkStatus.m_0881561();
        CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> completableFuture = this.f_2323887.get(i);
        if (completableFuture != null) {
            Either<ChunkAccess, ChunkHolder.C_7867660> either = completableFuture.getNow(null);
            if (either == null || either.left().isPresent()) {
                return completableFuture;
            }
        }

        if (m_6605507(this.f_6764509).isAtLeast(chunkStatus)) {
            CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> completableFuture2 = c_6792903.m_0623639(this, chunkStatus);
            this.m_4988585(completableFuture2);
            this.f_2323887.set(i, completableFuture2);
            return completableFuture2;
        } else {
            return completableFuture == null ? f_8524750 : completableFuture;
        }
    }

    private void m_4988585(CompletableFuture<? extends Either<? extends ChunkAccess, ChunkHolder.C_7867660>> completableFuture) {
        this.f_1772007 = this.f_1772007
            .thenCombine(completableFuture, (chunkAccess, either) -> either.map(chunkAccessx -> chunkAccessx, c_7867660 -> (ChunkAccess)chunkAccess));
    }

    @Environment(EnvType.CLIENT)
    public ChunkHolder.C_7318955 m_1602626() {
        return m_8368201(this.f_6764509);
    }

    public ChunkPos getPos() {
        return this.pos;
    }

    public int m_1169452() {
        return this.f_6764509;
    }

    public int m_3991284() {
        return this.f_5491172;
    }

    private void m_1940434(int i) {
        this.f_5491172 = i;
    }

    public void m_9637996(int i) {
        this.f_6764509 = i;
    }

    protected void m_1911196(C_6792903 c_6792903) {
        ChunkStatus chunkStatus = m_6605507(this.f_0662022);
        ChunkStatus chunkStatus2 = m_6605507(this.f_6764509);
        boolean bl = this.f_0662022 <= C_6792903.f_6981430;
        boolean bl2 = this.f_6764509 <= C_6792903.f_6981430;
        ChunkHolder.C_7318955 c_7318955 = m_8368201(this.f_0662022);
        ChunkHolder.C_7318955 c_73189552 = m_8368201(this.f_6764509);
        if (bl2) {
            for (int i = bl ? chunkStatus.m_0881561() + 1 : 0; i <= chunkStatus2.m_0881561(); i++) {
                this.m_0883002(f_3457449.get(i), c_6792903);
            }
        }

        if (bl) {
            Either<ChunkAccess, ChunkHolder.C_7867660> either = Either.right(new ChunkHolder.C_7867660() {
                @Override
                public String toString() {
                    return "Unloaded ticket level " + ChunkHolder.this.pos.toString();
                }
            });

            for (int j = bl2 ? chunkStatus2.m_0881561() + 1 : 0; j <= chunkStatus.m_0881561(); j++) {
                CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> completableFuture = this.f_2323887.get(j);
                if (completableFuture != null) {
                    completableFuture.complete(either);
                } else {
                    this.f_2323887.set(j, CompletableFuture.completedFuture(either));
                }
            }
        }

        boolean bl3 = c_7318955.m_0692230(ChunkHolder.C_7318955.f_9927043);
        boolean bl4 = c_73189552.m_0692230(ChunkHolder.C_7318955.f_9927043);
        this.f_5781891 |= bl4;
        if (!bl3 && bl4) {
            this.f_3798792 = c_6792903.m_9208857(this);
            this.m_4988585(this.f_3798792);
        }

        if (bl3 && !bl4) {
            CompletableFuture<Either<WorldChunk, ChunkHolder.C_7867660>> completableFuture2 = this.f_3798792;
            this.f_3798792 = f_7263965;
            this.m_4988585(completableFuture2.thenApply(either -> either.ifLeft(c_6792903::m_8139646)));
        }

        boolean bl5 = c_7318955.m_0692230(ChunkHolder.C_7318955.f_8197177);
        boolean bl6 = c_73189552.m_0692230(ChunkHolder.C_7318955.f_8197177);
        if (!bl5 && bl6) {
            this.f_9142248 = c_6792903.m_2796011(this);
            this.m_4988585(this.f_9142248);
        }

        if (bl5 && !bl6) {
            this.f_9142248.complete(f_2456820);
            this.f_9142248 = f_7263965;
        }

        boolean bl7 = c_7318955.m_0692230(ChunkHolder.C_7318955.f_0392508);
        boolean bl8 = c_73189552.m_0692230(ChunkHolder.C_7318955.f_0392508);
        if (!bl7 && bl8) {
            if (this.f_5336675 != f_7263965) {
                throw new IllegalStateException();
            }

            this.f_5336675 = c_6792903.m_0705644(this.pos);
            this.m_4988585(this.f_5336675);
        }

        if (bl7 && !bl8) {
            this.f_5336675.complete(f_2456820);
            this.f_5336675 = f_7263965;
        }

        this.f_3466690.m_4439678(this.pos, this::m_3991284, this.f_6764509, this::m_1940434);
        this.f_0662022 = this.f_6764509;
    }

    public static ChunkStatus m_6605507(int i) {
        return i < 33 ? ChunkStatus.FULL_CHUNK : ChunkStatus.m_8278601(i - 33);
    }

    public static ChunkHolder.C_7318955 m_8368201(int i) {
        return f_9328317[MathHelper.clamp(33 - i + 1, 0, f_9328317.length - 1)];
    }

    public boolean m_1507625() {
        return this.f_5781891;
    }

    public void m_9141331() {
        this.f_5781891 = m_8368201(this.f_6764509).m_0692230(ChunkHolder.C_7318955.f_9927043);
    }

    public void m_0287498(ImposterProtoChunk imposterProtoChunk) {
        for (int i = 0; i < this.f_2323887.length(); i++) {
            CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> completableFuture = this.f_2323887.get(i);
            if (completableFuture != null) {
                Optional<ChunkAccess> optional = completableFuture.getNow(f_3066090).left();
                if (optional.isPresent() && optional.get() instanceof ProtoChunk) {
                    this.f_2323887.set(i, CompletableFuture.completedFuture(Either.left(imposterProtoChunk)));
                }
            }
        }

        this.m_4988585(CompletableFuture.completedFuture(Either.left(imposterProtoChunk.m_8442175())));
    }

    public interface C_0417715 {
        Stream<ServerPlayerEntity> m_0510253(ChunkPos chunkPos, boolean bl);
    }

    public interface C_5701759 {
        void m_4439678(ChunkPos chunkPos, IntSupplier intSupplier, int i, IntConsumer intConsumer);
    }

    public enum C_7318955 {
        f_6245638,
        f_9927043,
        f_8197177,
        f_0392508;

        public boolean m_0692230(ChunkHolder.C_7318955 c_7318955) {
            return this.ordinal() >= c_7318955.ordinal();
        }
    }

    public interface C_7867660 {
        ChunkHolder.C_7867660 f_7337344 = new ChunkHolder.C_7867660() {
            @Override
            public String toString() {
                return "UNLOADED";
            }
        };
    }
}

