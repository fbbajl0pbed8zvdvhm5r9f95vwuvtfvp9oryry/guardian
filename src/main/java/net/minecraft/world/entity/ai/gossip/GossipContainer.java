package net.minecraft.world.entity.ai.gossip;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import it.unimi.dsi.fastutil.ints.IntBinaryOperator;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.DoublePredicate;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.UUIDUtil;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.VisibleForDebug;

public class GossipContainer {
    public static final int DISCARD_THRESHOLD = 2;
    private final Map<UUID, EntityGossips> gossips = Maps.newHashMap();

    @VisibleForDebug
    public Map<UUID, Object2IntMap<GossipType>> getGossipEntries() {
        Map<UUID, Object2IntMap<GossipType>> map = Maps.newHashMap();
        this.gossips.keySet().forEach((uUID) -> {
            EntityGossips entityGossips = (EntityGossips)this.gossips.get(uUID);
            map.put(uUID, entityGossips.entries);
        });
        return map;
    }

    public void decay() {
        Iterator<EntityGossips> iterator = this.gossips.values().iterator();

        while(iterator.hasNext()) {
            EntityGossips entityGossips = (EntityGossips)iterator.next();
            entityGossips.decay();
            if (entityGossips.isEmpty()) {
                iterator.remove();
            }
        }

    }

    private Stream<GossipEntry> unpack() {
        return this.gossips.entrySet().stream().flatMap((entry) -> {
            return ((EntityGossips)entry.getValue()).unpack((UUID)entry.getKey());
        });
    }

    private Collection<GossipEntry> selectGossipsForTransfer(RandomSource randomSource, int i) {
        List<GossipEntry> list = (List)this.unpack().collect(Collectors.toList());
        if (list.isEmpty()) {
            return Collections.emptyList();
        } else {
            int[] is = new int[list.size()];
            int j = 0;

            for(int k = 0; k < list.size(); ++k) {
                GossipEntry gossipEntry = (GossipEntry)list.get(k);
                j += Math.abs(gossipEntry.weightedValue());
                is[k] = j - 1;
            }

            Set<GossipEntry> set = Sets.newIdentityHashSet();

            for(int l = 0; l < i; ++l) {
                int m = randomSource.nextInt(j);
                int n = Arrays.binarySearch(is, m);
                set.add((GossipEntry)list.get(n < 0 ? -n - 1 : n));
            }

            return set;
        }
    }

    private EntityGossips getOrCreate(UUID uUID) {
        return (EntityGossips)this.gossips.computeIfAbsent(uUID, (uUIDx) -> {
            return new EntityGossips();
        });
    }

    public void transferFrom(GossipContainer gossipContainer, RandomSource randomSource, int i) {
        Collection<GossipEntry> collection = gossipContainer.selectGossipsForTransfer(randomSource, i);
        collection.forEach((gossipEntry) -> {
            int i = gossipEntry.value - gossipEntry.type.decayPerTransfer;
            if (i >= 2) {
                this.getOrCreate(gossipEntry.target).entries.mergeInt(gossipEntry.type, i, (IntBinaryOperator)(GossipContainer::mergeValuesForTransfer));
            }

        });
    }

    public int getReputation(UUID uUID, Predicate<GossipType> predicate) {
        EntityGossips entityGossips = (EntityGossips)this.gossips.get(uUID);
        return entityGossips != null ? entityGossips.weightedValue(predicate) : 0;
    }

    public long getCountForType(GossipType gossipType, DoublePredicate doublePredicate) {
        return this.gossips.values().stream().filter((entityGossips) -> {
            return doublePredicate.test((double)(entityGossips.entries.getOrDefault(gossipType, 0) * gossipType.weight));
        }).count();
    }

    public void add(UUID uUID, GossipType gossipType, int i) {
        EntityGossips entityGossips = this.getOrCreate(uUID);
        entityGossips.entries.mergeInt(gossipType, i, (IntBinaryOperator)((ix, j) -> {
            return this.mergeValuesForAddition(gossipType, ix, j);
        }));
        entityGossips.makeSureValueIsntTooLowOrTooHigh(gossipType);
        if (entityGossips.isEmpty()) {
            this.gossips.remove(uUID);
        }

    }

    public void remove(UUID uUID, GossipType gossipType, int i) {
        this.add(uUID, gossipType, -i);
    }

    public void remove(UUID uUID, GossipType gossipType) {
        EntityGossips entityGossips = (EntityGossips)this.gossips.get(uUID);
        if (entityGossips != null) {
            entityGossips.remove(gossipType);
            if (entityGossips.isEmpty()) {
                this.gossips.remove(uUID);
            }
        }

    }

