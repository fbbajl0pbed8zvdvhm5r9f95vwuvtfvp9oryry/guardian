package net.minecraft.unmapped;

import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectAVLTreeSet;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectSortedSet;
import java.util.Set;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.server.ChunkHolder;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.chunk.ServerChunkCache;
import net.minecraft.util.math.ChunkPos;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class C_41155727 extends C_84320732 {
    private static final Logger f_43633189 = LogManager.getLogger();
    private final Long2ObjectOpenHashMap<ObjectSortedSet<C_75699279<?>>> f_21790652 = new Long2ObjectOpenHashMap<>();
    private final C_41155727.C_52629848 f_44404161 = new C_41155727.C_52629848() {
        @Override
        protected boolean m_84833734(long l) {
            return C_41155727.this.m_81639483(l).stream().anyMatch(c_75699279 -> c_75699279.m_27494594() == C_61669465.PLAYER);
        }
    };
    private final Set<ChunkHolder> f_66371132 = Sets.newHashSet();
    private long f_16261393;

    protected C_41155727() {
        super(ServerChunkCache.f_31875654 + 2, 16, 256);
    }

    protected void m_81131323() {
        this.f_16261393++;
        ObjectIterator<Entry<ObjectSortedSet<C_75699279<?>>>> objectIterator = this.f_21790652.long2ObjectEntrySet().fastIterator();

        while (objectIterator.hasNext()) {
            Entry<ObjectSortedSet<C_75699279<?>>> entry = objectIterator.next();
            if (entry.getValue().removeIf(c_75699279 -> c_75699279.m_27494594() == C_61669465.UNKNOWN && c_75699279.m_38072331() != this.f_16261393)) {
                this.m_50140656(entry.getLongKey(), this.m_60582216(entry.getValue()), false);
            }

            if (entry.getValue().isEmpty()) {
                objectIterator.remove();
            }
        }
    }

    private int m_60582216(ObjectSortedSet<C_75699279<?>> objectSortedSet) {
        ObjectBidirectionalIterator<C_75699279<?>> objectBidirectionalIterator = objectSortedSet.iterator();
        return objectBidirectionalIterator.hasNext() ? objectBidirectionalIterator.next().m_19481268() : ServerChunkCache.f_31875654 + 1;
    }

    @Override
    protected int m_46092813(long l) {
        if (!this.m_18035266(l)) {
            ChunkHolder chunkHolder = this.m_60684065(l);
            if (chunkHolder != null) {
                return chunkHolder.m_45095840();
            }
        }

        return ServerChunkCache.f_31875654 + 1;
    }

    protected abstract boolean m_18035266(long l);

    @Nullable
    protected abstract ChunkHolder m_60684065(long l);

    @Override
    protected void m_96468888(long l, int i) {
        ChunkHolder chunkHolder = this.m_60684065(l);
        int j = chunkHolder == null ? ServerChunkCache.f_31875654 + 1 : chunkHolder.m_45095840();
        if (j != i) {
            chunkHolder = this.m_67681392(l, i, chunkHolder, j);
            if (chunkHolder != null) {
                this.f_66371132.add(chunkHolder);
            }
        }
    }

    @Nullable
    protected abstract ChunkHolder m_67681392(long l, int i, @Nullable ChunkHolder chunkHolder, int j);

    @Override
    protected int m_11446406(long l) {
        ObjectSortedSet<C_75699279<?>> objectSortedSet = this.f_21790652.get(l);
        if (objectSortedSet == null) {
            return Integer.MAX_VALUE;
        }

        ObjectBidirectionalIterator<C_75699279<?>> objectBidirectionalIterator = objectSortedSet.iterator();
        return !objectBidirectionalIterator.hasNext() ? Integer.MAX_VALUE : objectBidirectionalIterator.next().m_19481268();
    }

    public boolean m_97279282(C_60332046 c_60332046) {
        int i = Integer.MAX_VALUE - this.m_81276075(Integer.MAX_VALUE);
        boolean bl = i != 0;
        if (bl) {
        }

        if (!this.f_66371132.isEmpty()) {
            this.f_66371132.forEach(chunkHolder -> chunkHolder.m_98696975(c_60332046));
            this.f_66371132.clear();
            return true;
        } else {
            return bl;
        }
    }

    private void m_48541358(long l, C_75699279<?> c_75699279) {
        ObjectSortedSet<C_75699279<?>> objectSortedSet = this.m_81639483(l);
        ObjectBidirectionalIterator<C_75699279<?>> objectBidirectionalIterator = objectSortedSet.iterator();
        int i;
        if (objectBidirectionalIterator.hasNext()) {
            i = objectBidirectionalIterator.next().m_19481268();
        } else {
            i = ServerChunkCache.f_31875654 + 1;
        }

        objectSortedSet.add(c_75699279);
        if (c_75699279.m_19481268() < i) {
            this.m_50140656(l, c_75699279.m_19481268(), true);
        }
    }

    public <T> void m_02368225(C_61669465<T> c_61669465, ChunkPos chunkPos, int i, T object) {
        this.m_48541358(chunkPos.toLong(), new C_75699279<>(c_61669465, i, object, this.f_16261393));
    }

    public <T> void m_21213213(C_61669465<T> c_61669465, ChunkPos chunkPos, int i, T object) {
        this.m_48541358(chunkPos.toLong(), new C_75699279<>(c_61669465, 33 - i, object, this.f_16261393));
    }

    public <T> void m_78148001(C_61669465<T> c_61669465, ChunkPos chunkPos, int i, T object) {
        ObjectSortedSet<C_75699279<?>> objectSortedSet = this.m_81639483(chunkPos.toLong());
        C_75699279<T> c_75699279 = new C_75699279<>(c_61669465, 33 - i, object, this.f_16261393);
        objectSortedSet.remove(c_75699279);
        this.m_50140656(chunkPos.toLong(), this.m_60582216(objectSortedSet), false);
    }

    private ObjectSortedSet<C_75699279<?>> m_81639483(long l) {
        return this.f_21790652.computeIfAbsent(l, lx -> new ObjectAVLTreeSet<>());
    }

    protected void m_94365818(ChunkPos chunkPos, boolean bl) {
        C_75699279<ChunkPos> c_75699279 = new C_75699279<>(C_61669465.FORCED, 32, chunkPos, this.f_16261393);
        if (bl) {
            this.m_48541358(chunkPos.toLong(), c_75699279);
        } else {
            ObjectSortedSet<C_75699279<?>> objectSortedSet = this.m_81639483(chunkPos.toLong());
            objectSortedSet.remove(c_75699279);
            this.m_50140656(chunkPos.toLong(), this.m_60582216(objectSortedSet), false);
        }
    }

    public void m_94138486(long l, int i, ServerPlayerEntity serverPlayerEntity) {
        this.m_48541358(l, serverPlayerEntity.m_18865961(l, i, this.f_16261393));
        this.f_44404161.m_50140656(l, 0, true);
    }

    public void m_29194452(long l, ServerPlayerEntity serverPlayerEntity) {
        ObjectSortedSet<C_75699279<?>> objectSortedSet = this.m_81639483(l);
        objectSortedSet.remove(serverPlayerEntity.m_87582000());
        this.m_50140656(l, this.m_60582216(objectSortedSet), false);
        this.f_44404161
            .m_50140656(l, objectSortedSet.stream().anyMatch(c_75699279 -> c_75699279.m_27494594() == C_61669465.PLAYER) ? 0 : Integer.MAX_VALUE, false);
    }

    protected void m_01466700(int i) {
        for (Entry<ObjectSortedSet<C_75699279<?>>> entry : this.f_21790652.long2ObjectEntrySet()) {
            ObjectSortedSet<C_75699279<?>> objectSortedSet = entry.getValue();
            if (!objectSortedSet.isEmpty()) {
                int j = objectSortedSet.first().m_19481268();

                for (C_75699279<?> c_75699279 : objectSortedSet.stream()
                    .filter(c_75699279x -> c_75699279x.m_27494594() == C_61669465.PLAYER)
                    .collect(Collectors.toList())) {
                    objectSortedSet.remove(c_75699279);
                    objectSortedSet.add(c_75699279.m_99293672(i));
                }

                int k = objectSortedSet.first().m_19481268();
                if (j != k) {
                    this.m_50140656(entry.getLongKey(), k, k < j);
                }
            }
        }
    }

    public int m_91747579() {
        this.f_44404161.m_97466472();
        return this.f_44404161.f_06519143.size();
    }

    abstract static class C_52629848 extends C_84320732 {
        private final Long2ByteMap f_06519143 = new Long2ByteOpenHashMap();

        protected C_52629848() {
            super(10, 16, 256);
            this.f_06519143.defaultReturnValue((byte)10);
        }

        @Override
        protected int m_46092813(long l) {
            return this.f_06519143.get(l);
        }

        @Override
        protected void m_96468888(long l, int i) {
            if (i > 8) {
                this.f_06519143.remove(l);
            } else {
                this.f_06519143.put(l, (byte)i);
            }
        }

        @Override
        protected int m_11446406(long l) {
            return this.m_84833734(l) ? 0 : Integer.MAX_VALUE;
        }

        protected abstract boolean m_84833734(long l);

        public void m_97466472() {
            this.m_81276075(Integer.MAX_VALUE);
        }
    }
}

