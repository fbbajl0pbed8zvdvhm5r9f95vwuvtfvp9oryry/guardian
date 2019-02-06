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

public class C_6792903 extends C_5798871 {
    private static final Logger f_4911577 = LogManager.getLogger();
    private final Long2ObjectLinkedOpenHashMap<ChunkHolder> f_4799935 = new Long2ObjectLinkedOpenHashMap<>();
    private final ServerWorld f_6996610;
    private final ChunkMap f_8539950;
    private final Executor f_5905684;
    private final ChunkHolder.C_0417715 f_3266989;
    private final AbstractChunkGenerator<?> f_2384756;
    private final Supplier<SavedDataStorage> f_9018348;
    private volatile Long2ObjectLinkedOpenHashMap<ChunkHolder> f_0460946 = this.f_4799935.clone();
    private final LongSet f_6797124 = new LongOpenHashSet();
    private boolean f_1616625;
    private final C_5409725 f_7651360;
    private final C_6600273<C_5409725.C_6769437<Runnable>> f_8334529;
    private final C_6600273<C_5409725.C_6769437<Runnable>> f_7965259;
    private final C_9126287 f_0604880;
    private final C_6792903.C_5673942 f_7784404;
    private final AtomicInteger f_2002348 = new AtomicInteger();
    private final StructureManager f_8503693;
    private final File f_7413554;

    public C_6792903(
        ServerWorld serverWorld,
        File file,
        DataFixer dataFixer,
        StructureManager structureManager,
        Executor executor,
        ChunkHolder.C_0417715 c_0417715,
        Executor executor2,
        C_4983465 c_4983465,
        AbstractChunkGenerator<?> abstractChunkGenerator,
        C_9126287 c_9126287,
        Supplier<SavedDataStorage> supplier
    ) {
        super(dataFixer);
        this.f_8503693 = structureManager;
        this.f_7413554 = serverWorld.getDimension().getType().getDir(file);
        this.f_6996610 = serverWorld;
        this.f_3266989 = c_0417715;
        this.f_2384756 = abstractChunkGenerator;
        this.f_5905684 = executor2;
        C_7154685<Runnable> c_7154685 = C_7154685.m_6029101(executor, "worldgen");
        C_7154685<Runnable> c_71546852 = C_7154685.m_6029101(executor2, "main");
        this.f_0604880 = c_9126287;
        C_7154685<Runnable> c_71546853 = C_7154685.m_6029101(executor, "light");
        this.f_7651360 = new C_5409725(ImmutableList.of(c_7154685, c_71546852, c_71546853), executor, Integer.MAX_VALUE);
        this.f_8334529 = this.f_7651360.m_0163845(c_7154685, false);
        this.f_7965259 = this.f_7651360.m_0163845(c_71546852, false);
        this.f_8539950 = new ChunkMap(c_4983465, this, this.f_6996610.getDimension().hasSkyLight(), c_71546853, this.f_7651360.m_0163845(c_71546853, false));
        this.f_7784404 = new C_6792903.C_5673942(executor, executor2);
        this.f_9018348 = supplier;
    }

    protected ChunkMap m_1796994() {
        return this.f_8539950;
    }

    @Nullable
    protected ChunkHolder m_9197767(long l) {
        return this.f_4799935.get(l);
    }

    @Nullable
    protected ChunkHolder m_5505302(long l) {
        return this.f_0460946.get(l);
    }

    protected IntSupplier m_6736554(long l) {
        return () -> {
            ChunkHolder chunkHolder = this.m_5505302(l);
            return chunkHolder == null ? C_2369076.f_9708739 - 1 : Math.min(chunkHolder.m_3991284(), C_2369076.f_9708739 - 1);
        };
    }

