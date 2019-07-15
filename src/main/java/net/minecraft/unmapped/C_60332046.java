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

public class C_60332046 extends C_25820614 implements ChunkHolder.C_15003952 {
    private static final Logger f_13317690 = LogManager.getLogger();
    public static final int f_58123094 = 33 + ChunkStatus.m_25463468();
    private final Long2ObjectLinkedOpenHashMap<ChunkHolder> f_81853488 = new Long2ObjectLinkedOpenHashMap<>();
    private volatile Long2ObjectLinkedOpenHashMap<ChunkHolder> f_65841868 = this.f_81853488.clone();
    private final Long2ObjectLinkedOpenHashMap<ChunkHolder> f_96910717 = new Long2ObjectLinkedOpenHashMap<>();
    private final LongSet f_45432423 = new LongOpenHashSet();
    private final ServerWorld f_90630102;
    private final ChunkMap f_63590765;
    private final BlockableEventLoop<Runnable> f_21090113;
    private final AbstractChunkGenerator<?> f_66075486;
    private final Supplier<SavedDataStorage> f_33846313;
    private final C_94545702 f_63310451;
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
    private final C_71214466 f_42345225 = new C_71214466();
    private final Int2ObjectMap<C_60332046.C_42042215> f_64987676 = new Int2ObjectOpenHashMap<>();
    private final Queue<Runnable> f_47127543 = Queues.newConcurrentLinkedQueue();
    private int f_14209815;

    public C_60332046(
        ServerWorld serverWorld,
        File file,
        DataFixer dataFixer,
        StructureManager structureManager,
        Executor executor,
        BlockableEventLoop<Runnable> blockableEventLoop,
        C_23010493 c_23010493,
        AbstractChunkGenerator<?> abstractChunkGenerator,
        C_27121018 c_27121018,
        Supplier<SavedDataStorage> supplier,
        int i
    ) {
        super(new File(serverWorld.getDimension().getType().getDir(file), "region"), dataFixer);
        this.f_47017268 = structureManager;
        this.f_67384067 = serverWorld.getDimension().getType().getDir(file);
        this.f_90630102 = serverWorld;
        this.f_66075486 = abstractChunkGenerator;
        this.f_21090113 = blockableEventLoop;
        C_38572019<Runnable> c_38572019 = C_38572019.m_29112897(executor, "worldgen");
        C_70178026<Runnable> c_70178026 = C_70178026.m_90575566("main", blockableEventLoop::tell);
        this.f_62339408 = c_27121018;
        C_38572019<Runnable> c_385720192 = C_38572019.m_29112897(executor, "light");
        this.f_97153118 = new C_27540468(ImmutableList.of(c_38572019, c_70178026, c_385720192), executor, Integer.MAX_VALUE);
        this.f_88160012 = this.f_97153118.m_18093623(c_38572019, false);
        this.f_84918702 = this.f_97153118.m_18093623(c_70178026, false);
        this.f_63590765 = new ChunkMap(
            c_23010493, this, this.f_90630102.getDimension().hasSkyLight(), c_385720192, this.f_97153118.m_18093623(c_385720192, false)
        );
        this.f_35264413 = new C_60332046.C_58751600(executor, blockableEventLoop);
        this.f_33846313 = supplier;
        this.f_63310451 = new C_94545702(new File(this.f_67384067, "poi"), dataFixer);
        this.m_77213616(i);
    }

    private static double m_51507429(ChunkPos chunkPos, Entity entity) {
        double d = chunkPos.x * 16 + 8;
        double e = chunkPos.z * 16 + 8;
        double f = d - entity.x;
        double g = e - entity.z;
        return f * f + g * g;
    }

    private static int m_28658599(ChunkPos chunkPos, ServerPlayerEntity serverPlayerEntity, boolean bl) {
        int i;
        int j;
        if (bl) {
            SectionPos sectionPos = serverPlayerEntity.m_36445792();
            i = sectionPos.x();
            j = sectionPos.z();
        } else {
            i = MathHelper.floor(serverPlayerEntity.x / 16.0);
            j = MathHelper.floor(serverPlayerEntity.z / 16.0);
        }

        return m_65259769(chunkPos, i, j);
    }

    private static int m_65259769(ChunkPos chunkPos, int i, int j) {
        int k = chunkPos.x - i;
        int l = chunkPos.z - j;
        return Math.max(Math.abs(k), Math.abs(l));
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
        if (j > f_58123094 && i > f_58123094) {
            return chunkHolder;
        }

        if (chunkHolder != null) {
            chunkHolder.m_80984410(i);
        }

        if (chunkHolder != null) {
            if (i > f_58123094) {
                this.f_91766096.add(l);
            } else {
                this.f_91766096.remove(l);
            }
        }

        if (i <= f_58123094 && chunkHolder == null) {
            chunkHolder = this.f_96910717.remove(l);
            if (chunkHolder != null) {
                chunkHolder.m_80984410(i);
            } else {
                chunkHolder = new ChunkHolder(new ChunkPos(l), i, this.f_63590765, this.f_97153118, this);
            }

            this.f_81853488.put(l, chunkHolder);
            this.f_86418286 = true;
        }

        return chunkHolder;
    }

