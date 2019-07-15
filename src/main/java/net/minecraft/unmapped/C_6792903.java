package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.google.common.collect.Sets;
import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.util.Either;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import java.io.File;
import java.io.IOException;
import java.io.Writer;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonPart;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.AttachEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityPassengersS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldChunkS2CPacket;
import net.minecraft.server.ChunkHolder;
import net.minecraft.server.ChunkMap;
import net.minecraft.server.TrackedEntity;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.BlockableEventLoop;
import net.minecraft.util.TypeInstanceMultiMap;
import net.minecraft.util.Utils;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.SectionPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameRules;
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
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_6792903 extends C_5798871 implements ChunkHolder.C_0417715 {
    private static final Logger f_4911577 = LogManager.getLogger();
    public static final int f_6981430 = 33 + ChunkStatus.m_2492549();
    private final Long2ObjectLinkedOpenHashMap<ChunkHolder> f_4799935 = new Long2ObjectLinkedOpenHashMap<>();
    private volatile Long2ObjectLinkedOpenHashMap<ChunkHolder> f_0460946 = this.f_4799935.clone();
    private final Long2ObjectLinkedOpenHashMap<ChunkHolder> f_8199783 = new Long2ObjectLinkedOpenHashMap<>();
    private final LongSet f_4971428 = new LongOpenHashSet();
    private final ServerWorld f_6996610;
    private final ChunkMap f_8539950;
    private final BlockableEventLoop<Runnable> f_5905684;
    private final AbstractChunkGenerator<?> f_2384756;
    private final Supplier<SavedDataStorage> f_9018348;
    private final C_6863048 f_2115660;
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
    private final C_3480970 f_8241918 = new C_3480970();
    private final Int2ObjectMap<C_6792903.C_4463853> f_8953379 = new Int2ObjectOpenHashMap<>();
    private final Queue<Runnable> f_5149913 = Queues.newConcurrentLinkedQueue();
    private int f_9969436;

    public C_6792903(
        ServerWorld serverWorld,
        File file,
        DataFixer dataFixer,
        StructureManager structureManager,
        Executor executor,
        BlockableEventLoop<Runnable> blockableEventLoop,
        C_4983465 c_4983465,
        AbstractChunkGenerator<?> abstractChunkGenerator,
        C_9126287 c_9126287,
        Supplier<SavedDataStorage> supplier,
        int i
    ) {
        super(new File(serverWorld.getDimension().getType().getDir(file), "region"), dataFixer);
        this.f_8503693 = structureManager;
        this.f_7413554 = serverWorld.getDimension().getType().getDir(file);
        this.f_6996610 = serverWorld;
        this.f_2384756 = abstractChunkGenerator;
        this.f_5905684 = blockableEventLoop;
        C_7154685<Runnable> c_7154685 = C_7154685.m_6029101(executor, "worldgen");
        C_6600273<Runnable> c_6600273 = C_6600273.m_8092147("main", blockableEventLoop::tell);
        this.f_0604880 = c_9126287;
        C_7154685<Runnable> c_71546852 = C_7154685.m_6029101(executor, "light");
        this.f_7651360 = new C_5409725(ImmutableList.of(c_7154685, c_6600273, c_71546852), executor, Integer.MAX_VALUE);
        this.f_8334529 = this.f_7651360.m_0163845(c_7154685, false);
        this.f_7965259 = this.f_7651360.m_0163845(c_6600273, false);
        this.f_8539950 = new ChunkMap(c_4983465, this, this.f_6996610.getDimension().hasSkyLight(), c_71546852, this.f_7651360.m_0163845(c_71546852, false));
        this.f_7784404 = new C_6792903.C_5673942(executor, blockableEventLoop);
        this.f_9018348 = supplier;
        this.f_2115660 = new C_6863048(new File(this.f_7413554, "poi"), dataFixer);
        this.m_0588788(i);
    }

    private static double m_6560581(ChunkPos chunkPos, Entity entity) {
        double d = chunkPos.x * 16 + 8;
        double e = chunkPos.z * 16 + 8;
        double f = d - entity.x;
        double g = e - entity.z;
        return f * f + g * g;
    }

    private static int m_8579892(ChunkPos chunkPos, ServerPlayerEntity serverPlayerEntity, boolean bl) {
        int i;
        int j;
        if (bl) {
            SectionPos sectionPos = serverPlayerEntity.m_7607614();
            i = sectionPos.x();
            j = sectionPos.z();
        } else {
            i = MathHelper.floor(serverPlayerEntity.x / 16.0);
            j = MathHelper.floor(serverPlayerEntity.z / 16.0);
        }

        return m_2985431(chunkPos, i, j);
    }

    private static int m_2985431(ChunkPos chunkPos, int i, int j) {
        int k = chunkPos.x - i;
        int l = chunkPos.z - j;
        return Math.max(Math.abs(k), Math.abs(l));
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
        if (j > f_6981430 && i > f_6981430) {
            return chunkHolder;
        }

        if (chunkHolder != null) {
            chunkHolder.m_9637996(i);
        }

        if (chunkHolder != null) {
            if (i > f_6981430) {
                this.f_6797124.add(l);
            } else {
                this.f_6797124.remove(l);
            }
        }

        if (i <= f_6981430 && chunkHolder == null) {
            chunkHolder = this.f_8199783.remove(l);
            if (chunkHolder != null) {
                chunkHolder.m_9637996(i);
            } else {
                chunkHolder = new ChunkHolder(new ChunkPos(l), i, this.f_8539950, this.f_7651360, this);
            }

            this.f_4799935.put(l, chunkHolder);
            this.f_1616625 = true;
        }

        return chunkHolder;
    }

    @Override
    public void close() throws IOException {
        this.f_7651360.close();
        this.f_2115660.close();
        super.close();
    }

    protected void m_8857664(boolean bl) {
        if (bl) {
            List<ChunkHolder> list = this.f_0460946.values().stream().filter(ChunkHolder::m_1507625).peek(ChunkHolder::m_9141331).collect(Collectors.toList());
            MutableBoolean mutableBoolean = new MutableBoolean();

            do {
                mutableBoolean.setFalse();
                list.stream()
                    .map(chunkHolder -> {
                        CompletableFuture<ChunkAccess> completableFuture;
                        do {
                            completableFuture = chunkHolder.m_1243352();
                            this.f_5905684.managedBlock(completableFuture::isDone);
                        } while (completableFuture != chunkHolder.m_1243352());

                        return completableFuture.join();
                    })
                    .filter(chunkAccess -> chunkAccess instanceof ImposterProtoChunk || chunkAccess instanceof WorldChunk)
                    .filter(this::m_0639104)
                    .forEach(chunkAccess -> mutableBoolean.setTrue());
            } while (mutableBoolean.isTrue());

            this.m_0713750(() -> true);
            f_4911577.info("ThreadedAnvilChunkStorage ({}): All chunks are saved", this.f_7413554.getName());
        } else {
            this.f_0460946.values().stream().filter(ChunkHolder::m_1507625).forEach(chunkHolder -> {
                ChunkAccess chunkAccess = chunkHolder.m_1243352().getNow(null);
                if (chunkAccess instanceof ImposterProtoChunk || chunkAccess instanceof WorldChunk) {
                    this.m_0639104(chunkAccess);
                    chunkHolder.m_9141331();
                }
            });
        }
    }

    protected void m_1986821(BooleanSupplier booleanSupplier) {
        C_5142493 c_5142493 = this.f_6996610.m_6826177();
        c_5142493.push("poi");
        this.f_2115660.m_1340669(booleanSupplier);
        c_5142493.swap("chunk_unload");
        if (!this.f_6996610.m_4213525()) {
            this.m_0713750(booleanSupplier);
        }

        c_5142493.pop();
    }

    private void m_0713750(BooleanSupplier booleanSupplier) {
        LongIterator longIterator = this.f_6797124.iterator();

        for (int i = 0; longIterator.hasNext() && (booleanSupplier.getAsBoolean() || i < 200 || this.f_6797124.size() > 2000); longIterator.remove()) {
            long l = longIterator.nextLong();
            ChunkHolder chunkHolder = this.f_4799935.remove(l);
            if (chunkHolder != null) {
                this.f_8199783.put(l, chunkHolder);
                this.f_1616625 = true;
                i++;
                this.m_4104347(l, chunkHolder);
            }
        }

        Runnable runnable;
        while ((booleanSupplier.getAsBoolean() || this.f_5149913.size() > 2000) && (runnable = this.f_5149913.poll()) != null) {
            runnable.run();
        }
    }

    private void m_4104347(long l, ChunkHolder chunkHolder) {
        CompletableFuture<ChunkAccess> completableFuture = chunkHolder.m_1243352();
        completableFuture.thenAcceptAsync(chunkAccess -> {
            CompletableFuture<ChunkAccess> completableFuture2 = chunkHolder.m_1243352();
            if (completableFuture2 != completableFuture) {
                this.m_4104347(l, chunkHolder);
            } else {
                if (this.f_8199783.remove(l, chunkHolder) && chunkAccess != null) {
                    if (chunkAccess instanceof WorldChunk) {
                        ((WorldChunk)chunkAccess).setLoaded(false);
                    }

                    this.m_0639104(chunkAccess);
                    if (this.f_4971428.remove(l) && chunkAccess instanceof WorldChunk) {
                        WorldChunk worldChunk = (WorldChunk)chunkAccess;
                        this.f_6996610.m_8023272(worldChunk);
                    }

                    this.f_8539950.m_5296912(chunkAccess.getPos());
                    this.f_8539950.m_8792114();
                    this.f_0604880.m_1692224(chunkAccess.getPos(), null);
                }
            }
        }, this.f_5149913::add).whenComplete((void_, throwable) -> {
            if (throwable != null) {
                f_4911577.error("Failed to save chunk " + chunkHolder.getPos(), throwable);
            }
        });
    }

    protected boolean m_7724926() {
        if (!this.f_1616625) {
            return false;
        }

        this.f_0460946 = this.f_4799935.clone();
        this.f_1616625 = false;
        return true;
    }

    public CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> m_0623639(ChunkHolder chunkHolder, ChunkStatus chunkStatus) {
        ChunkPos chunkPos = chunkHolder.getPos();
        if (chunkStatus == ChunkStatus.EMPTY) {
            return this.m_2346712(chunkPos);
        }

        CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> completableFuture = chunkHolder.m_0883002(chunkStatus.m_4282424(), this);
        return completableFuture.thenComposeAsync(
            either -> {
                Optional<ChunkAccess> optional = either.left();
                if (!optional.isPresent()) {
                    return CompletableFuture.completedFuture((Either<ChunkAccess, ChunkHolder.C_7867660>)either);
                }

                if (chunkStatus == ChunkStatus.LIGHTED) {
                    this.f_7784404.m_9417472(C_0971125.f_9600413, chunkPos, 33 + ChunkStatus.m_0650033(ChunkStatus.DECORATED), chunkPos);
                }

                ChunkAccess chunkAccess = optional.get();
                if (chunkAccess.getStatus().isAtLeast(chunkStatus)) {
                    CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> completableFuturex;
                    if (chunkStatus == ChunkStatus.LIGHTED) {
                        completableFuturex = this.m_1147311(chunkHolder, chunkStatus);
                    } else {
                        completableFuturex = chunkStatus.m_4749519(
                            this.f_6996610, this.f_8503693, this.f_8539950, chunkAccessx -> this.m_2163571(chunkHolder), chunkAccess
                        );
                    }

                    this.f_0604880.m_1692224(chunkPos, chunkStatus);
                    return completableFuturex;
                } else {
                    return this.m_1147311(chunkHolder, chunkStatus);
                }
            },
            this.f_5905684
        );
    }

    private CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> m_2346712(ChunkPos chunkPos) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                NbtCompound nbtCompound = this.m_7669841(chunkPos);
                if (nbtCompound != null) {
                    boolean bl = nbtCompound.contains("Level", 10) && nbtCompound.getCompound("Level").contains("Status", 8);
                    if (bl) {
                        ChunkAccess chunkAccess = AnvilChunkStorage.writeSectionsToNbt(this.f_6996610, this.f_8503693, this.f_2115660, chunkPos, nbtCompound);
                        chunkAccess.setLastSaveTime(this.f_6996610.getTime());
                        return Either.left(chunkAccess);
                    }

                    f_4911577.error("Chunk file at {} is missing level data, skipping", chunkPos);
                }
            } catch (CrashException crashException) {
                Throwable throwable = crashException.getCause();
                if (!(throwable instanceof IOException)) {
                    throw crashException;
                }

                f_4911577.error("Couldn't load chunk {}", chunkPos, throwable);
            } catch (Exception exception) {
                f_4911577.error("Couldn't load chunk {}", chunkPos, exception);
            }

            return Either.left(new ProtoChunk(chunkPos, UpgradeData.EMPTY));
        }, this.f_5905684);
    }

    private CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> m_1147311(ChunkHolder chunkHolder, ChunkStatus chunkStatus) {
        ChunkPos chunkPos = chunkHolder.getPos();
        CompletableFuture<Either<List<ChunkAccess>, ChunkHolder.C_7867660>> completableFuture = this.m_7472446(
            chunkPos, chunkStatus.getRange(), i -> this.m_9416137(chunkStatus, i)
        );
        return completableFuture.thenComposeAsync(
            either -> either.map(
                list -> {
                    try {
                        CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> completableFuturex = chunkStatus.run(
                            this.f_6996610, this.f_2384756, this.f_8503693, this.f_8539950, chunkAccess -> this.m_2163571(chunkHolder), (List<ChunkAccess>)list
                        );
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
                c_7867660 -> {
                    this.m_8010063(chunkPos);
                    return CompletableFuture.completedFuture(Either.right(c_7867660));
                }
            ),
            runnable -> this.f_8334529.tell(C_5409725.m_0094145(chunkHolder, runnable))
        );
    }

    protected void m_8010063(ChunkPos chunkPos) {
        this.f_5905684
            .tell(
                Utils.m_5481761(
                    () -> this.f_7784404.m_7781256(C_0971125.f_9600413, chunkPos, 33 + ChunkStatus.m_0650033(ChunkStatus.DECORATED), chunkPos),
                    () -> "release light ticket " + chunkPos
                )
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

    private CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> m_2163571(ChunkHolder chunkHolder) {
        CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> completableFuture = chunkHolder.m_3248288(ChunkStatus.FULL_CHUNK.m_4282424());
        return completableFuture.thenApplyAsync(either -> {
            ChunkStatus chunkStatus = ChunkHolder.m_6605507(chunkHolder.m_1169452());
            return !chunkStatus.isAtLeast(ChunkStatus.FULL_CHUNK) ? ChunkHolder.f_3066090 : either.mapLeft(chunkAccess -> {
                ChunkPos chunkPos = chunkHolder.getPos();
                WorldChunk worldChunk;
                if (chunkAccess instanceof ImposterProtoChunk) {
                    worldChunk = ((ImposterProtoChunk)chunkAccess).m_8442175();
                } else {
                    worldChunk = new WorldChunk(this.f_6996610, (ProtoChunk)chunkAccess);
                    chunkHolder.m_0287498(new ImposterProtoChunk(worldChunk));
                }

                worldChunk.m_6551237(() -> ChunkHolder.m_8368201(chunkHolder.m_1169452()));
                worldChunk.load();
                if (this.f_4971428.add(chunkPos.toLong())) {
                    worldChunk.setLoaded(true);
                    this.f_6996610.loadEntities(worldChunk.getBlockEntities().values());
                    List<Entity> list = null;
                    TypeInstanceMultiMap[] var6 = worldChunk.getEntities();
                    int var7 = var6.length;

                    for (int var8 = 0; var8 < var7; var8++) {
                        for (Entity entity : var6[var8]) {
                            if (!(entity instanceof PlayerEntity) && !this.f_6996610.m_6413919(entity)) {
                                if (list == null) {
                                    list = Lists.newArrayList(entity);
                                } else {
                                    list.add(entity);
                                }
                            }
                        }
                    }

                    if (list != null) {
                        list.forEach(worldChunk::removeEntity);
                    }
                }

                return worldChunk;
            });
        }, runnable -> this.f_7965259.tell(C_5409725.m_8601513(runnable, chunkHolder.getPos().toLong(), chunkHolder::m_1169452)));
    }

    public CompletableFuture<Either<WorldChunk, ChunkHolder.C_7867660>> m_2796011(ChunkHolder chunkHolder) {
        ChunkPos chunkPos = chunkHolder.getPos();
        CompletableFuture<Either<List<ChunkAccess>, ChunkHolder.C_7867660>> completableFuture = this.m_7472446(chunkPos, 1, i -> ChunkStatus.FULL_CHUNK);
        CompletableFuture<Either<WorldChunk, ChunkHolder.C_7867660>> completableFuture2 = completableFuture.thenApplyAsync(either -> either.flatMap(list -> {
            WorldChunk worldChunk = (WorldChunk)list.get(list.size() / 2);
            worldChunk.doPostProcessing();
            return Either.left(worldChunk);
        }), runnable -> this.f_7965259.tell(C_5409725.m_0094145(chunkHolder, runnable)));
        completableFuture2.thenAcceptAsync(either -> either.mapLeft(worldChunk -> {
            this.f_2002348.getAndIncrement();
            Packet<?>[] packets = new Packet[2];
            this.m_0510253(chunkPos, false).forEach(serverPlayerEntity -> this.m_3494300(serverPlayerEntity, packets, worldChunk));
            return Either.left(worldChunk);
        }), runnable -> this.f_7965259.tell(C_5409725.m_0094145(chunkHolder, runnable)));
        return completableFuture2;
    }

    public CompletableFuture<Either<WorldChunk, ChunkHolder.C_7867660>> m_9208857(ChunkHolder chunkHolder) {
        return chunkHolder.m_0883002(ChunkStatus.FULL_CHUNK, this).thenApplyAsync(either -> either.mapLeft(chunkAccess -> {
            WorldChunk worldChunk = (WorldChunk)chunkAccess;
            worldChunk.m_4335599();
            return worldChunk;
        }), runnable -> this.f_7965259.tell(C_5409725.m_0094145(chunkHolder, runnable)));
    }

    public int m_0988070() {
        return this.f_2002348.get();
    }

    private boolean m_0639104(ChunkAccess chunkAccess) {
        this.f_2115660.m_5431152(chunkAccess.getPos());
        if (!chunkAccess.isDirty()) {
            return false;
        }

        try {
            this.f_6996610.m_9613882();
        } catch (SessionLockException sessionLockException) {
            f_4911577.error("Couldn't save chunk; already in use by another instance of Minecraft?", sessionLockException);
            return false;
        }

        chunkAccess.setLastSaveTime(this.f_6996610.getTime());
        chunkAccess.setDirty(false);
        ChunkPos chunkPos = chunkAccess.getPos();

        try {
            ChunkStatus chunkStatus = chunkAccess.getStatus();
            if (chunkStatus.getChunkType() != ChunkStatus.ChunkType.WORLD_CHUNK) {
                NbtCompound nbtCompound = this.m_7669841(chunkPos);
                if (nbtCompound != null && AnvilChunkStorage.getChunkType(nbtCompound) == ChunkStatus.ChunkType.WORLD_CHUNK) {
                    return false;
                }

                if (chunkStatus == ChunkStatus.EMPTY && chunkAccess.getStructureStarts().values().stream().noneMatch(StructureStart::m_7468581)) {
                    return false;
                }
            }

            NbtCompound nbtCompound2 = AnvilChunkStorage.m_6783567(this.f_6996610, chunkAccess);
            this.m_2859614(chunkPos, nbtCompound2);
            return true;
        } catch (Exception exception) {
            f_4911577.error("Failed to save chunk {},{}", chunkPos.x, chunkPos.z, exception);
            return false;
        }
    }

    protected void m_0588788(int i) {
        int j = MathHelper.clamp(i + 1, 3, 33);
        if (j != this.f_9969436) {
            int k = this.f_9969436;
            this.f_9969436 = j;
            this.f_7784404.m_2338214(this.f_9969436);

            for (ChunkHolder chunkHolder : this.f_4799935.values()) {
                ChunkPos chunkPos = chunkHolder.getPos();
                Packet<?>[] packets = new Packet[2];
                this.m_0510253(chunkPos, false).forEach(serverPlayerEntity -> {
                    int jx = m_8579892(chunkPos, serverPlayerEntity, true);
                    boolean bl = jx <= k;
                    boolean bl2 = jx <= this.f_9969436;
                    this.m_7586484(serverPlayerEntity, chunkPos, packets, bl, bl2);
                });
            }
        }
    }

    protected void m_7586484(ServerPlayerEntity serverPlayerEntity, ChunkPos chunkPos, Packet<?>[] packets, boolean bl, boolean bl2) {
        if (serverPlayerEntity.world == this.f_6996610) {
            if (bl2 && !bl) {
                ChunkHolder chunkHolder = this.m_5505302(chunkPos.toLong());
                if (chunkHolder != null) {
                    WorldChunk worldChunk = chunkHolder.m_7951067();
                    if (worldChunk != null) {
                        this.m_3494300(serverPlayerEntity, packets, worldChunk);
                    }

                    C_2992739.m_6098743(this.f_6996610, chunkPos);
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

    protected Iterable<ChunkHolder> m_1784332() {
        return Iterables.unmodifiableIterable(this.f_0460946.values());
    }

    void m_2640555(Writer writer) throws IOException {
        C_5951389 c_5951389 = C_5951389.m_2502970()
            .m_9501310("x")
            .m_9501310("z")
            .m_9501310("level")
            .m_9501310("in_memory")
            .m_9501310("status")
            .m_9501310("full_status")
            .m_9501310("accessible_ready")
            .m_9501310("ticking_ready")
            .m_9501310("entity_ticking_ready")
            .m_9501310("ticket")
            .m_9501310("spawning")
            .m_9501310("entity_count")
            .m_9501310("block_entity_count")
            .m_1763126(writer);

        for (Entry<ChunkHolder> entry : this.f_0460946.long2ObjectEntrySet()) {
            ChunkPos chunkPos = new ChunkPos(entry.getLongKey());
            ChunkHolder chunkHolder = entry.getValue();
            Optional<ChunkAccess> optional = Optional.ofNullable(chunkHolder.m_1358760());
            Optional<WorldChunk> optional2 = optional.flatMap(
                chunkAccess -> chunkAccess instanceof WorldChunk ? Optional.of((WorldChunk)chunkAccess) : Optional.empty()
            );
            c_5951389.m_7386795(
                chunkPos.x,
                chunkPos.z,
                chunkHolder.m_1169452(),
                optional.isPresent(),
                optional.map(ChunkAccess::getStatus).orElse(null),
                optional2.map(WorldChunk::m_8000576).orElse(null),
                m_4339124(chunkHolder.m_2075996()),
                m_4339124(chunkHolder.m_5038132()),
                m_4339124(chunkHolder.m_6544019()),
                this.f_7784404.m_1251871(entry.getLongKey()),
                !this.m_5449505(chunkPos),
                optional2.<Integer>map(worldChunk -> Stream.of(worldChunk.getEntities()).mapToInt(TypeInstanceMultiMap::size).sum()).orElse(0),
                optional2.<Integer>map(worldChunk -> worldChunk.getBlockEntities().size()).orElse(0)
            );
        }
    }

    private static String m_4339124(CompletableFuture<Either<WorldChunk, ChunkHolder.C_7867660>> completableFuture) {
        try {
            Either<WorldChunk, ChunkHolder.C_7867660> either = completableFuture.getNow(null);
            return either != null ? either.map(worldChunk -> "done", c_7867660 -> "unloaded") : "not completed";
        } catch (CompletionException completionException) {
            return "failed " + completionException.getCause().getMessage();
        } catch (CancellationException cancellationException) {
            return "cancelled";
        }
    }

    @Nullable
    private NbtCompound m_7669841(ChunkPos chunkPos) throws IOException {
        NbtCompound nbtCompound = this.m_3127405(chunkPos);
        return nbtCompound == null ? null : this.m_7550732(this.f_6996610.getDimension().getType(), this.f_9018348, nbtCompound);
    }

    boolean m_5449505(ChunkPos chunkPos) {
        long l = chunkPos.toLong();
        return !this.f_7784404.m_5397363(l)
            ? true
            : this.f_8241918
                .m_7910441(l)
                .noneMatch(serverPlayerEntity -> !serverPlayerEntity.isSpectator() && m_6560581(chunkPos, serverPlayerEntity) < 16384.0);
    }

    private boolean m_1764529(ServerPlayerEntity serverPlayerEntity) {
        return serverPlayerEntity.isSpectator() && !this.f_6996610.getGameRules().getBoolean(GameRules.SPECTATORS_GENERATE_CHUNKS);
    }

    void m_0996764(ServerPlayerEntity serverPlayerEntity, boolean bl) {
        boolean bl2 = this.m_1764529(serverPlayerEntity);
        boolean bl3 = this.f_8241918.m_6622982(serverPlayerEntity);
        int i = MathHelper.floor(serverPlayerEntity.x) >> 4;
        int j = MathHelper.floor(serverPlayerEntity.z) >> 4;
        if (bl) {
            this.f_8241918.m_2728050(ChunkPos.toLong(i, j), serverPlayerEntity, bl2);
            this.m_5719069(serverPlayerEntity);
            if (!bl2) {
                this.f_7784404.m_9883721(SectionPos.of(serverPlayerEntity), serverPlayerEntity);
            }
        } else {
            SectionPos sectionPos = serverPlayerEntity.m_7607614();
            this.f_8241918.m_2915508(sectionPos.toChunkPos().toLong(), serverPlayerEntity);
            if (!bl3) {
                this.f_7784404.m_2005702(sectionPos, serverPlayerEntity);
            }
        }

        for (int k = i - this.f_9969436; k <= i + this.f_9969436; k++) {
            for (int l = j - this.f_9969436; l <= j + this.f_9969436; l++) {
                ChunkPos chunkPos = new ChunkPos(k, l);
                this.m_7586484(serverPlayerEntity, chunkPos, new Packet[2], !bl, bl);
            }
        }
    }

    private SectionPos m_5719069(ServerPlayerEntity serverPlayerEntity) {
        SectionPos sectionPos = SectionPos.of(serverPlayerEntity);
        serverPlayerEntity.m_3712357(sectionPos);
        serverPlayerEntity.networkHandler.sendPacket(new C_5891488(sectionPos.x(), sectionPos.z()));
        return sectionPos;
    }

    public void m_0311107(ServerPlayerEntity serverPlayerEntity) {
        for (C_6792903.C_4463853 c_4463853 : this.f_8953379.values()) {
            if (c_4463853.f_8025849 == serverPlayerEntity) {
                c_4463853.m_7409112(this.f_6996610.m_2450655());
            } else {
                c_4463853.m_4488034(serverPlayerEntity);
            }
        }

        int i = MathHelper.floor(serverPlayerEntity.x) >> 4;
        int j = MathHelper.floor(serverPlayerEntity.z) >> 4;
        SectionPos sectionPos = serverPlayerEntity.m_7607614();
        SectionPos sectionPos2 = SectionPos.of(serverPlayerEntity);
        long l = sectionPos.toChunkPos().toLong();
        long m = sectionPos2.toChunkPos().toLong();
        boolean bl = this.f_8241918.m_3925509(serverPlayerEntity);
        boolean bl2 = this.m_1764529(serverPlayerEntity);
        boolean bl3 = sectionPos.toLong() != sectionPos2.toLong();
        if (bl3 || bl != bl2) {
            this.m_5719069(serverPlayerEntity);
            if (!bl) {
                this.f_7784404.m_2005702(sectionPos, serverPlayerEntity);
            }

            if (!bl2) {
                this.f_7784404.m_9883721(sectionPos2, serverPlayerEntity);
            }

            if (!bl && bl2) {
                this.f_8241918.m_9994339(serverPlayerEntity);
            }

            if (bl && !bl2) {
                this.f_8241918.m_7826886(serverPlayerEntity);
            }

            if (l != m) {
                this.f_8241918.m_1047081(l, m, serverPlayerEntity);
            }
        }

        int k = sectionPos.x();
        int n = sectionPos.z();
        if (Math.abs(k - i) <= this.f_9969436 * 2 && Math.abs(n - j) <= this.f_9969436 * 2) {
            int o = Math.min(i, k) - this.f_9969436;
            int p = Math.min(j, n) - this.f_9969436;
            int q = Math.max(i, k) + this.f_9969436;
            int r = Math.max(j, n) + this.f_9969436;

            for (int s = o; s <= q; s++) {
                for (int t = p; t <= r; t++) {
                    ChunkPos chunkPos = new ChunkPos(s, t);
                    boolean bl4 = m_2985431(chunkPos, k, n) <= this.f_9969436;
                    boolean bl5 = m_2985431(chunkPos, i, j) <= this.f_9969436;
                    this.m_7586484(serverPlayerEntity, chunkPos, new Packet[2], bl4, bl5);
                }
            }
        } else {
            for (int u = k - this.f_9969436; u <= k + this.f_9969436; u++) {
                for (int v = n - this.f_9969436; v <= n + this.f_9969436; v++) {
                    ChunkPos chunkPos2 = new ChunkPos(u, v);
                    boolean bl6 = true;
                    boolean bl7 = false;
                    this.m_7586484(serverPlayerEntity, chunkPos2, new Packet[2], true, false);
                }
            }

            for (int w = i - this.f_9969436; w <= i + this.f_9969436; w++) {
                for (int x = j - this.f_9969436; x <= j + this.f_9969436; x++) {
                    ChunkPos chunkPos3 = new ChunkPos(w, x);
                    boolean bl8 = false;
                    boolean bl9 = true;
                    this.m_7586484(serverPlayerEntity, chunkPos3, new Packet[2], false, true);
                }
            }
        }
    }

    @Override
    public Stream<ServerPlayerEntity> m_0510253(ChunkPos chunkPos, boolean bl) {
        return this.f_8241918.m_7910441(chunkPos.toLong()).filter(serverPlayerEntity -> {
            int i = m_8579892(chunkPos, serverPlayerEntity, true);
            return i > this.f_9969436 ? false : !bl || i == this.f_9969436;
        });
    }

    protected void m_5967801(Entity entity) {
        if (!(entity instanceof EnderDragonPart)) {
            if (!(entity instanceof LightningBoltEntity)) {
                EntityType<?> entityType = entity.getType();
                int i = entityType.m_6972920() * 16;
                int j = entityType.m_2647952();
                if (this.f_8953379.containsKey(entity.getNetworkId())) {
                    throw new IllegalStateException("Entity is already tracked!");
                }

                C_6792903.C_4463853 c_4463853 = new C_6792903.C_4463853(entity, i, j, entityType.m_2773926());
                this.f_8953379.put(entity.getNetworkId(), c_4463853);
                c_4463853.m_7409112(this.f_6996610.m_2450655());
                if (entity instanceof ServerPlayerEntity) {
                    ServerPlayerEntity serverPlayerEntity = (ServerPlayerEntity)entity;
                    this.m_0996764(serverPlayerEntity, true);

                    for (C_6792903.C_4463853 c_44638532 : this.f_8953379.values()) {
                        if (c_44638532.f_8025849 != serverPlayerEntity) {
                            c_44638532.m_4488034(serverPlayerEntity);
                        }
                    }
                }
            }
        }
    }

    protected void m_7923061(Entity entity) {
        if (entity instanceof ServerPlayerEntity) {
            ServerPlayerEntity serverPlayerEntity = (ServerPlayerEntity)entity;
            this.m_0996764(serverPlayerEntity, false);

            for (C_6792903.C_4463853 c_4463853 : this.f_8953379.values()) {
                c_4463853.m_7446394(serverPlayerEntity);
            }
        }

        C_6792903.C_4463853 c_44638532 = this.f_8953379.remove(entity.getNetworkId());
        if (c_44638532 != null) {
            c_44638532.m_0339955();
        }
    }

    protected void m_0387035() {
        List<ServerPlayerEntity> list = Lists.newArrayList();
        List<ServerPlayerEntity> list2 = this.f_6996610.m_2450655();

        for (C_6792903.C_4463853 c_4463853 : this.f_8953379.values()) {
            SectionPos sectionPos = c_4463853.f_3224018;
            SectionPos sectionPos2 = SectionPos.of(c_4463853.f_8025849);
            if (!Objects.equals(sectionPos, sectionPos2)) {
                c_4463853.m_7409112(list2);
                Entity entity = c_4463853.f_8025849;
                if (entity instanceof ServerPlayerEntity) {
                    list.add((ServerPlayerEntity)entity);
                }

                c_4463853.f_3224018 = sectionPos2;
            }

            c_4463853.f_4628136.m_8205801();
        }

        for (C_6792903.C_4463853 c_44638532 : this.f_8953379.values()) {
            c_44638532.m_7409112(list);
        }
    }

    protected void m_0359543(Entity entity, Packet<?> packet) {
        C_6792903.C_4463853 c_4463853 = this.f_8953379.get(entity.getNetworkId());
        if (c_4463853 != null) {
            c_4463853.m_7079109(packet);
        }
    }

    protected void m_3656010(Entity entity, Packet<?> packet) {
        C_6792903.C_4463853 c_4463853 = this.f_8953379.get(entity.getNetworkId());
        if (c_4463853 != null) {
            c_4463853.m_8122554(packet);
        }
    }

    private void m_3494300(ServerPlayerEntity serverPlayerEntity, Packet<?>[] packets, WorldChunk worldChunk) {
        if (packets[0] == null) {
            packets[0] = new WorldChunkS2CPacket(worldChunk, 65535);
            packets[1] = new C_8168133(worldChunk.getPos(), this.f_8539950);
        }

        serverPlayerEntity.m_0015132(worldChunk.getPos(), packets[0], packets[1]);
        C_2992739.m_6098743(this.f_6996610, worldChunk.getPos());
        List<Entity> list = Lists.newArrayList();
        List<Entity> list2 = Lists.newArrayList();

        for (C_6792903.C_4463853 c_4463853 : this.f_8953379.values()) {
            Entity entity = c_4463853.f_8025849;
            if (entity != serverPlayerEntity && entity.chunkX == worldChunk.getPos().x && entity.chunkZ == worldChunk.getPos().z) {
                c_4463853.m_4488034(serverPlayerEntity);
                if (entity instanceof MobEntity && ((MobEntity)entity).getLeashHolder() != null) {
                    list.add(entity);
                }

                if (!entity.getPassengers().isEmpty()) {
                    list2.add(entity);
                }
            }
        }

        if (!list.isEmpty()) {
            for (Entity entity2 : list) {
                serverPlayerEntity.networkHandler.sendPacket(new AttachEntityS2CPacket(entity2, ((MobEntity)entity2).getLeashHolder()));
            }
        }

        if (!list2.isEmpty()) {
            for (Entity entity3 : list2) {
                serverPlayerEntity.networkHandler.sendPacket(new EntityPassengersS2CPacket(entity3));
            }
        }
    }

    protected C_6863048 m_3230823() {
        return this.f_2115660;
    }

    public CompletableFuture<Void> m_8139646(WorldChunk worldChunk) {
        return this.f_5905684.submit(() -> worldChunk.m_7675970(this.f_6996610));
    }

    class C_4463853 {
        private final TrackedEntity f_4628136;
        private final Entity f_8025849;
        private final int f_0491923;
        private SectionPos f_3224018;
        private final Set<ServerPlayerEntity> f_1787575 = Sets.newHashSet();

        public C_4463853(Entity entity, int i, int j, boolean bl) {
            this.f_4628136 = new TrackedEntity(C_6792903.this.f_6996610, entity, j, bl, this::m_7079109);
            this.f_8025849 = entity;
            this.f_0491923 = i;
            this.f_3224018 = SectionPos.of(entity);
        }

        @Override
        public boolean equals(Object object) {
            return object instanceof C_6792903.C_4463853 ? ((C_6792903.C_4463853)object).f_8025849.getNetworkId() == this.f_8025849.getNetworkId() : false;
        }

        @Override
        public int hashCode() {
            return this.f_8025849.getNetworkId();
        }

        public void m_7079109(Packet<?> packet) {
            for (ServerPlayerEntity serverPlayerEntity : this.f_1787575) {
                serverPlayerEntity.networkHandler.sendPacket(packet);
            }
        }

        public void m_8122554(Packet<?> packet) {
            this.m_7079109(packet);
            if (this.f_8025849 instanceof ServerPlayerEntity) {
                ((ServerPlayerEntity)this.f_8025849).networkHandler.sendPacket(packet);
            }
        }

        public void m_0339955() {
            for (ServerPlayerEntity serverPlayerEntity : this.f_1787575) {
                this.f_4628136.removePlayer(serverPlayerEntity);
            }
        }

        public void m_7446394(ServerPlayerEntity serverPlayerEntity) {
            if (this.f_1787575.remove(serverPlayerEntity)) {
                this.f_4628136.removePlayer(serverPlayerEntity);
            }
        }

        public void m_4488034(ServerPlayerEntity serverPlayerEntity) {
            if (serverPlayerEntity != this.f_8025849) {
                Vec3d vec3d = new Vec3d(serverPlayerEntity.x, serverPlayerEntity.y, serverPlayerEntity.z).subtract(this.f_4628136.m_3904802());
                int i = Math.min(this.f_0491923, (C_6792903.this.f_9969436 - 1) * 16);
                boolean bl = vec3d.x >= -i && vec3d.x <= i && vec3d.z >= -i && vec3d.z <= i && this.f_8025849.broadcastTo(serverPlayerEntity);
                if (bl) {
                    boolean bl2 = this.f_8025849.teleporting;
                    if (!bl2) {
                        ChunkPos chunkPos = new ChunkPos(this.f_8025849.chunkX, this.f_8025849.chunkZ);
                        ChunkHolder chunkHolder = C_6792903.this.m_5505302(chunkPos.toLong());
                        if (chunkHolder != null && chunkHolder.m_7951067() != null) {
                            bl2 = C_6792903.m_8579892(chunkPos, serverPlayerEntity, false) <= C_6792903.this.f_9969436;
                        }
                    }

                    if (bl2 && this.f_1787575.add(serverPlayerEntity)) {
                        this.f_4628136.m_8929492(serverPlayerEntity);
                    }
                } else if (this.f_1787575.remove(serverPlayerEntity)) {
                    this.f_4628136.removePlayer(serverPlayerEntity);
                }
            }
        }

        public void m_7409112(List<ServerPlayerEntity> list) {
            for (ServerPlayerEntity serverPlayerEntity : list) {
                this.m_4488034(serverPlayerEntity);
            }
        }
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