    public void remove(GossipType gossipType) {
        Iterator<EntityGossips> iterator = this.gossips.values().iterator();

        while(iterator.hasNext()) {
            EntityGossips entityGossips = (EntityGossips)iterator.next();
            entityGossips.remove(gossipType);
            if (entityGossips.isEmpty()) {
                iterator.remove();
            }
        }

    }

    public <T> Dynamic<T> store(DynamicOps<T> dynamicOps) {
        return new Dynamic(dynamicOps, dynamicOps.createList(this.unpack().map((gossipEntry) -> {
            return gossipEntry.store(dynamicOps);
        }).map(Dynamic::getValue)));
    }

    public void update(Dynamic<?> dynamic) {
        dynamic.asStream().map(GossipEntry::load).flatMap((dataResult) -> {
            return dataResult.result().stream();
        }).forEach((gossipEntry) -> {
            this.getOrCreate(gossipEntry.target).entries.put(gossipEntry.type, gossipEntry.value);
        });
    }

    private static int mergeValuesForTransfer(int i, int j) {
        return Math.max(i, j);
    }

    private int mergeValuesForAddition(GossipType gossipType, int i, int j) {
        int k = i + j;
        return k > gossipType.max ? Math.max(gossipType.max, i) : k;
    }

    static class EntityGossips {
        final Object2IntMap<GossipType> entries = new Object2IntOpenHashMap();

        public int weightedValue(Predicate<GossipType> predicate) {
            return this.entries.object2IntEntrySet().stream().filter((entry) -> {
                return predicate.test((GossipType)entry.getKey());
            }).mapToInt((entry) -> {
                return entry.getIntValue() * ((GossipType)entry.getKey()).weight;
            }).sum();
        }

        public Stream<GossipEntry> unpack(UUID uUID) {
            return this.entries.object2IntEntrySet().stream().map((entry) -> {
                return new GossipEntry(uUID, (GossipType)entry.getKey(), entry.getIntValue());
            });
        }

        public void decay() {
            ObjectIterator<Object2IntMap.Entry<GossipType>> objectIterator = this.entries.object2IntEntrySet().iterator();

            while(objectIterator.hasNext()) {
                Object2IntMap.Entry<GossipType> entry = (Object2IntMap.Entry)objectIterator.next();
                int i = entry.getIntValue() - ((GossipType)entry.getKey()).decayPerDay;
                if (i < 2) {
                    objectIterator.remove();
                } else {
                    entry.setValue(i);
                }
            }

        }

        public boolean isEmpty() {
            return this.entries.isEmpty();
        }

        public void makeSureValueIsntTooLowOrTooHigh(GossipType gossipType) {
            int i = this.entries.getInt(gossipType);
            if (i > gossipType.max) {
                this.entries.put(gossipType, gossipType.max);
            }

            if (i < 2) {
                this.remove(gossipType);
            }

        }

        public void remove(GossipType gossipType) {
            this.entries.removeInt(gossipType);
        }
    }

    private static class GossipEntry {
        public static final String TAG_TARGET = "Target";
        public static final String TAG_TYPE = "Type";
        public static final String TAG_VALUE = "Value";
        public final UUID target;
        public final GossipType type;
        public final int value;

        public GossipEntry(UUID uUID, GossipType gossipType, int i) {
            this.target = uUID;
            this.type = gossipType;
            this.value = i;
        }

        public int weightedValue() {
            return this.value * this.type.weight;
        }

        public String toString() {
            return "GossipEntry{target=" + this.target + ", type=" + this.type + ", value=" + this.value + "}";
        }

        public <T> Dynamic<T> store(DynamicOps<T> dynamicOps) {
            return new Dynamic(dynamicOps, dynamicOps.createMap((Map)ImmutableMap.of(dynamicOps.createString("Target"), UUIDUtil.CODEC.encodeStart(dynamicOps, this.target).result().orElseThrow(RuntimeException::new), dynamicOps.createString("Type"), dynamicOps.createString(this.type.id), dynamicOps.createString("Value"), dynamicOps.createInt(this.value))));
        }

        public static DataResult<GossipEntry> load(Dynamic<?> dynamic) {
            return DataResult.unbox(DataResult.instance().group(dynamic.get("Target").read(UUIDUtil.CODEC), dynamic.get("Type").asString().map(GossipType::byId), dynamic.get("Value").read(ExtraCodecs.POSITIVE_INT)).apply(DataResult.instance(), (Function3)(GossipEntry::new)));
        }
    }
}