    @Override
    public void close() throws IOException {
        this.f_97153118.close();
        this.f_63310451.close();
        super.close();
    }

    protected void m_31625480(boolean bl) {
        if (bl) {
            List<ChunkHolder> list = this.f_65841868
                .values()
                .stream()
                .filter(ChunkHolder::m_41668451)
                .peek(ChunkHolder::m_36298412)
                .collect(Collectors.toList());
            MutableBoolean mutableBoolean = new MutableBoolean();

            do {
                mutableBoolean.setFalse();
                list.stream()
                    .map(chunkHolder -> {
                        CompletableFuture<ChunkAccess> completableFuture;
                        do {
                            completableFuture = chunkHolder.m_49953931();
                            this.f_21090113.managedBlock(completableFuture::isDone);
                        } while (completableFuture != chunkHolder.m_49953931());

                        return completableFuture.join();
                    })
                    .filter(chunkAccess -> chunkAccess instanceof ImposterProtoChunk || chunkAccess instanceof WorldChunk)
                    .filter(this::m_12093324)
                    .forEach(chunkAccess -> mutableBoolean.setTrue());
            } while (mutableBoolean.isTrue());

            this.m_90237302(() -> true);
            f_13317690.info("ThreadedAnvilChunkStorage ({}): All chunks are saved", this.f_67384067.getName());
        } else {
            this.f_65841868.values().stream().filter(ChunkHolder::m_41668451).forEach(chunkHolder -> {
                ChunkAccess chunkAccess = chunkHolder.m_49953931().getNow(null);
                if (chunkAccess instanceof ImposterProtoChunk || chunkAccess instanceof WorldChunk) {
                    this.m_12093324(chunkAccess);
                    chunkHolder.m_36298412();
                }
            });
        }
    }

    protected void m_28798491(BooleanSupplier booleanSupplier) {
        C_74621486 c_74621486 = this.f_90630102.m_29372137();
        c_74621486.push("poi");
        this.f_63310451.m_60023528(booleanSupplier);
        c_74621486.swap("chunk_unload");
        if (!this.f_90630102.m_20316284()) {
            this.m_90237302(booleanSupplier);
        }

        c_74621486.pop();
    }

    private void m_90237302(BooleanSupplier booleanSupplier) {
        LongIterator longIterator = this.f_91766096.iterator();

        for (int i = 0; longIterator.hasNext() && (booleanSupplier.getAsBoolean() || i < 200 || this.f_91766096.size() > 2000); longIterator.remove()) {
            long l = longIterator.nextLong();
            ChunkHolder chunkHolder = this.f_81853488.remove(l);
            if (chunkHolder != null) {
                this.f_96910717.put(l, chunkHolder);
                this.f_86418286 = true;
                i++;
                this.m_78509717(l, chunkHolder);
            }
        }

        Runnable runnable;
        while ((booleanSupplier.getAsBoolean() || this.f_47127543.size() > 2000) && (runnable = this.f_47127543.poll()) != null) {
            runnable.run();
        }
    }

    private void m_78509717(long l, ChunkHolder chunkHolder) {
        CompletableFuture<ChunkAccess> completableFuture = chunkHolder.m_49953931();
        completableFuture.thenAcceptAsync(chunkAccess -> {
            CompletableFuture<ChunkAccess> completableFuture2 = chunkHolder.m_49953931();
            if (completableFuture2 != completableFuture) {
                this.m_78509717(l, chunkHolder);
            } else {
                if (this.f_96910717.remove(l, chunkHolder) && chunkAccess != null) {
                    if (chunkAccess instanceof WorldChunk) {
                        ((WorldChunk)chunkAccess).setLoaded(false);
                    }

                    this.m_12093324(chunkAccess);
                    if (this.f_45432423.remove(l) && chunkAccess instanceof WorldChunk) {
                        WorldChunk worldChunk = (WorldChunk)chunkAccess;
                        this.f_90630102.m_93850012(worldChunk);
                    }

                    this.f_63590765.m_99564577(chunkAccess.getPos());
                    this.f_63590765.m_20819690();
                    this.f_62339408.m_26959197(chunkAccess.getPos(), null);
                }
            }
        }, this.f_47127543::add).whenComplete((void_, throwable) -> {
            if (throwable != null) {
                f_13317690.error("Failed to save chunk " + chunkHolder.getPos(), throwable);
            }
        });
    }