    @Environment(EnvType.CLIENT)
    public String m_3448141(ChunkPos chunkPos) {
        ChunkHolder chunkHolder = this.m_5505302(chunkPos.toLong());
        if (chunkHolder == null) {
            return "null";
        }

        String string = chunkHolder.m_1169452() + "\n";
        ChunkStatus chunkStatus = chunkHolder.m_6053616();
        ChunkAccess chunkAccess = chunkHolder.m_1358760();
        if (chunkStatus != null) {
            string = string + "St: §" + chunkStatus.m_0881561() + chunkStatus + '§' + "r\n";
        }

        if (chunkAccess != null) {
            string = string + "Ch: §" + chunkAccess.getStatus().m_0881561() + chunkAccess.getStatus() + '§' + "r\n";
        }

        ChunkHolder.C_7318955 c_7318955 = chunkHolder.m_1602626();
        string = string + "§" + c_7318955.ordinal() + c_7318955;
        return string + '§' + "r";
    }

    private CompletableFuture<Either<List<ChunkAccess>, ChunkHolder.C_7867660>> m_7472446(ChunkPos chunkPos, int i, IntFunction<ChunkStatus> intFunction) {
        List<CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>>> list = Lists.newArrayList();
        int j = chunkPos.x;
        int k = chunkPos.z;

        for (int l = -i; l <= i; l++) {
            for (int m = -i; m <= i; m++) {
                int n = Math.max(Math.abs(m), Math.abs(l));
                final ChunkPos chunkPos2 = new ChunkPos(j + m, k + l);
                long o = chunkPos2.toLong();
                ChunkHolder chunkHolder = this.m_9197767(o);
                if (chunkHolder == null) {
                    return CompletableFuture.completedFuture(Either.right(new ChunkHolder.C_7867660() {
                        @Override
                        public String toString() {
                            return "Unloaded " + chunkPos2.toString();
                        }
                    }));
                }

                ChunkStatus chunkStatus = intFunction.apply(n);
                CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> completableFuture = chunkHolder.m_0883002(chunkStatus, this);
                list.add(completableFuture);
            }
        }

        CompletableFuture<List<Either<ChunkAccess, ChunkHolder.C_7867660>>> completableFuture2 = Utils.m_7512452(list);
        return completableFuture2.thenApply(listx -> {
            List<ChunkAccess> list2 = Lists.newArrayList();
            int l = 0;

            for (final Either<ChunkAccess, ChunkHolder.C_7867660> either : listx) {
                Optional<ChunkAccess> optional = either.left();
                if (!optional.isPresent()) {
                    final int mx = l;
                    return Either.right(new ChunkHolder.C_7867660() {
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

    public CompletableFuture<Either<WorldChunk, ChunkHolder.C_7867660>> m_0705644(ChunkPos chunkPos) {
        return this.m_7472446(chunkPos, 2, i -> ChunkStatus.FULL_CHUNK)
            .thenApplyAsync(either -> either.mapLeft(list -> (WorldChunk)list.get(list.size() / 2)), this.f_5905684);
    }

    @Nullable
    private ChunkHolder m_5838186(long l, int i, @Nullable ChunkHolder chunkHolder, int j) {
        if (j > ServerChunkCache.f_8714914 && i > ServerChunkCache.f_8714914) {
            return chunkHolder;
        }

        if (chunkHolder != null) {
            chunkHolder.m_9637996(i);
        }

        if (chunkHolder != null) {
            if (i > ServerChunkCache.f_8714914) {
                this.f_6797124.add(l);
            } else {
                this.f_6797124.remove(l);
            }
        }

        if (i <= ServerChunkCache.f_8714914 && chunkHolder == null) {
            chunkHolder = new ChunkHolder(new ChunkPos(l), i, this.f_8539950, this.f_7651360, this.f_3266989);
            this.f_4799935.put(l, chunkHolder);
            this.f_1616625 = true;
        }

        return chunkHolder;
    }

    @Override
    public void close() throws IOException {
        this.f_7651360.close();
        this.m_8857664(true);
        super.close();
    }

    protected void m_8857664(boolean bl) {
        this.f_0460946.values().stream().map(ChunkHolder::m_1358760).filter(Objects::nonNull).forEach(this::m_0639104);
        if (bl) {
            f_4911577.info("ThreadedAnvilChunkStorage ({}): All chunks are saved", this.f_7413554.getName());
        }
    }

    protected void m_1986821(BooleanSupplier booleanSupplier) {
        if (!this.f_6996610.m_4213525()) {
            LongIterator longIterator = this.f_6797124.iterator();

            for (int i = 0; longIterator.hasNext() && (booleanSupplier.getAsBoolean() || i < 200 || this.f_6797124.size() > 2000); longIterator.remove()) {
                long l = longIterator.nextLong();
                ChunkHolder chunkHolder = this.f_4799935.remove(l);
                if (chunkHolder != null) {
                    this.f_1616625 = true;
                    i++;
                    CompletableFuture<ChunkAccess> completableFuture = chunkHolder.m_1243352();
                    completableFuture.thenAcceptAsync(chunkAccess -> {
                        if (chunkAccess != null) {
                            if (chunkAccess instanceof WorldChunk) {
                                this.f_6996610.m_7280444((WorldChunk)chunkAccess);
                            }

                            this.m_0639104(chunkAccess);

                            for (int ix = 0; ix < 16; ix++) {
                                this.f_8539950.m_3567210(chunkAccess.getPos().x, ix, chunkAccess.getPos().z, true);
                            }

                            this.f_8539950.m_8792114();
                            this.f_0604880.m_1692224(chunkAccess.getPos(), null);
                        }
                    }, this.f_5905684);
                }
            }
        }
    }

    protected void m_7724926() {
        if (this.f_1616625) {
            this.f_0460946 = this.f_4799935.clone();
            this.f_1616625 = false;
        }
    }

    public CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> m_0623639(ChunkHolder chunkHolder, ChunkStatus chunkStatus) {
        ChunkPos chunkPos = chunkHolder.getPos();
        if (chunkStatus == ChunkStatus.EMPTY) {
            return CompletableFuture.supplyAsync(() -> {
                try {
                    NbtCompound nbtCompound = this.m_7669841(chunkPos);
                    if (nbtCompound != null) {
                        boolean bl = nbtCompound.contains("Level", 10) && nbtCompound.getCompound("Level").contains("Status", 8);
                        if (bl) {
                            ChunkAccess chunkAccess = AnvilChunkStorage.writeSectionsToNbt(this.f_6996610, this.f_8503693, chunkPos, nbtCompound);
                            chunkAccess.setLastSaveTime(this.f_6996610.getTime());
                            return Either.left(chunkAccess);
                        }

                        f_4911577.error("Chunk file at {} is missing level data, skipping", chunkPos);
                    }
                } catch (CrashException crashException) {
                    throw crashException;
                } catch (Exception exception) {
                    f_4911577.error("Couldn't load chunk", exception);
                }

                return Either.left(new ProtoChunk(chunkPos, UpgradeData.EMPTY));
            }, this.f_5905684);
        }

        CompletableFuture<Either<List<ChunkAccess>, ChunkHolder.C_7867660>> completableFuture = this.m_7472446(
            chunkPos, chunkStatus.getRange(), i -> this.m_9416137(chunkStatus, i)
        );
        return completableFuture.thenComposeAsync(
            either -> either.map(
                list -> {
                    try {
                        CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> completableFuturex = chunkStatus.run(
                                this.f_6996610, this.f_2384756, this.f_8503693, this.f_8539950, this::m_2163571, (List<ChunkAccess>)list
                            )
                            .thenApply(Either::left);
                        this.f_0604880.m_1692224(chunkPos, chunkStatus);
                        return completableFuturex;
                    } catch (Exception exception) {
                        CrashReport crashReport = CrashReport.of(exception, "Exception generating new chunk");
                        CrashReportCategory crashReportCategory = crashReport.addCategory("Chunk to be generated");
                        crashReportCategory.add("Location", String.format("%d,%d", chunkPos.x, chunkPos.z));
                        crashReportCategory.add("Position hash", ChunkPos.toLong(chunkPos.x, chunkPos.z));
                        crashReportCategory.add("Generator", this.f_2384756);
                        throw new CrashException(crashReport);
                    }
                },
                c_7867660 -> CompletableFuture.completedFuture(Either.right(c_7867660))
            ),
            runnable -> this.f_8334529.tell(C_5409725.m_0094145(chunkHolder, runnable))
        );
    }

    private ChunkStatus m_9416137(ChunkStatus chunkStatus, int i) {
        ChunkStatus chunkStatus2;
        if (i == 0) {
            chunkStatus2 = chunkStatus.m_4282424();
        } else {
            chunkStatus2 = ChunkStatus.m_8278601(ChunkStatus.m_0650033(chunkStatus) + i);
        }

        return chunkStatus2;
    }

    public CompletableFuture<ChunkAccess> m_2163571(ChunkAccess chunkAccess) {
        ChunkPos chunkPos = chunkAccess.getPos();
        ChunkHolder chunkHolder = this.m_5505302(chunkPos.toLong());
        if (chunkHolder == null) {
            throw new IllegalStateException("No chunk holder while trying to convert to full chunk: " + chunkPos);
        } else {
            return CompletableFuture.supplyAsync(() -> {
                WorldChunk worldChunk;
                if (chunkAccess instanceof ImposterProtoChunk) {
                    worldChunk = ((ImposterProtoChunk)chunkAccess).m_8442175();
                } else {
                    worldChunk = new WorldChunk(this.f_6996610, (ProtoChunk)chunkAccess);
                }

                worldChunk.m_6551237(() -> ChunkHolder.m_8368201(chunkHolder.m_1169452()));
                worldChunk.load();
                return worldChunk;
            }, runnable -> this.f_7965259.tell(C_5409725.m_0094145(chunkHolder, () -> this.f_5905684.execute(runnable))));
        }
    }

    public CompletableFuture<Either<WorldChunk, ChunkHolder.C_7867660>> m_2796011(ChunkHolder chunkHolder) {
        ChunkPos chunkPos = chunkHolder.getPos();
        CompletableFuture<Either<List<ChunkAccess>, ChunkHolder.C_7867660>> completableFuture = this.m_7472446(chunkPos, 1, i -> ChunkStatus.FULL_CHUNK);
        CompletableFuture<Either<WorldChunk, ChunkHolder.C_7867660>> completableFuture2 = completableFuture.thenApplyAsync(either -> either.flatMap(list -> {
            final WorldChunk worldChunk = (WorldChunk)list.get(list.size() / 2);
            if (!Objects.equals(chunkPos, worldChunk.getPos())) {
                throw new IllegalStateException();
            }

            if (!worldChunk.isLoaded()) {
                return Either.right(new ChunkHolder.C_7867660() {
                    @Override
                    public String toString() {
                        return "Not isLoaded " + worldChunk.getPos().toString();
                    }
                });
            }

            worldChunk.doPostProcessing();
            return Either.left(worldChunk);
        }), runnable -> this.f_7965259.tell(C_5409725.m_0094145(chunkHolder, () -> this.f_5905684.execute(runnable))));
        completableFuture2.thenAcceptAsync(either -> either.mapLeft(worldChunk -> {
            this.f_2002348.getAndIncrement();
            Packet<?>[] packets = new Packet[2];
            this.f_3266989.m_0671356(chunkPos, false, true).forEach(serverPlayerEntity -> {
                if (packets[0] == null) {
                    packets[0] = new WorldChunkS2CPacket(worldChunk, 65535);
                    packets[1] = new C_8168133(worldChunk.getPos(), this.f_8539950);
                }

                serverPlayerEntity.m_0015132(chunkPos, packets[0], packets[1]);
            });
            return Either.left(worldChunk);
        }), runnable -> this.f_7965259.tell(C_5409725.m_0094145(chunkHolder, () -> this.f_5905684.execute(runnable))));
        return completableFuture2;
    }

    public int m_0988070() {
        return this.f_2002348.get();
    }

    private void m_0639104(ChunkAccess chunkAccess) {
        if (chunkAccess.isDirty()) {
            try {
                this.f_6996610.m_9613882();
            } catch (SessionLockException sessionLockException) {
                f_4911577.error("Couldn't save chunk; already in use by another instance of Minecraft?", sessionLockException);
                return;
            }

            chunkAccess.setLastSaveTime(this.f_6996610.getTime());
            chunkAccess.setDirty(false);
            ChunkPos chunkPos = chunkAccess.getPos();

            try {
                ChunkStatus chunkStatus = chunkAccess.getStatus();
                if (chunkStatus.getChunkType() != ChunkStatus.ChunkType.WORLD_CHUNK) {
                    NbtCompound nbtCompound = this.m_7669841(chunkPos);
                    if (nbtCompound != null && AnvilChunkStorage.getChunkType(nbtCompound) == ChunkStatus.ChunkType.WORLD_CHUNK) {
                        return;
                    }

                    if (chunkStatus == ChunkStatus.EMPTY && chunkAccess.getStructureStarts().values().stream().noneMatch(StructureStart::m_7468581)) {
                        return;
                    }
                }

                NbtCompound nbtCompound2 = AnvilChunkStorage.m_6783567(this.f_6996610, chunkAccess);
                this.m_2859614(chunkPos, nbtCompound2);
            } catch (Exception exception) {
                f_4911577.error("Failed to save chunk {},{}", chunkPos.x, chunkPos.z, exception);
            }
        }
    }

    protected void m_0588788(int i, int j) {
        for (ChunkHolder chunkHolder : this.f_4799935.values()) {
            ChunkPos chunkPos = chunkHolder.getPos();
            Packet<?>[] packets = new Packet[2];
            this.f_3266989.m_0510253(chunkPos, false).forEach(serverPlayerEntity -> {
                int k = ServerChunkCache.m_7366936(chunkPos, serverPlayerEntity);
                boolean bl = k <= i;
                boolean bl2 = k <= j;
                this.m_7586484(serverPlayerEntity, chunkPos, packets, bl, bl2);
            });
        }
    }

    protected void m_7586484(ServerPlayerEntity serverPlayerEntity, ChunkPos chunkPos, Packet<?>[] packets, boolean bl, boolean bl2) {
        if (serverPlayerEntity.world == this.f_6996610) {
            if (bl2 && !bl) {
                ChunkHolder chunkHolder = this.m_5505302(chunkPos.toLong());
                if (chunkHolder != null) {
                    WorldChunk worldChunk = chunkHolder.m_7951067();
                    if (worldChunk != null) {
                        if (packets[0] == null) {
                            packets[0] = new WorldChunkS2CPacket(worldChunk, 65535);
                            packets[1] = new C_8168133(chunkPos, this.f_8539950);
                        }

                        serverPlayerEntity.m_0015132(chunkPos, packets[0], packets[1]);
                    }
                }
            }

            if (!bl2 && bl) {
                serverPlayerEntity.m_1175838(chunkPos);
            }
        }
    }

    public int m_6728158() {
        return this.f_0460946.size();
    }

    protected C_6792903.C_5673942 m_5233415() {
        return this.f_7784404;
    }

    protected ObjectBidirectionalIterator<Entry<ChunkHolder>> m_1784332() {
        return this.f_0460946.long2ObjectEntrySet().fastIterator();
    }

    @Nullable
    private NbtCompound m_7669841(ChunkPos chunkPos) throws IOException {
        NbtCompound nbtCompound = this.m_3127405(chunkPos);
        return nbtCompound == null ? null : this.m_7550732(this.f_6996610.getDimension().getType(), this.f_9018348, nbtCompound);
    }

    @Override
    protected File m_5425969() {
        return new File(this.f_7413554, "region");
    }

    class C_5673942 extends C_1166271 {
        protected C_5673942(Executor executor, Executor executor2) {
            super(executor, executor2);
        }

        @Override
        protected boolean m_0213106(long l) {
            return C_6792903.this.f_6797124.contains(l);
        }

        @Nullable
        @Override
        protected ChunkHolder m_1614636(long l) {
            return C_6792903.this.m_9197767(l);
        }

        @Nullable
        @Override
        protected ChunkHolder m_2717151(long l, int i, @Nullable ChunkHolder chunkHolder, int j) {
            return C_6792903.this.m_5838186(l, i, chunkHolder, j);
        }
    }
}

