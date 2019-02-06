package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.util.Either;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.WorldChunkS2CPacket;
import net.minecraft.server.ChunkHolder;
import net.minecraft.server.ChunkMap;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.world.chunk.ServerChunkCache;
import net.minecraft.util.Utils;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.ImposterProtoChunk;
import net.minecraft.world.chunk.ProtoChunk;
import net.minecraft.world.chunk.UpgradeData;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.storage.AnvilChunkStorage;
import net.minecraft.world.gen.structure.StructureStart;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.storage.SavedDataStorage;
import net.minecraft.world.storage.exception.SessionLockException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_60332046 extends C_25820614 {
    private static final Logger f_13317690 = LogManager.getLogger();
    private final Long2ObjectLinkedOpenHashMap<ChunkHolder> f_81853488 = new Long2ObjectLinkedOpenHashMap<>();
    private final ServerWorld f_90630102;
    private final ChunkMap f_63590765;
    private final Executor f_21090113;
    private final ChunkHolder.C_15003952 f_87928117;
    private final AbstractChunkGenerator<?> f_66075486;
    private final Supplier<SavedDataStorage> f_33846313;
    private volatile Long2ObjectLinkedOpenHashMap<ChunkHolder> f_65841868 = this.f_81853488.clone();
    private final LongSet f_91766096 = new LongOpenHashSet();
    private boolean f_86418286;
    private final C_27540468 f_97153118;
    private final C_70178026<C_27540468.C_86767446<Runnable>> f_88160012;
    private final C_70178026<C_27540468.C_86767446<Runnable>> f_84918702;
    private final C_27121018 f_62339408;
    private final C_60332046.C_58751600 f_35264413;
    private final AtomicInteger f_84319169 = new AtomicInteger();
    private final StructureManager f_47017268;
    private final File f_67384067;

    public C_60332046(
        ServerWorld serverWorld,
        File file,
        DataFixer dataFixer,
        StructureManager structureManager,
        Executor executor,
        ChunkHolder.C_15003952 c_15003952,
        Executor executor2,
        C_23010493 c_23010493,
        AbstractChunkGenerator<?> abstractChunkGenerator,
        C_27121018 c_27121018,
        Supplier<SavedDataStorage> supplier
    ) {
        super(dataFixer);
        this.f_47017268 = structureManager;
        this.f_67384067 = serverWorld.getDimension().getType().getDir(file);
        this.f_90630102 = serverWorld;
        this.f_87928117 = c_15003952;
        this.f_66075486 = abstractChunkGenerator;
        this.f_21090113 = executor2;
        C_38572019<Runnable> c_38572019 = C_38572019.m_29112897(executor, "worldgen");
        C_38572019<Runnable> c_385720192 = C_38572019.m_29112897(executor2, "main");
        this.f_62339408 = c_27121018;
        C_38572019<Runnable> c_385720193 = C_38572019.m_29112897(executor, "light");
        this.f_97153118 = new C_27540468(ImmutableList.of(c_38572019, c_385720192, c_385720193), executor, Integer.MAX_VALUE);
        this.f_88160012 = this.f_97153118.m_18093623(c_38572019, false);
        this.f_84918702 = this.f_97153118.m_18093623(c_385720192, false);
        this.f_63590765 = new ChunkMap(
            c_23010493, this, this.f_90630102.getDimension().hasSkyLight(), c_385720193, this.f_97153118.m_18093623(c_385720193, false)
        );
        this.f_35264413 = new C_60332046.C_58751600(executor, executor2);
        this.f_33846313 = supplier;
    }

    protected ChunkMap m_77331163() {
        return this.f_63590765;
    }

    @Nullable
    protected ChunkHolder m_36961692(long l) {
        return this.f_81853488.get(l);
    }

    @Nullable
    protected ChunkHolder m_85625761(long l) {
        return this.f_65841868.get(l);
    }

    protected IntSupplier m_60947495(long l) {
        return () -> {
            ChunkHolder chunkHolder = this.m_85625761(l);
            return chunkHolder == null ? C_14553362.f_15873912 - 1 : Math.min(chunkHolder.m_35511207(), C_14553362.f_15873912 - 1);
        };
    }

    @Environment(EnvType.CLIENT)
    public String m_25963090(ChunkPos chunkPos) {
        ChunkHolder chunkHolder = this.m_85625761(chunkPos.toLong());
        if (chunkHolder == null) {
            return "null";
        }

        String string = chunkHolder.m_45095840() + "\n";
        ChunkStatus chunkStatus = chunkHolder.m_43429543();
        ChunkAccess chunkAccess = chunkHolder.m_07544169();
        if (chunkStatus != null) {
            string = string + "St: §" + chunkStatus.m_10947423() + chunkStatus + '§' + "r\n";
        }

        if (chunkAccess != null) {
            string = string + "Ch: §" + chunkAccess.getStatus().m_10947423() + chunkAccess.getStatus() + '§' + "r\n";
        }

        ChunkHolder.C_75441385 c_75441385 = chunkHolder.m_05387600();
        string = string + "§" + c_75441385.ordinal() + c_75441385;
        return string + '§' + "r";
    }

    private CompletableFuture<Either<List<ChunkAccess>, ChunkHolder.C_79647026>> m_01343159(ChunkPos chunkPos, int i, IntFunction<ChunkStatus> intFunction) {
        List<CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>>> list = Lists.newArrayList();
        int j = chunkPos.x;
        int k = chunkPos.z;

        for (int l = -i; l <= i; l++) {
            for (int m = -i; m <= i; m++) {
                int n = Math.max(Math.abs(m), Math.abs(l));
                final ChunkPos chunkPos2 = new ChunkPos(j + m, k + l);
                long o = chunkPos2.toLong();
                ChunkHolder chunkHolder = this.m_36961692(o);
                if (chunkHolder == null) {
                    return CompletableFuture.completedFuture(Either.right(new ChunkHolder.C_79647026() {
                        @Override
                        public String toString() {
                            return "Unloaded " + chunkPos2.toString();
                        }
                    }));
                }

                ChunkStatus chunkStatus = intFunction.apply(n);
                CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> completableFuture = chunkHolder.m_76831749(chunkStatus, this);
                list.add(completableFuture);
            }
        }

        CompletableFuture<List<Either<ChunkAccess, ChunkHolder.C_79647026>>> completableFuture2 = Utils.m_53647348(list);
        return completableFuture2.thenApply(listx -> {
            List<ChunkAccess> list2 = Lists.newArrayList();
            int l = 0;

            for (final Either<ChunkAccess, ChunkHolder.C_79647026> either : listx) {
                Optional<ChunkAccess> optional = either.left();
                if (!optional.isPresent()) {
                    final int mx = l;
                    return Either.right(new ChunkHolder.C_79647026() {
                        @Override
                        public String toString() {
                            return "Unloaded " + new ChunkPos(j + mx % (i * 2 + 1), k + mx / (i * 2 + 1)) + " " + either.right().get().toString();
                        }
                    });
                }

                list2.add(optional.get());
                l++;
            }

            return Either.left(list2);
        });
    }

    public CompletableFuture<Either<WorldChunk, ChunkHolder.C_79647026>> m_94260297(ChunkPos chunkPos) {
        return this.m_01343159(chunkPos, 2, i -> ChunkStatus.FULL_CHUNK)
            .thenApplyAsync(either -> either.mapLeft(list -> (WorldChunk)list.get(list.size() / 2)), this.f_21090113);
    }

    @Nullable
    private ChunkHolder m_43850918(long l, int i, @Nullable ChunkHolder chunkHolder, int j) {
        if (j > ServerChunkCache.f_31875654 && i > ServerChunkCache.f_31875654) {
            return chunkHolder;
        }

        if (chunkHolder != null) {
            chunkHolder.m_80984410(i);
        }

        if (chunkHolder != null) {
            if (i > ServerChunkCache.f_31875654) {
                this.f_91766096.add(l);
            } else {
                this.f_91766096.remove(l);
            }
        }

        if (i <= ServerChunkCache.f_31875654 && chunkHolder == null) {
            chunkHolder = new ChunkHolder(new ChunkPos(l), i, this.f_63590765, this.f_97153118, this.f_87928117);
            this.f_81853488.put(l, chunkHolder);
            this.f_86418286 = true;
        }

        return chunkHolder;
    }

    @Override
    public void close() throws IOException {
        this.f_97153118.close();
        this.m_31625480(true);
        super.close();
    }

    protected void m_31625480(boolean bl) {
        this.f_65841868.values().stream().map(ChunkHolder::m_07544169).filter(Objects::nonNull).forEach(this::m_12093324);
        if (bl) {
            f_13317690.info("ThreadedAnvilChunkStorage ({}): All chunks are saved", this.f_67384067.getName());
        }
    }

    protected void m_28798491(BooleanSupplier booleanSupplier) {
        if (!this.f_90630102.m_20316284()) {
            LongIterator longIterator = this.f_91766096.iterator();

            for (int i = 0; longIterator.hasNext() && (booleanSupplier.getAsBoolean() || i < 200 || this.f_91766096.size() > 2000); longIterator.remove()) {
                long l = longIterator.nextLong();
                ChunkHolder chunkHolder = this.f_81853488.remove(l);
                if (chunkHolder != null) {
                    this.f_86418286 = true;
                    i++;
                    CompletableFuture<ChunkAccess> completableFuture = chunkHolder.m_49953931();
                    completableFuture.thenAcceptAsync(chunkAccess -> {
                        if (chunkAccess != null) {
                            if (chunkAccess instanceof WorldChunk) {
                                this.f_90630102.m_35277609((WorldChunk)chunkAccess);
                            }

                            this.m_12093324(chunkAccess);

                            for (int ix = 0; ix < 16; ix++) {
                                this.f_63590765.m_45169760(chunkAccess.getPos().x, ix, chunkAccess.getPos().z, true);
                            }

                            this.f_63590765.m_20819690();
                            this.f_62339408.m_26959197(chunkAccess.getPos(), null);
                        }
                    }, this.f_21090113);
                }
            }
        }
    }

    protected void m_51303436() {
        if (this.f_86418286) {
            this.f_65841868 = this.f_81853488.clone();
            this.f_86418286 = false;
        }
    }

    public CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> m_08661669(ChunkHolder chunkHolder, ChunkStatus chunkStatus) {
        ChunkPos chunkPos = chunkHolder.getPos();
        if (chunkStatus == ChunkStatus.EMPTY) {
            return CompletableFuture.supplyAsync(() -> {
                try {
                    NbtCompound nbtCompound = this.m_12768904(chunkPos);
                    if (nbtCompound != null) {
                        boolean bl = nbtCompound.contains("Level", 10) && nbtCompound.getCompound("Level").contains("Status", 8);
                        if (bl) {
                            ChunkAccess chunkAccess = AnvilChunkStorage.writeSectionsToNbt(this.f_90630102, this.f_47017268, chunkPos, nbtCompound);
                            chunkAccess.setLastSaveTime(this.f_90630102.getTime());
                            return Either.left(chunkAccess);
                        }

                        f_13317690.error("Chunk file at {} is missing level data, skipping", chunkPos);
                    }
                } catch (CrashException crashException) {
                    throw crashException;
                } catch (Exception exception) {
                    f_13317690.error("Couldn't load chunk", exception);
                }

                return Either.left(new ProtoChunk(chunkPos, UpgradeData.EMPTY));
            }, this.f_21090113);
        }

        CompletableFuture<Either<List<ChunkAccess>, ChunkHolder.C_79647026>> completableFuture = this.m_01343159(
            chunkPos, chunkStatus.getRange(), i -> this.m_94280115(chunkStatus, i)
        );
        return completableFuture.thenComposeAsync(
            either -> either.map(
                list -> {
                    try {
                        CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> completableFuturex = chunkStatus.run(
                                this.f_90630102, this.f_66075486, this.f_47017268, this.f_63590765, this::m_19681106, (List<ChunkAccess>)list
                            )
                            .thenApply(Either::left);
                        this.f_62339408.m_26959197(chunkPos, chunkStatus);
                        return completableFuturex;
                    } catch (Exception exception) {
                        CrashReport crashReport = CrashReport.of(exception, "Exception generating new chunk");
                        CrashReportCategory crashReportCategory = crashReport.addCategory("Chunk to be generated");
                        crashReportCategory.add("Location", String.format("%d,%d", chunkPos.x, chunkPos.z));
                        crashReportCategory.add("Position hash", ChunkPos.toLong(chunkPos.x, chunkPos.z));
                        crashReportCategory.add("Generator", this.f_66075486);
                        throw new CrashException(crashReport);
                    }
                },
                c_79647026 -> CompletableFuture.completedFuture(Either.right(c_79647026))
            ),
            runnable -> this.f_88160012.tell(C_27540468.m_33300236(chunkHolder, runnable))
        );
    }

    private ChunkStatus m_94280115(ChunkStatus chunkStatus, int i) {
        ChunkStatus chunkStatus2;
        if (i == 0) {
            chunkStatus2 = chunkStatus.m_49204464();
        } else {
            chunkStatus2 = ChunkStatus.m_36707625(ChunkStatus.m_18089344(chunkStatus) + i);
        }

        return chunkStatus2;
    }

    public CompletableFuture<ChunkAccess> m_19681106(ChunkAccess chunkAccess) {
        ChunkPos chunkPos = chunkAccess.getPos();
        ChunkHolder chunkHolder = this.m_85625761(chunkPos.toLong());
        if (chunkHolder == null) {
            throw new IllegalStateException("No chunk holder while trying to convert to full chunk: " + chunkPos);
        } else {
            return CompletableFuture.supplyAsync(() -> {
                WorldChunk worldChunk;
                if (chunkAccess instanceof ImposterProtoChunk) {
                    worldChunk = ((ImposterProtoChunk)chunkAccess).m_89760510();
                } else {
                    worldChunk = new WorldChunk(this.f_90630102, (ProtoChunk)chunkAccess);
                }

                worldChunk.m_26577299(() -> ChunkHolder.m_60429249(chunkHolder.m_45095840()));
                worldChunk.load();
                return worldChunk;
            }, runnable -> this.f_84918702.tell(C_27540468.m_33300236(chunkHolder, () -> this.f_21090113.execute(runnable))));
        }
    }

    public CompletableFuture<Either<WorldChunk, ChunkHolder.C_79647026>> m_90510736(ChunkHolder chunkHolder) {
        ChunkPos chunkPos = chunkHolder.getPos();
        CompletableFuture<Either<List<ChunkAccess>, ChunkHolder.C_79647026>> completableFuture = this.m_01343159(chunkPos, 1, i -> ChunkStatus.FULL_CHUNK);
        CompletableFuture<Either<WorldChunk, ChunkHolder.C_79647026>> completableFuture2 = completableFuture.thenApplyAsync(either -> either.flatMap(list -> {
            final WorldChunk worldChunk = (WorldChunk)list.get(list.size() / 2);
            if (!Objects.equals(chunkPos, worldChunk.getPos())) {
                throw new IllegalStateException();
            }

            if (!worldChunk.isLoaded()) {
                return Either.right(new ChunkHolder.C_79647026() {
                    @Override
                    public String toString() {
                        return "Not isLoaded " + worldChunk.getPos().toString();
                    }
                });
            }

            worldChunk.doPostProcessing();
            return Either.left(worldChunk);
        }), runnable -> this.f_84918702.tell(C_27540468.m_33300236(chunkHolder, () -> this.f_21090113.execute(runnable))));
        completableFuture2.thenAcceptAsync(either -> either.mapLeft(worldChunk -> {
            this.f_84319169.getAndIncrement();
            Packet<?>[] packets = new Packet[2];
            this.f_87928117.m_75267705(chunkPos, false, true).forEach(serverPlayerEntity -> {
                if (packets[0] == null) {
                    packets[0] = new WorldChunkS2CPacket(worldChunk, 65535);
                    packets[1] = new C_08834914(worldChunk.getPos(), this.f_63590765);
                }

                serverPlayerEntity.m_93900877(chunkPos, packets[0], packets[1]);
            });
            return Either.left(worldChunk);
        }), runnable -> this.f_84918702.tell(C_27540468.m_33300236(chunkHolder, () -> this.f_21090113.execute(runnable))));
        return completableFuture2;
    }

    public int m_79453447() {
        return this.f_84319169.get();
    }

    private void m_12093324(ChunkAccess chunkAccess) {
        if (chunkAccess.isDirty()) {
            try {
                this.f_90630102.m_75538572();
            } catch (SessionLockException sessionLockException) {
                f_13317690.error("Couldn't save chunk; already in use by another instance of Minecraft?", sessionLockException);
                return;
            }

            chunkAccess.setLastSaveTime(this.f_90630102.getTime());
            chunkAccess.setDirty(false);
            ChunkPos chunkPos = chunkAccess.getPos();

            try {
                ChunkStatus chunkStatus = chunkAccess.getStatus();
                if (chunkStatus.getChunkType() != ChunkStatus.ChunkType.WORLD_CHUNK) {
                    NbtCompound nbtCompound = this.m_12768904(chunkPos);
                    if (nbtCompound != null && AnvilChunkStorage.getChunkType(nbtCompound) == ChunkStatus.ChunkType.WORLD_CHUNK) {
                        return;
                    }

                    if (chunkStatus == ChunkStatus.EMPTY && chunkAccess.getStructureStarts().values().stream().noneMatch(StructureStart::m_42672907)) {
                        return;
                    }
                }

                NbtCompound nbtCompound2 = AnvilChunkStorage.m_65663774(this.f_90630102, chunkAccess);
                this.m_69077461(chunkPos, nbtCompound2);
            } catch (Exception exception) {
                f_13317690.error("Failed to save chunk {},{}", chunkPos.x, chunkPos.z, exception);
            }
        }
    }

    protected void m_77213616(int i, int j) {
        for (ChunkHolder chunkHolder : this.f_81853488.values()) {
            ChunkPos chunkPos = chunkHolder.getPos();
            Packet<?>[] packets = new Packet[2];
            this.f_87928117.m_99964897(chunkPos, false).forEach(serverPlayerEntity -> {
                int k = ServerChunkCache.m_97828905(chunkPos, serverPlayerEntity);
                boolean bl = k <= i;
                boolean bl2 = k <= j;
                this.m_55480450(serverPlayerEntity, chunkPos, packets, bl, bl2);
            });
        }
    }

    protected void m_55480450(ServerPlayerEntity serverPlayerEntity, ChunkPos chunkPos, Packet<?>[] packets, boolean bl, boolean bl2) {
        if (serverPlayerEntity.world == this.f_90630102) {
            if (bl2 && !bl) {
                ChunkHolder chunkHolder = this.m_85625761(chunkPos.toLong());
                if (chunkHolder != null) {
                    WorldChunk worldChunk = chunkHolder.m_80853977();
                    if (worldChunk != null) {
                        if (packets[0] == null) {
                            packets[0] = new WorldChunkS2CPacket(worldChunk, 65535);
                            packets[1] = new C_08834914(chunkPos, this.f_63590765);
                        }

                        serverPlayerEntity.m_93900877(chunkPos, packets[0], packets[1]);
                    }
                }
            }

            if (!bl2 && bl) {
                serverPlayerEntity.m_84085736(chunkPos);
            }
        }
    }

    public int m_92923281() {
        return this.f_65841868.size();
    }

    protected C_60332046.C_58751600 m_64107165() {
        return this.f_35264413;
    }

    protected ObjectBidirectionalIterator<Entry<ChunkHolder>> m_35163247() {
        return this.f_65841868.long2ObjectEntrySet().fastIterator();
    }

    @Nullable
    private NbtCompound m_12768904(ChunkPos chunkPos) throws IOException {
        NbtCompound nbtCompound = this.m_46246189(chunkPos);
        return nbtCompound == null ? null : this.m_34071739(this.f_90630102.getDimension().getType(), this.f_33846313, nbtCompound);
    }

    @Override
    protected File m_26301975() {
        return new File(this.f_67384067, "region");
    }

    class C_58751600 extends C_41155727 {
        protected C_58751600(Executor executor, Executor executor2) {
            super(executor, executor2);
        }

        @Override
        protected boolean m_18035266(long l) {
            return C_60332046.this.f_91766096.contains(l);
        }

        @Nullable
        @Override
        protected ChunkHolder m_60684065(long l) {
            return C_60332046.this.m_36961692(l);
        }

        @Nullable
        @Override
        protected ChunkHolder m_67681392(long l, int i, @Nullable ChunkHolder chunkHolder, int j) {
            return C_60332046.this.m_43850918(l, i, chunkHolder, j);
        }
    }
}