    protected boolean m_51303436() {
        if (!this.f_86418286) {
            return false;
        }

        this.f_65841868 = this.f_81853488.clone();
        this.f_86418286 = false;
        return true;
    }

    public CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> m_08661669(ChunkHolder chunkHolder, ChunkStatus chunkStatus) {
        ChunkPos chunkPos = chunkHolder.getPos();
        if (chunkStatus == ChunkStatus.EMPTY) {
            return this.m_23859648(chunkPos);
        }

        CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> completableFuture = chunkHolder.m_76831749(chunkStatus.m_49204464(), this);
        return completableFuture.thenComposeAsync(
            either -> {
                Optional<ChunkAccess> optional = either.left();
                if (!optional.isPresent()) {
                    return CompletableFuture.completedFuture((Either<ChunkAccess, ChunkHolder.C_79647026>)either);
                }

                if (chunkStatus == ChunkStatus.LIGHTED) {
                    this.f_35264413.m_02368225(C_61669465.LIGHT, chunkPos, 33 + ChunkStatus.m_18089344(ChunkStatus.DECORATED), chunkPos);
                }

                ChunkAccess chunkAccess = optional.get();
                if (chunkAccess.getStatus().isAtLeast(chunkStatus)) {
                    CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> completableFuturex;
                    if (chunkStatus == ChunkStatus.LIGHTED) {
                        completableFuturex = this.m_71039311(chunkHolder, chunkStatus);
                    } else {
                        completableFuturex = chunkStatus.m_35710555(
                            this.f_90630102, this.f_47017268, this.f_63590765, chunkAccessx -> this.m_19681106(chunkHolder), chunkAccess
                        );
                    }

                    this.f_62339408.m_26959197(chunkPos, chunkStatus);
                    return completableFuturex;
                } else {
                    return this.m_71039311(chunkHolder, chunkStatus);
                }
            },
            this.f_21090113
        );
    }

    private CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> m_23859648(ChunkPos chunkPos) {
        return CompletableFuture.supplyAsync(
            () -> {
                try {
                    NbtCompound nbtCompound = this.m_12768904(chunkPos);
                    if (nbtCompound != null) {
                        boolean bl = nbtCompound.contains("Level", 10) && nbtCompound.getCompound("Level").contains("Status", 8);
                        if (bl) {
                            ChunkAccess chunkAccess = AnvilChunkStorage.writeSectionsToNbt(
                                this.f_90630102, this.f_47017268, this.f_63310451, chunkPos, nbtCompound
                            );
                            chunkAccess.setLastSaveTime(this.f_90630102.getTime());
                            return Either.left(chunkAccess);
                        }

                        f_13317690.error("Chunk file at {} is missing level data, skipping", chunkPos);
                    }
                } catch (CrashException crashException) {
                    Throwable throwable = crashException.getCause();
                    if (!(throwable instanceof IOException)) {
                        throw crashException;
                    }

                    f_13317690.error("Couldn't load chunk {}", chunkPos, throwable);
                } catch (Exception exception) {
                    f_13317690.error("Couldn't load chunk {}", chunkPos, exception);
                }

                return Either.left(new ProtoChunk(chunkPos, UpgradeData.EMPTY));
            },
            this.f_21090113
        );
    }

