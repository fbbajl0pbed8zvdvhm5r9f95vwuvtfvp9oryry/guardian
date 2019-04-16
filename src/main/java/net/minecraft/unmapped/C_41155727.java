package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Either;
import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntMaps;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectAVLTreeSet;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectSortedSet;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import javax.annotation.Nullable;
import net.minecraft.server.ChunkHolder;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.SectionPos;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.WorldChunk;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class C_41155727 {
    private static final Logger f_43633189 = LogManager.getLogger();
    private static final int f_81198471 = 33 + ChunkStatus.m_18089344(ChunkStatus.FULL_CHUNK) - 2;
    private final Long2ObjectMap<ObjectSet<ServerPlayerEntity>> f_94333485 = new Long2ObjectOpenHashMap<>();
    private final Long2ObjectMap<ObjectSet<ServerPlayerEntity>> f_02603141 = new Long2ObjectOpenHashMap<>();
    private final Long2ObjectOpenHashMap<ObjectSortedSet<C_75699279<?>>> f_21790652 = new Long2ObjectOpenHashMap<>();
    private final C_41155727.C_08490338 f_91632232 = new C_41155727.C_08490338();
    private final C_41155727.C_45994672 f_74556929 = new C_41155727.C_45994672();
    private int f_09322926;
    private final C_41155727.C_52629848 f_60331447 = new C_41155727.C_52629848(8);
    private final C_41155727.C_54888483 f_63152449 = new C_41155727.C_54888483(33);
    private final Set<ChunkHolder> f_66371132 = Sets.newHashSet();
    private final ChunkHolder.C_05324453 f_80598587;
    private final C_70178026<C_27540468.C_86767446<Runnable>> f_43220401;
    private final C_70178026<C_27540468.C_57027418> f_08807574;
    private final LongSet f_93360483 = new LongOpenHashSet();
    private final Executor f_77355456;
    private long f_16261393;

    protected C_41155727(Executor executor, Executor executor2) {
        C_38572019<Runnable> c_38572019 = C_38572019.m_29112897(executor2, "player ticket throttler");
        C_27540468 c_27540468 = new C_27540468(ImmutableList.of(c_38572019), executor, 15);
        this.f_80598587 = c_27540468;
        this.f_43220401 = c_27540468.m_18093623(c_38572019, true);
        this.f_08807574 = c_27540468.m_32815870(c_38572019);
        this.f_77355456 = executor2;
    }

    protected void m_06777993(int i) {
        int j = this.m_83507463();
        this.f_09322926 = i;
        int k = this.m_83507463();

        for (Entry<ObjectSet<ServerPlayerEntity>> entry : this.f_02603141.long2ObjectEntrySet()) {
            this.f_74556929.m_74803547(entry.getLongKey(), k, k < j);
        }
    }

    protected void m_81131323() {
        this.f_16261393++;
        ObjectIterator<Entry<ObjectSortedSet<C_75699279<?>>>> objectIterator = this.f_21790652.long2ObjectEntrySet().fastIterator();

        while (objectIterator.hasNext()) {
            Entry<ObjectSortedSet<C_75699279<?>>> entry = objectIterator.next();
            if (entry.getValue().removeIf(c_75699279 -> c_75699279.m_27494594() == C_61669465.UNKNOWN && c_75699279.m_38072331() != this.f_16261393)) {
                this.f_91632232.m_50140656(entry.getLongKey(), this.m_60582216(entry.getValue()), false);
            }

            if (entry.getValue().isEmpty()) {
                objectIterator.remove();
            }
        }
    }

    private int m_60582216(ObjectSortedSet<C_75699279<?>> objectSortedSet) {
        ObjectBidirectionalIterator<C_75699279<?>> objectBidirectionalIterator = objectSortedSet.iterator();
        return objectBidirectionalIterator.hasNext() ? objectBidirectionalIterator.next().m_19481268() : C_60332046.f_58123094 + 1;
    }

    protected abstract boolean m_18035266(long l);

    @Nullable
    protected abstract ChunkHolder m_60684065(long l);

    @Nullable
    protected abstract ChunkHolder m_67681392(long l, int i, @Nullable ChunkHolder chunkHolder, int j);

    public boolean m_97279282(C_60332046 c_60332046) {
        this.f_60331447.m_97466472();
        this.f_63152449.m_97466472();
        this.f_74556929.m_66359991();
        int i = Integer.MAX_VALUE - this.f_91632232.m_16398537(Integer.MAX_VALUE);
        boolean bl = i != 0;
        if (bl) {
        }

        if (!this.f_66371132.isEmpty()) {
            this.f_66371132.forEach(chunkHolderx -> chunkHolderx.m_98696975(c_60332046));
            this.f_66371132.clear();
            return true;
        }

        if (!this.f_93360483.isEmpty()) {
            LongIterator longIterator = this.f_93360483.iterator();

            while (longIterator.hasNext()) {
                long l = longIterator.nextLong();
                if (this.m_81639483(l).stream().anyMatch(c_75699279 -> c_75699279.m_27494594() == C_61669465.PLAYER)) {
                    ChunkHolder chunkHolder = c_60332046.m_36961692(l);
                    if (chunkHolder == null) {
                        throw new IllegalStateException();
                    }

                    CompletableFuture<Either<WorldChunk, ChunkHolder.C_79647026>> completableFuture = chunkHolder.m_55678831();
                    completableFuture.thenAccept(either -> this.f_77355456.execute(() -> this.f_08807574.tell(C_27540468.m_66232921(() -> {}, l, false))));
                }
            }

            this.f_93360483.clear();
        }

        return bl;
    }

    private void m_48541358(long l, C_75699279<?> c_75699279) {
        ObjectSortedSet<C_75699279<?>> objectSortedSet = this.m_81639483(l);
        ObjectBidirectionalIterator<C_75699279<?>> objectBidirectionalIterator = objectSortedSet.iterator();
        int i;
        if (objectBidirectionalIterator.hasNext()) {
            i = objectBidirectionalIterator.next().m_19481268();
        } else {
            i = C_60332046.f_58123094 + 1;
        }

        if (objectSortedSet.add(c_75699279)) {
        }

        if (c_75699279.m_19481268() < i) {
            this.f_91632232.m_50140656(l, c_75699279.m_19481268(), true);
        }
    }

    private void m_00601866(long l, C_75699279<?> c_75699279) {
        ObjectSortedSet<C_75699279<?>> objectSortedSet = this.m_81639483(l);
        if (objectSortedSet.remove(c_75699279)) {
        }

        if (objectSortedSet.isEmpty()) {
            this.f_21790652.remove(l);
        }

        this.f_91632232.m_50140656(l, this.m_60582216(objectSortedSet), false);
    }

    public <T> void m_02368225(C_61669465<T> c_61669465, ChunkPos chunkPos, int i, T object) {
        this.m_48541358(chunkPos.toLong(), new C_75699279<>(c_61669465, i, object, this.f_16261393));
    }

    public <T> void m_27037710(C_61669465<T> c_61669465, ChunkPos chunkPos, int i, T object) {
        C_75699279<T> c_75699279 = new C_75699279<>(c_61669465, i, object, this.f_16261393);
        this.m_00601866(chunkPos.toLong(), c_75699279);
    }

    public <T> void m_21213213(C_61669465<T> c_61669465, ChunkPos chunkPos, int i, T object) {
        this.m_48541358(chunkPos.toLong(), new C_75699279<>(c_61669465, 33 - i, object, this.f_16261393));
    }

    public <T> void m_78148001(C_61669465<T> c_61669465, ChunkPos chunkPos, int i, T object) {
        C_75699279<T> c_75699279 = new C_75699279<>(c_61669465, 33 - i, object, this.f_16261393);
        this.m_00601866(chunkPos.toLong(), c_75699279);
    }

    private ObjectSortedSet<C_75699279<?>> m_81639483(long l) {
        return this.f_21790652.computeIfAbsent(l, lx -> new ObjectAVLTreeSet<>());
    }

    protected void m_94365818(ChunkPos chunkPos, boolean bl) {
        C_75699279<ChunkPos> c_75699279 = new C_75699279<>(C_61669465.FORCED, 32, chunkPos, this.f_16261393);
        if (bl) {
            this.m_48541358(chunkPos.toLong(), c_75699279);
        } else {
            this.m_00601866(chunkPos.toLong(), c_75699279);
        }
    }

    private int m_83507463() {
        return 16 - this.f_09322926;
    }

    public void m_94138486(SectionPos sectionPos, ServerPlayerEntity serverPlayerEntity) {
        long l = sectionPos.toChunkPos().toLong();
        serverPlayerEntity.m_68165893(sectionPos);
        serverPlayerEntity.networkHandler.sendPacket(new C_20420733(sectionPos.x(), sectionPos.z()));
        this.f_02603141.computeIfAbsent(sectionPos.toLong(), lx -> new ObjectOpenHashSet<>()).add(serverPlayerEntity);
        this.f_94333485.computeIfAbsent(l, lx -> new ObjectOpenHashSet<>()).add(serverPlayerEntity);
        this.f_60331447.m_50140656(l, 0, true);
        this.f_63152449.m_50140656(l, 0, true);
        this.f_74556929.m_74803547(sectionPos.toLong(), this.m_83507463(), true);
    }

    public void m_29194452(SectionPos sectionPos, ServerPlayerEntity serverPlayerEntity) {
        long l = sectionPos.toChunkPos().toLong();
        ObjectSet<ServerPlayerEntity> objectSet = this.f_02603141.get(sectionPos.toLong());
        if (objectSet != null) {
            objectSet.remove(serverPlayerEntity);
            if (objectSet.isEmpty()) {
                this.f_02603141.remove(sectionPos.toLong());
                this.f_74556929.m_74803547(sectionPos.toLong(), Integer.MAX_VALUE, false);
            }

            ObjectSet<ServerPlayerEntity> objectSet2 = this.f_94333485.get(l);
            objectSet2.remove(serverPlayerEntity);
            if (objectSet2.isEmpty()) {
                this.f_94333485.remove(l);
                this.f_60331447.m_50140656(l, Integer.MAX_VALUE, false);
                this.f_63152449.m_50140656(l, Integer.MAX_VALUE, false);
            }
        }
    }

    protected void m_01466700(int i) {
        this.f_63152449.m_19715674(i);
    }

    public int m_91747579() {
        this.f_60331447.m_97466472();
        return this.f_60331447.f_06519143.size();
    }

    class C_08490338 extends C_84320732 {
        public C_08490338() {
            super(C_60332046.f_58123094 + 2, 16, 256);
        }

        @Override
        protected int m_11446406(long l) {
            ObjectSortedSet<C_75699279<?>> objectSortedSet = C_41155727.this.f_21790652.get(l);
            if (objectSortedSet == null) {
                return Integer.MAX_VALUE;
            }

            ObjectBidirectionalIterator<C_75699279<?>> objectBidirectionalIterator = objectSortedSet.iterator();
            return !objectBidirectionalIterator.hasNext() ? Integer.MAX_VALUE : objectBidirectionalIterator.next().m_19481268();
        }

        @Override
        protected int m_46092813(long l) {
            if (!C_41155727.this.m_18035266(l)) {
                ChunkHolder chunkHolder = C_41155727.this.m_60684065(l);
                if (chunkHolder != null) {
                    return chunkHolder.m_45095840();
                }
            }

            return C_60332046.f_58123094 + 1;
        }

        @Override
        protected void m_96468888(long l, int i) {
            ChunkHolder chunkHolder = C_41155727.this.m_60684065(l);
            int j = chunkHolder == null ? C_60332046.f_58123094 + 1 : chunkHolder.m_45095840();
            if (j != i) {
                chunkHolder = C_41155727.this.m_67681392(l, i, chunkHolder, j);
                if (chunkHolder != null) {
                    C_41155727.this.f_66371132.add(chunkHolder);
                }
            }
        }

        public int m_16398537(int i) {
            return this.m_81276075(i);
        }
    }

    class C_45994672 extends C_33562525 {
        protected final Long2ByteMap f_56467657 = new Long2ByteOpenHashMap();

        protected C_45994672() {
            super(18, 16, 256);
            this.f_56467657.defaultReturnValue((byte)18);
        }

        @Override
        protected int m_46092813(long l) {
            return this.f_56467657.get(l);
        }

        @Override
        protected void m_96468888(long l, int i) {
            if (i > 16) {
                this.f_56467657.remove(l);
            } else {
                this.f_56467657.put(l, (byte)i);
            }
        }

        @Override
        protected int m_38391197(long l) {
            return this.m_06026875(l) ? C_41155727.this.m_83507463() : Integer.MAX_VALUE;
        }

        private boolean m_06026875(long l) {
            ObjectSet<ServerPlayerEntity> objectSet = C_41155727.this.f_02603141.get(l);
            return objectSet != null && !objectSet.isEmpty();
        }

        public void m_66359991() {
            this.m_81276075(Integer.MAX_VALUE);
        }
    }

    class C_52629848 extends C_84320732 {
        protected final Long2ByteMap f_06519143 = new Long2ByteOpenHashMap();
        protected final int f_84644289;

        protected C_52629848(int i) {
            super(i + 2, 16, 256);
            this.f_84644289 = i;
            this.f_06519143.defaultReturnValue((byte)(i + 2));
        }

        @Override
        protected int m_46092813(long l) {
            return this.f_06519143.get(l);
        }

        @Override
        protected void m_96468888(long l, int i) {
            byte b;
            if (i > this.f_84644289) {
                b = this.f_06519143.remove(l);
            } else {
                b = this.f_06519143.put(l, (byte)i);
            }

            this.m_03733138(l, b, i);
        }

        protected void m_03733138(long l, int i, int j) {
        }

        @Override
        protected int m_11446406(long l) {
            return this.m_84833734(l) ? 0 : Integer.MAX_VALUE;
        }

        private boolean m_84833734(long l) {
            ObjectSet<ServerPlayerEntity> objectSet = C_41155727.this.f_94333485.get(l);
            return objectSet != null && !objectSet.isEmpty();
        }

        public void m_97466472() {
            this.m_81276075(Integer.MAX_VALUE);
        }
    }

    class C_54888483 extends C_41155727.C_52629848 {
        private int f_47355777;
        private final Long2IntMap f_46474604 = Long2IntMaps.synchronize(new Long2IntOpenHashMap());
        private final LongSet f_43533102 = new LongOpenHashSet();

        protected C_54888483(int i) {
            super(i);
            this.f_47355777 = 0;
            this.f_46474604.defaultReturnValue(i + 2);
        }

        @Override
        protected void m_03733138(long l, int i, int j) {
            this.f_43533102.add(l);
        }

        public void m_19715674(int i) {
            for (it.unimi.dsi.fastutil.longs.Long2ByteMap.Entry entry : this.f_06519143.long2ByteEntrySet()) {
                byte b = entry.getByteValue();
                long l = entry.getLongKey();
                this.m_68151681(l, b, this.m_77664567(b), b <= i - 2);
            }

            this.f_47355777 = i;
        }

        private void m_68151681(long l, int i, boolean bl, boolean bl2) {
            if (bl != bl2) {
                C_75699279<?> c_75699279 = new C_75699279<>(C_61669465.PLAYER, C_41155727.f_81198471, new ChunkPos(l), C_41155727.this.f_16261393);
                if (bl2) {
                    C_41155727.this.f_43220401.tell(C_27540468.m_41418943(() -> C_41155727.this.f_77355456.execute(() -> {
                        C_41155727.this.m_48541358(l, c_75699279);
                        C_41155727.this.f_93360483.add(l);
                    }), l, () -> i));
                } else {
                    C_41155727.this.f_08807574
                        .tell(C_27540468.m_66232921(() -> C_41155727.this.f_77355456.execute(() -> C_41155727.this.m_00601866(l, c_75699279)), l, true));
                }
            }
        }

        @Override
        public void m_97466472() {
            super.m_97466472();
            if (!this.f_43533102.isEmpty()) {
                LongIterator longIterator = this.f_43533102.iterator();

                while (longIterator.hasNext()) {
                    long l = longIterator.nextLong();
                    int i = this.f_46474604.get(l);
                    int j = this.m_46092813(l);
                    if (i != j) {
                        C_41155727.this.f_80598587.m_14867189(new ChunkPos(l), () -> this.f_46474604.get(l), j, ix -> this.f_46474604.put(l, ix));
                        this.m_68151681(l, j, this.m_77664567(i), this.m_77664567(j));
                    }
                }

                this.f_43533102.clear();
            }
        }

        private boolean m_77664567(int i) {
            return i <= this.f_47355777 - 2;
        }
    }
}

