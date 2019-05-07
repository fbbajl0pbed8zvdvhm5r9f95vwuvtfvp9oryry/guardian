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
import net.minecraft.unmapped.C_04050123;
import net.minecraft.unmapped.C_08834914;
import net.minecraft.unmapped.C_60332046;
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
    public static final Either<ChunkAccess, ChunkHolder.C_79647026> f_84074002 = Either.right(ChunkHolder.C_79647026.f_11849484);
    public static final CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> f_32075045 = CompletableFuture.completedFuture(f_84074002);
    public static final Either<WorldChunk, ChunkHolder.C_79647026> f_18643398 = Either.right(ChunkHolder.C_79647026.f_11849484);
    private static final CompletableFuture<Either<WorldChunk, ChunkHolder.C_79647026>> f_66359703 = CompletableFuture.completedFuture(f_18643398);
    private static final List<ChunkStatus> f_53490783 = ChunkStatus.m_82504149();
    private static final ChunkHolder.C_75441385[] f_33747362 = ChunkHolder.C_75441385.values();
    private final AtomicReferenceArray<CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>>> f_15330780 = new AtomicReferenceArray<>(
        f_53490783.size()
    );
    private volatile CompletableFuture<Either<WorldChunk, ChunkHolder.C_79647026>> f_51113260 = f_66359703;
    private volatile CompletableFuture<Either<WorldChunk, ChunkHolder.C_79647026>> f_63364571 = f_66359703;
    private volatile CompletableFuture<Either<WorldChunk, ChunkHolder.C_79647026>> f_01061166 = f_66359703;
    private CompletableFuture<ChunkAccess> f_97175645 = CompletableFuture.completedFuture(null);
    private int f_55513535;
    private int f_60002653;
    private int f_50194787;
    private final ChunkPos pos;
    private final short[] dirtyBlocks = new short[64];
    private int blocksChanged;
    private int dirtySections;
    private int f_47381544;
    private int f_01509105;
    private int f_29580497;
    private final C_04050123 f_52229468;
    private final ChunkHolder.C_05324453 f_30935340;
    private final ChunkHolder.C_15003952 f_07801249;
    private boolean f_50019001;

    public ChunkHolder(ChunkPos chunkPos, int i, C_04050123 c_04050123, ChunkHolder.C_05324453 c_05324453, ChunkHolder.C_15003952 c_15003952) {
        this.pos = chunkPos;
        this.f_52229468 = c_04050123;
        this.f_30935340 = c_05324453;
        this.f_07801249 = c_15003952;
        this.f_55513535 = C_60332046.f_58123094 + 1;
        this.f_60002653 = this.f_55513535;
        this.f_50194787 = this.f_55513535;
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
        return this.f_63364571;
    }

    public CompletableFuture<Either<WorldChunk, ChunkHolder.C_79647026>> m_55678831() {
        return this.f_01061166;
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
    @Environment(EnvType.CLIENT)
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
            worldChunk.setDirty(true);
            if (lightType == LightType.SKY) {
                this.f_29580497 |= 1 << i - -1;
            } else {
                this.f_01509105 |= 1 << i - -1;
            }
        }
    }

    public void sendChanges(WorldChunk worldChunk) {
        if (this.blocksChanged != 0 || this.f_29580497 != 0 || this.f_01509105 != 0) {
            World world = worldChunk.getWorld();
            if (this.blocksChanged == 64) {
                this.f_47381544 = -1;
            }

            if (this.f_29580497 != 0 || this.f_01509105 != 0) {
                this.sendPacket(
                    new C_08834914(worldChunk.getPos(), this.f_52229468, this.f_29580497 & ~this.f_47381544, this.f_01509105 & ~this.f_47381544), true
                );
                int i = this.f_29580497 & this.f_47381544;
                int j = this.f_01509105 & this.f_47381544;
                if (i != 0 || j != 0) {
                    this.sendPacket(new C_08834914(worldChunk.getPos(), this.f_52229468, i, j), false);
                }

                this.f_29580497 = 0;
                this.f_01509105 = 0;
                this.f_47381544 = this.f_47381544 & ~(this.f_29580497 & this.f_01509105);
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
        this.f_07801249.m_99964897(this.pos, bl).forEach(serverPlayerEntity -> serverPlayerEntity.networkHandler.sendPacket(packet));
    }

    public CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> m_76831749(ChunkStatus chunkStatus, C_60332046 c_60332046) {
        int i = chunkStatus.m_10947423();
        CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> completableFuture = this.f_15330780.get(i);
        if (completableFuture != null) {
            Either<ChunkAccess, ChunkHolder.C_79647026> either = completableFuture.getNow(null);
            if (either == null || either.left().isPresent()) {
                return completableFuture;
            }
        }

        if (m_18316989(this.f_60002653).isAtLeast(chunkStatus)) {
            CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> completableFuture2 = c_60332046.m_08661669(this, chunkStatus);
            this.m_96011250(completableFuture2);
            this.f_15330780.set(i, completableFuture2);
            return completableFuture2;
        } else {
            return completableFuture == null ? f_32075045 : completableFuture;
        }
    }

    private void m_96011250(CompletableFuture<? extends Either<? extends ChunkAccess, ChunkHolder.C_79647026>> completableFuture) {
        this.f_97175645 = this.f_97175645
            .thenCombine(completableFuture, (chunkAccess, either) -> either.map(chunkAccessx -> chunkAccessx, c_79647026 -> (ChunkAccess)chunkAccess));
    }

    @Environment(EnvType.CLIENT)
    public ChunkHolder.C_75441385 m_05387600() {
        return m_60429249(this.f_60002653);
    }

    public ChunkPos getPos() {
        return this.pos;
    }

    public int m_45095840() {
        return this.f_60002653;
    }

    public int m_35511207() {
        return this.f_50194787;
    }

    private void m_37249046(int i) {
        this.f_50194787 = i;
    }

    public void m_80984410(int i) {
        this.f_60002653 = i;
    }

    protected void m_98696975(C_60332046 c_60332046) {
        ChunkStatus chunkStatus = m_18316989(this.f_55513535);
        ChunkStatus chunkStatus2 = m_18316989(this.f_60002653);
        boolean bl = this.f_55513535 <= C_60332046.f_58123094;
        boolean bl2 = this.f_60002653 <= C_60332046.f_58123094;
        ChunkHolder.C_75441385 c_75441385 = m_60429249(this.f_55513535);
        ChunkHolder.C_75441385 c_754413852 = m_60429249(this.f_60002653);
        if (bl2) {
            for (int i = bl ? chunkStatus.m_10947423() + 1 : 0; i <= chunkStatus2.m_10947423(); i++) {
                this.m_76831749(f_53490783.get(i), c_60332046);
            }
        }

        if (bl) {
            Either<ChunkAccess, ChunkHolder.C_79647026> either = Either.right(new ChunkHolder.C_79647026() {
                @Override
                public String toString() {
                    return "Unloaded ticket level " + ChunkHolder.this.pos.toString();
                }
            });

            for (int j = bl2 ? chunkStatus2.m_10947423() + 1 : 0; j <= chunkStatus.m_10947423(); j++) {
                CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> completableFuture = this.f_15330780.get(j);
                if (completableFuture != null) {
                    completableFuture.complete(either);
                } else {
                    this.f_15330780.set(j, CompletableFuture.completedFuture(either));
                }
            }
        }

        boolean bl3 = c_75441385.m_68311977(ChunkHolder.C_75441385.BORDER);
        boolean bl4 = c_754413852.m_68311977(ChunkHolder.C_75441385.BORDER);
        this.f_50019001 |= bl4;
        if (!bl3 && bl4) {
            this.f_51113260 = c_60332046.m_51762836(this);
            this.m_96011250(this.f_51113260);
        }

        if (bl3 && !bl4) {
            CompletableFuture<Either<WorldChunk, ChunkHolder.C_79647026>> completableFuture2 = this.f_51113260;
            this.f_51113260 = f_66359703;
            this.m_96011250(completableFuture2.thenApply(either -> either.ifLeft(c_60332046::m_13039524)));
        }

        boolean bl5 = c_75441385.m_68311977(ChunkHolder.C_75441385.TICKING);
        boolean bl6 = c_754413852.m_68311977(ChunkHolder.C_75441385.TICKING);
        if (!bl5 && bl6) {
            this.f_63364571 = c_60332046.m_90510736(this);
            this.m_96011250(this.f_63364571);
        }

        if (bl5 && !bl6) {
            this.f_63364571.complete(f_18643398);
            this.f_63364571 = f_66359703;
        }

        boolean bl7 = c_75441385.m_68311977(ChunkHolder.C_75441385.ENTITY_TICKING);
        boolean bl8 = c_754413852.m_68311977(ChunkHolder.C_75441385.ENTITY_TICKING);
        if (!bl7 && bl8) {
            if (this.f_01061166 != f_66359703) {
                throw new IllegalStateException();
            }

            this.f_01061166 = c_60332046.m_94260297(this.pos);
            this.m_96011250(this.f_01061166);
        }

        if (bl7 && !bl8) {
            this.f_01061166.complete(f_18643398);
            this.f_01061166 = f_66359703;
        }

        this.f_30935340.m_14867189(this.pos, this::m_35511207, this.f_60002653, this::m_37249046);
        this.f_55513535 = this.f_60002653;
    }

    public static ChunkStatus m_18316989(int i) {
        return i < 33 ? ChunkStatus.FULL_CHUNK : ChunkStatus.m_36707625(i - 33);
    }

    public static ChunkHolder.C_75441385 m_60429249(int i) {
        return f_33747362[MathHelper.clamp(33 - i + 1, 0, f_33747362.length - 1)];
    }

    public boolean m_41668451() {
        return this.f_50019001;
    }

    public void m_36298412() {
        this.f_50019001 = m_60429249(this.f_60002653).m_68311977(ChunkHolder.C_75441385.BORDER);
    }

    public void m_74450548(ImposterProtoChunk imposterProtoChunk) {
        for (int i = 0; i < this.f_15330780.length(); i++) {
            CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> completableFuture = this.f_15330780.get(i);
            if (completableFuture != null) {
                Optional<ChunkAccess> optional = completableFuture.getNow(f_84074002).left();
                if (optional.isPresent() && optional.get() instanceof ProtoChunk) {
                    this.f_15330780.set(i, CompletableFuture.completedFuture(Either.left(imposterProtoChunk)));
                }
            }
        }

        this.m_96011250(CompletableFuture.completedFuture(Either.left(imposterProtoChunk.m_89760510())));
    }

    public interface C_05324453 {
        void m_14867189(ChunkPos chunkPos, IntSupplier intSupplier, int i, IntConsumer intConsumer);
    }

    public interface C_15003952 {
        Stream<ServerPlayerEntity> m_99964897(ChunkPos chunkPos, boolean bl);
    }

    public enum C_75441385 {
        INACCESSIBLE,
        BORDER,
        TICKING,
        ENTITY_TICKING;

        public boolean m_68311977(ChunkHolder.C_75441385 c_75441385) {
            return this.ordinal() >= c_75441385.ordinal();
        }
    }

    public interface C_79647026 {
        ChunkHolder.C_79647026 f_11849484 = new ChunkHolder.C_79647026() {
            @Override
            public String toString() {
                return "UNLOADED";
            }
        };
    }
}