    private CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> m_71039311(ChunkHolder chunkHolder, ChunkStatus chunkStatus) {
        ChunkPos chunkPos = chunkHolder.getPos();
        CompletableFuture<Either<List<ChunkAccess>, ChunkHolder.C_79647026>> completableFuture = this.m_01343159(
            chunkPos, chunkStatus.getRange(), i -> this.m_94280115(chunkStatus, i)
        );
        return completableFuture.thenComposeAsync(
            either -> either.map(
                list -> {
                    try {
                        CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> completableFuturex = chunkStatus.run(
                            this.f_90630102,
                            this.f_66075486,
                            this.f_47017268,
                            this.f_63590765,
                            chunkAccess -> this.m_19681106(chunkHolder),
                            (List<ChunkAccess>)list
                        );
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
                c_79647026 -> {
                    this.m_00360788(chunkPos);
                    return CompletableFuture.completedFuture(Either.right(c_79647026));
                }
            ),
            runnable -> this.f_88160012.tell(C_27540468.m_33300236(chunkHolder, runnable))
        );
    }

    protected void m_00360788(ChunkPos chunkPos) {
        this.f_21090113
            .tell(
                Utils.m_33086432(
                    () -> this.f_35264413.m_27037710(C_61669465.LIGHT, chunkPos, 33 + ChunkStatus.m_18089344(ChunkStatus.DECORATED), chunkPos),
                    () -> "release light ticket " + chunkPos
                )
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

    private CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> m_19681106(ChunkHolder chunkHolder) {
        CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> completableFuture = chunkHolder.m_41494639(ChunkStatus.FULL_CHUNK.m_49204464());
        return completableFuture.thenApplyAsync(either -> {
            ChunkStatus chunkStatus = ChunkHolder.m_18316989(chunkHolder.m_45095840());
            return !chunkStatus.isAtLeast(ChunkStatus.FULL_CHUNK) ? ChunkHolder.f_84074002 : either.mapLeft(chunkAccess -> {
                ChunkPos chunkPos = chunkHolder.getPos();
                WorldChunk worldChunk;
                if (chunkAccess instanceof ImposterProtoChunk) {
                    worldChunk = ((ImposterProtoChunk)chunkAccess).m_89760510();
                } else {
                    worldChunk = new WorldChunk(this.f_90630102, (ProtoChunk)chunkAccess);
                    chunkHolder.m_74450548(new ImposterProtoChunk(worldChunk));
                }

                worldChunk.m_26577299(() -> ChunkHolder.m_60429249(chunkHolder.m_45095840()));
                worldChunk.load();
                if (this.f_45432423.add(chunkPos.toLong())) {
                    worldChunk.setLoaded(true);
                    this.f_90630102.loadEntities(worldChunk.getBlockEntities().values());
                    List<Entity> list = null;
                    TypeInstanceMultiMap[] var6 = worldChunk.getEntities();
                    int var7 = var6.length;

                    for (int var8 = 0; var8 < var7; var8++) {
                        for (Entity entity : var6[var8]) {
                            if (!(entity instanceof PlayerEntity) && !this.f_90630102.m_82460173(entity)) {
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
        }, runnable -> this.f_84918702.tell(C_27540468.m_41418943(runnable, chunkHolder.getPos().toLong(), chunkHolder::m_45095840)));
    }

    public CompletableFuture<Either<WorldChunk, ChunkHolder.C_79647026>> m_90510736(ChunkHolder chunkHolder) {
        ChunkPos chunkPos = chunkHolder.getPos();
        CompletableFuture<Either<List<ChunkAccess>, ChunkHolder.C_79647026>> completableFuture = this.m_01343159(chunkPos, 1, i -> ChunkStatus.FULL_CHUNK);
        CompletableFuture<Either<WorldChunk, ChunkHolder.C_79647026>> completableFuture2 = completableFuture.thenApplyAsync(either -> either.flatMap(list -> {
            WorldChunk worldChunk = (WorldChunk)list.get(list.size() / 2);
            worldChunk.doPostProcessing();
            return Either.left(worldChunk);
        }), runnable -> this.f_84918702.tell(C_27540468.m_33300236(chunkHolder, runnable)));
        completableFuture2.thenAcceptAsync(either -> either.mapLeft(worldChunk -> {
            this.f_84319169.getAndIncrement();
            Packet<?>[] packets = new Packet[2];
            this.m_99964897(chunkPos, false).forEach(serverPlayerEntity -> this.m_14750652(serverPlayerEntity, packets, worldChunk));
            return Either.left(worldChunk);
        }), runnable -> this.f_84918702.tell(C_27540468.m_33300236(chunkHolder, runnable)));
        return completableFuture2;
    }

    public CompletableFuture<Either<WorldChunk, ChunkHolder.C_79647026>> m_51762836(ChunkHolder chunkHolder) {
        return chunkHolder.m_76831749(ChunkStatus.FULL_CHUNK, this).thenApplyAsync(either -> either.mapLeft(chunkAccess -> {
            WorldChunk worldChunk = (WorldChunk)chunkAccess;
            worldChunk.m_22159277();
            return worldChunk;
        }), runnable -> this.f_84918702.tell(C_27540468.m_33300236(chunkHolder, runnable)));
    }

    public int m_79453447() {
        return this.f_84319169.get();
    }

    private boolean m_12093324(ChunkAccess chunkAccess) {
        this.f_63310451.m_76401758(chunkAccess.getPos());
        if (!chunkAccess.isDirty()) {
            return false;
        }

        try {
            this.f_90630102.m_75538572();
        } catch (SessionLockException sessionLockException) {
            f_13317690.error("Couldn't save chunk; already in use by another instance of Minecraft?", sessionLockException);
            return false;
        }

        chunkAccess.setLastSaveTime(this.f_90630102.getTime());
        chunkAccess.setDirty(false);
        ChunkPos chunkPos = chunkAccess.getPos();

        try {
            ChunkStatus chunkStatus = chunkAccess.getStatus();
            if (chunkStatus.getChunkType() != ChunkStatus.ChunkType.WORLD_CHUNK) {
                NbtCompound nbtCompound = this.m_12768904(chunkPos);
                if (nbtCompound != null && AnvilChunkStorage.getChunkType(nbtCompound) == ChunkStatus.ChunkType.WORLD_CHUNK) {
                    return false;
                }

                if (chunkStatus == ChunkStatus.EMPTY && chunkAccess.getStructureStarts().values().stream().noneMatch(StructureStart::m_42672907)) {
                    return false;
                }
            }

            NbtCompound nbtCompound2 = AnvilChunkStorage.m_65663774(this.f_90630102, chunkAccess);
            this.m_69077461(chunkPos, nbtCompound2);
            return true;
        } catch (Exception exception) {
            f_13317690.error("Failed to save chunk {},{}", chunkPos.x, chunkPos.z, exception);
            return false;
        }
    }

    protected void m_77213616(int i) {
        int j = MathHelper.clamp(i + 1, 3, 33);
        if (j != this.f_14209815) {
            int k = this.f_14209815;
            this.f_14209815 = j;
            this.f_35264413.m_01466700(this.f_14209815);

            for (ChunkHolder chunkHolder : this.f_81853488.values()) {
                ChunkPos chunkPos = chunkHolder.getPos();
                Packet<?>[] packets = new Packet[2];
                this.m_99964897(chunkPos, false).forEach(serverPlayerEntity -> {
                    int jx = m_28658599(chunkPos, serverPlayerEntity, true);
                    boolean bl = jx <= k;
                    boolean bl2 = jx <= this.f_14209815;
                    this.m_55480450(serverPlayerEntity, chunkPos, packets, bl, bl2);
                });
            }
        }
    }

    protected void m_55480450(ServerPlayerEntity serverPlayerEntity, ChunkPos chunkPos, Packet<?>[] packets, boolean bl, boolean bl2) {
        if (serverPlayerEntity.world == this.f_90630102) {
            if (bl2 && !bl) {
                ChunkHolder chunkHolder = this.m_85625761(chunkPos.toLong());
                if (chunkHolder != null) {
                    WorldChunk worldChunk = chunkHolder.m_80853977();
                    if (worldChunk != null) {
                        this.m_14750652(serverPlayerEntity, packets, worldChunk);
                    }

                    C_58640458.m_64161663(this.f_90630102, chunkPos);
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

    protected Iterable<ChunkHolder> m_35163247() {
        return Iterables.unmodifiableIterable(this.f_65841868.values());
    }

    void m_66419081(Writer writer) throws IOException {
        C_94504633 c_94504633 = C_94504633.m_58088845()
            .m_15666856("x")
            .m_15666856("z")
            .m_15666856("level")
            .m_15666856("in_memory")
            .m_15666856("status")
            .m_15666856("full_status")
            .m_15666856("accessible_ready")
            .m_15666856("ticking_ready")
            .m_15666856("entity_ticking_ready")
            .m_15666856("ticket")
            .m_15666856("spawning")
            .m_15666856("entity_count")
            .m_15666856("block_entity_count")
            .m_54962336(writer);

        for (Entry<ChunkHolder> entry : this.f_65841868.long2ObjectEntrySet()) {
            ChunkPos chunkPos = new ChunkPos(entry.getLongKey());
            ChunkHolder chunkHolder = entry.getValue();
            Optional<ChunkAccess> optional = Optional.ofNullable(chunkHolder.m_07544169());
            Optional<WorldChunk> optional2 = optional.flatMap(
                chunkAccess -> chunkAccess instanceof WorldChunk ? Optional.of((WorldChunk)chunkAccess) : Optional.empty()
            );
            c_94504633.m_53697033(
                chunkPos.x,
                chunkPos.z,
                chunkHolder.m_45095840(),
                optional.isPresent(),
                optional.map(ChunkAccess::getStatus).orElse(null),
                optional2.map(WorldChunk::m_90749287).orElse(null),
                m_32434175(chunkHolder.m_76116656()),
                m_32434175(chunkHolder.m_37476313()),
                m_32434175(chunkHolder.m_55678831()),
                this.f_35264413.m_55150319(entry.getLongKey()),
                !this.m_31313483(chunkPos),
                optional2.<Integer>map(worldChunk -> Stream.of(worldChunk.getEntities()).mapToInt(TypeInstanceMultiMap::size).sum()).orElse(0),
                optional2.<Integer>map(worldChunk -> worldChunk.getBlockEntities().size()).orElse(0)
            );
        }
    }

    private static String m_32434175(CompletableFuture<Either<WorldChunk, ChunkHolder.C_79647026>> completableFuture) {
        try {
            Either<WorldChunk, ChunkHolder.C_79647026> either = completableFuture.getNow(null);
            return either != null ? either.map(worldChunk -> "done", c_79647026 -> "unloaded") : "not completed";
        } catch (CompletionException completionException) {
            return "failed " + completionException.getCause().getMessage();
        } catch (CancellationException cancellationException) {
            return "cancelled";
        }
    }

    @Nullable
    private NbtCompound m_12768904(ChunkPos chunkPos) throws IOException {
        NbtCompound nbtCompound = this.m_46246189(chunkPos);
        return nbtCompound == null ? null : this.m_34071739(this.f_90630102.getDimension().getType(), this.f_33846313, nbtCompound);
    }

    boolean m_31313483(ChunkPos chunkPos) {
        long l = chunkPos.toLong();
        return !this.f_35264413.m_88599944(l)
            ? true
            : this.f_42345225
                .m_31487869(l)
                .noneMatch(serverPlayerEntity -> !serverPlayerEntity.isSpectator() && m_51507429(chunkPos, serverPlayerEntity) < 16384.0);
    }

    private boolean m_53230987(ServerPlayerEntity serverPlayerEntity) {
        return serverPlayerEntity.isSpectator() && !this.f_90630102.getGameRules().getBoolean(GameRules.SPECTATORS_GENERATE_CHUNKS);
    }

    void m_59659283(ServerPlayerEntity serverPlayerEntity, boolean bl) {
        boolean bl2 = this.m_53230987(serverPlayerEntity);
        boolean bl3 = this.f_42345225.m_10564652(serverPlayerEntity);
        int i = MathHelper.floor(serverPlayerEntity.x) >> 4;
        int j = MathHelper.floor(serverPlayerEntity.z) >> 4;
        if (bl) {
            this.f_42345225.m_58247788(ChunkPos.toLong(i, j), serverPlayerEntity, bl2);
            this.m_17274075(serverPlayerEntity);
            if (!bl2) {
                this.f_35264413.m_94138486(SectionPos.of(serverPlayerEntity), serverPlayerEntity);
            }
        } else {
            SectionPos sectionPos = serverPlayerEntity.m_36445792();
            this.f_42345225.m_30949504(sectionPos.toChunkPos().toLong(), serverPlayerEntity);
            if (!bl3) {
                this.f_35264413.m_29194452(sectionPos, serverPlayerEntity);
            }
        }

        for (int k = i - this.f_14209815; k <= i + this.f_14209815; k++) {
            for (int l = j - this.f_14209815; l <= j + this.f_14209815; l++) {
                ChunkPos chunkPos = new ChunkPos(k, l);
                this.m_55480450(serverPlayerEntity, chunkPos, new Packet[2], !bl, bl);
            }
        }
    }

    private SectionPos m_17274075(ServerPlayerEntity serverPlayerEntity) {
        SectionPos sectionPos = SectionPos.of(serverPlayerEntity);
        serverPlayerEntity.m_68165893(sectionPos);
        serverPlayerEntity.networkHandler.sendPacket(new C_20420733(sectionPos.x(), sectionPos.z()));
        return sectionPos;
    }

    public void m_06365436(ServerPlayerEntity serverPlayerEntity) {
        for (C_60332046.C_42042215 c_42042215 : this.f_64987676.values()) {
            if (c_42042215.f_18421823 == serverPlayerEntity) {
                c_42042215.m_99032577(this.f_90630102.m_82008136());
            } else {
                c_42042215.m_54163252(serverPlayerEntity);
            }
        }

        int i = MathHelper.floor(serverPlayerEntity.x) >> 4;
        int j = MathHelper.floor(serverPlayerEntity.z) >> 4;
        SectionPos sectionPos = serverPlayerEntity.m_36445792();
        SectionPos sectionPos2 = SectionPos.of(serverPlayerEntity);
        long l = sectionPos.toChunkPos().toLong();
        long m = sectionPos2.toChunkPos().toLong();
        boolean bl = this.f_42345225.m_09273060(serverPlayerEntity);
        boolean bl2 = this.m_53230987(serverPlayerEntity);
        boolean bl3 = sectionPos.toLong() != sectionPos2.toLong();
        if (bl3 || bl != bl2) {
            this.m_17274075(serverPlayerEntity);
            if (!bl) {
                this.f_35264413.m_29194452(sectionPos, serverPlayerEntity);
            }

            if (!bl2) {
                this.f_35264413.m_94138486(sectionPos2, serverPlayerEntity);
            }

            if (!bl && bl2) {
                this.f_42345225.m_40623288(serverPlayerEntity);
            }

            if (bl && !bl2) {
                this.f_42345225.m_14952563(serverPlayerEntity);
            }

            if (l != m) {
                this.f_42345225.m_45034854(l, m, serverPlayerEntity);
            }
        }

        int k = sectionPos.x();
        int n = sectionPos.z();
        if (Math.abs(k - i) <= this.f_14209815 * 2 && Math.abs(n - j) <= this.f_14209815 * 2) {
            int o = Math.min(i, k) - this.f_14209815;
            int p = Math.min(j, n) - this.f_14209815;
            int q = Math.max(i, k) + this.f_14209815;
            int r = Math.max(j, n) + this.f_14209815;

            for (int s = o; s <= q; s++) {
                for (int t = p; t <= r; t++) {
                    ChunkPos chunkPos = new ChunkPos(s, t);
                    boolean bl4 = m_65259769(chunkPos, k, n) <= this.f_14209815;
                    boolean bl5 = m_65259769(chunkPos, i, j) <= this.f_14209815;
                    this.m_55480450(serverPlayerEntity, chunkPos, new Packet[2], bl4, bl5);
                }
            }
        } else {
            for (int u = k - this.f_14209815; u <= k + this.f_14209815; u++) {
                for (int v = n - this.f_14209815; v <= n + this.f_14209815; v++) {
                    ChunkPos chunkPos2 = new ChunkPos(u, v);
                    boolean bl6 = true;
                    boolean bl7 = false;
                    this.m_55480450(serverPlayerEntity, chunkPos2, new Packet[2], true, false);
                }
            }

            for (int w = i - this.f_14209815; w <= i + this.f_14209815; w++) {
                for (int x = j - this.f_14209815; x <= j + this.f_14209815; x++) {
                    ChunkPos chunkPos3 = new ChunkPos(w, x);
                    boolean bl8 = false;
                    boolean bl9 = true;
                    this.m_55480450(serverPlayerEntity, chunkPos3, new Packet[2], false, true);
                }
            }
        }
    }

    @Override
    public Stream<ServerPlayerEntity> m_99964897(ChunkPos chunkPos, boolean bl) {
        return this.f_42345225.m_31487869(chunkPos.toLong()).filter(serverPlayerEntity -> {
            int i = m_28658599(chunkPos, serverPlayerEntity, true);
            return i > this.f_14209815 ? false : !bl || i == this.f_14209815;
        });
    }

    protected void m_27109927(Entity entity) {
        if (!(entity instanceof EnderDragonPart)) {
            if (!(entity instanceof LightningBoltEntity)) {
                EntityType<?> entityType = entity.getType();
                int i = entityType.m_70830261() * 16;
                int j = entityType.m_24555791();
                if (this.f_64987676.containsKey(entity.getNetworkId())) {
                    throw new IllegalStateException("Entity is already tracked!");
                }

                C_60332046.C_42042215 c_42042215 = new C_60332046.C_42042215(entity, i, j, entityType.m_09951218());
                this.f_64987676.put(entity.getNetworkId(), c_42042215);
                c_42042215.m_99032577(this.f_90630102.m_82008136());
                if (entity instanceof ServerPlayerEntity) {
                    ServerPlayerEntity serverPlayerEntity = (ServerPlayerEntity)entity;
                    this.m_59659283(serverPlayerEntity, true);

                    for (C_60332046.C_42042215 c_420422152 : this.f_64987676.values()) {
                        if (c_420422152.f_18421823 != serverPlayerEntity) {
                            c_420422152.m_54163252(serverPlayerEntity);
                        }
                    }
                }
            }
        }
    }

    protected void m_60719704(Entity entity) {
        if (entity instanceof ServerPlayerEntity) {
            ServerPlayerEntity serverPlayerEntity = (ServerPlayerEntity)entity;
            this.m_59659283(serverPlayerEntity, false);

            for (C_60332046.C_42042215 c_42042215 : this.f_64987676.values()) {
                c_42042215.m_98978208(serverPlayerEntity);
            }
        }

        C_60332046.C_42042215 c_420422152 = this.f_64987676.remove(entity.getNetworkId());
        if (c_420422152 != null) {
            c_420422152.m_63161804();
        }
    }

    protected void m_74253027() {
        List<ServerPlayerEntity> list = Lists.newArrayList();
        List<ServerPlayerEntity> list2 = this.f_90630102.m_82008136();

        for (C_60332046.C_42042215 c_42042215 : this.f_64987676.values()) {
            SectionPos sectionPos = c_42042215.f_12939464;
            SectionPos sectionPos2 = SectionPos.of(c_42042215.f_18421823);
            if (!Objects.equals(sectionPos, sectionPos2)) {
                c_42042215.m_99032577(list2);
                Entity entity = c_42042215.f_18421823;
                if (entity instanceof ServerPlayerEntity) {
                    list.add((ServerPlayerEntity)entity);
                }

                c_42042215.f_12939464 = sectionPos2;
            }

            c_42042215.f_71534725.m_79352055();
        }

        for (C_60332046.C_42042215 c_420422152 : this.f_64987676.values()) {
            c_420422152.m_99032577(list);
        }
    }

    protected void m_15658954(Entity entity, Packet<?> packet) {
        C_60332046.C_42042215 c_42042215 = this.f_64987676.get(entity.getNetworkId());
        if (c_42042215 != null) {
            c_42042215.m_63776229(packet);
        }
    }

    protected void m_03263688(Entity entity, Packet<?> packet) {
        C_60332046.C_42042215 c_42042215 = this.f_64987676.get(entity.getNetworkId());
        if (c_42042215 != null) {
            c_42042215.m_42716649(packet);
        }
    }

    private void m_14750652(ServerPlayerEntity serverPlayerEntity, Packet<?>[] packets, WorldChunk worldChunk) {
        if (packets[0] == null) {
            packets[0] = new WorldChunkS2CPacket(worldChunk, 65535);
            packets[1] = new C_08834914(worldChunk.getPos(), this.f_63590765);
        }

        serverPlayerEntity.m_93900877(worldChunk.getPos(), packets[0], packets[1]);
        C_58640458.m_64161663(this.f_90630102, worldChunk.getPos());
        List<Entity> list = Lists.newArrayList();
        List<Entity> list2 = Lists.newArrayList();

        for (C_60332046.C_42042215 c_42042215 : this.f_64987676.values()) {
            Entity entity = c_42042215.f_18421823;
            if (entity != serverPlayerEntity && entity.chunkX == worldChunk.getPos().x && entity.chunkZ == worldChunk.getPos().z) {
                c_42042215.m_54163252(serverPlayerEntity);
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

    protected C_94545702 m_47486040() {
        return this.f_63310451;
    }

    public CompletableFuture<Void> m_13039524(WorldChunk worldChunk) {
        return this.f_21090113.submit(() -> worldChunk.m_02165610(this.f_90630102));
    }

    class C_42042215 {
        private final TrackedEntity f_71534725;
        private final Entity f_18421823;
        private final int f_45830691;
        private SectionPos f_12939464;
        private final Set<ServerPlayerEntity> f_04596265 = Sets.newHashSet();

        public C_42042215(Entity entity, int i, int j, boolean bl) {
            this.f_71534725 = new TrackedEntity(C_60332046.this.f_90630102, entity, j, bl, this::m_63776229);
            this.f_18421823 = entity;
            this.f_45830691 = i;
            this.f_12939464 = SectionPos.of(entity);
        }

        @Override
        public boolean equals(Object object) {
            return object instanceof C_60332046.C_42042215
                ? ((C_60332046.C_42042215)object).f_18421823.getNetworkId() == this.f_18421823.getNetworkId()
                : false;
        }

        @Override
        public int hashCode() {
            return this.f_18421823.getNetworkId();
        }

        public void m_63776229(Packet<?> packet) {
            for (ServerPlayerEntity serverPlayerEntity : this.f_04596265) {
                serverPlayerEntity.networkHandler.sendPacket(packet);
            }
        }

        public void m_42716649(Packet<?> packet) {
            this.m_63776229(packet);
            if (this.f_18421823 instanceof ServerPlayerEntity) {
                ((ServerPlayerEntity)this.f_18421823).networkHandler.sendPacket(packet);
            }
        }

        public void m_63161804() {
            for (ServerPlayerEntity serverPlayerEntity : this.f_04596265) {
                this.f_71534725.removePlayer(serverPlayerEntity);
            }
        }

        public void m_98978208(ServerPlayerEntity serverPlayerEntity) {
            if (this.f_04596265.remove(serverPlayerEntity)) {
                this.f_71534725.removePlayer(serverPlayerEntity);
            }
        }

        public void m_54163252(ServerPlayerEntity serverPlayerEntity) {
            if (serverPlayerEntity != this.f_18421823) {
                Vec3d vec3d = new Vec3d(serverPlayerEntity.x, serverPlayerEntity.y, serverPlayerEntity.z).subtract(this.f_71534725.m_71750910());
                int i = Math.min(this.f_45830691, (C_60332046.this.f_14209815 - 1) * 16);
                boolean bl = vec3d.x >= -i && vec3d.x <= i && vec3d.z >= -i && vec3d.z <= i && this.f_18421823.broadcastTo(serverPlayerEntity);
                if (bl) {
                    boolean bl2 = this.f_18421823.teleporting;
                    if (!bl2) {
                        ChunkPos chunkPos = new ChunkPos(this.f_18421823.chunkX, this.f_18421823.chunkZ);
                        ChunkHolder chunkHolder = C_60332046.this.m_85625761(chunkPos.toLong());
                        if (chunkHolder != null && chunkHolder.m_80853977() != null) {
                            bl2 = C_60332046.m_28658599(chunkPos, serverPlayerEntity, false) <= C_60332046.this.f_14209815;
                        }
                    }

                    if (bl2 && this.f_04596265.add(serverPlayerEntity)) {
                        this.f_71534725.m_04942039(serverPlayerEntity);
                    }
                } else if (this.f_04596265.remove(serverPlayerEntity)) {
                    this.f_71534725.removePlayer(serverPlayerEntity);
                }
            }
        }

        public void m_99032577(List<ServerPlayerEntity> list) {
            for (ServerPlayerEntity serverPlayerEntity : list) {
                this.m_54163252(serverPlayerEntity);
            }
        }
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

