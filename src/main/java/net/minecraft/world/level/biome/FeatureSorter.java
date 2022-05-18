package net.minecraft.world.level.biome;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.objects.Object2IntFunction;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenCustomHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.util.Graph;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.apache.commons.lang3.mutable.MutableInt;

public class FeatureSorter {
    public static <T> List<StepFeatureData> buildFeaturesPerStep(List<T> list, Function<T, List<HolderSet<PlacedFeature>>> function, boolean bl) {
        Object2IntMap<PlacedFeature> object2IntMap = new Object2IntOpenHashMap();
        MutableInt mutableInt = new MutableInt(0);
        Comparator<FeatureData> comparator = Comparator.comparingInt(FeatureData::step).thenComparingInt(FeatureData::featureIndex);
        Map<FeatureData, Set<FeatureData>> map = new TreeMap(comparator);
        int i = 0;
        Iterator var8 = list.iterator();

        ArrayList list4;
        int k;

        record FeatureData(int featureIndex, int step, PlacedFeature feature) {
            FeatureData(int i, int j, PlacedFeature placedFeature) {
                this.featureIndex = i;
                this.step = j;
                this.feature = placedFeature;
            }

            public int featureIndex() {
                return this.featureIndex;
            }

            public int step() {
                return this.step;
            }

            public PlacedFeature feature() {
                return this.feature;
            }
        }

        while(var8.hasNext()) {
            T object = var8.next();
            list4 = Lists.newArrayList();
            List<HolderSet<PlacedFeature>> list3 = (List)function.apply(object);
            i = Math.max(i, list3.size());

            for(k = 0; k < list3.size(); ++k) {
                Iterator var13 = ((HolderSet)list3.get(k)).iterator();

                while(var13.hasNext()) {
                    Holder<PlacedFeature> holder = (Holder)var13.next();
                    PlacedFeature placedFeature = (PlacedFeature)holder.value();
                    list4.add(new FeatureData(object2IntMap.computeIfAbsent(placedFeature, (Object2IntFunction)((objectx) -> {
                        return mutableInt.getAndIncrement();
                    })), k, placedFeature));
                }
            }

            for(k = 0; k < list4.size(); ++k) {
                Set<FeatureData> set = (Set)map.computeIfAbsent((FeatureData)list4.get(k), (lvt1) -> {
                    return new TreeSet(comparator);
                });
                if (k < list4.size() - 1) {
                    set.add((FeatureData)list4.get(k + 1));
                }
            }
        }

        Set<FeatureData> set2 = new TreeSet(comparator);
        Set<FeatureData> set3 = new TreeSet(comparator);
        list4 = Lists.newArrayList();
        Iterator var21 = map.keySet().iterator();

        while(var21.hasNext()) {
            FeatureData lvt12 = (FeatureData)var21.next();
            if (!set3.isEmpty()) {
                throw new IllegalStateException("You somehow broke the universe; DFS bork (iteration finished with non-empty in-progress vertex set");
            }

            if (!set2.contains(lvt12)) {
                Objects.requireNonNull(list4);
                if (Graph.depthFirstSearch(map, set2, set3, list4::add, lvt12)) {
                    if (!bl) {
                        throw new IllegalStateException("Feature order cycle found");
                    }

                    List<T> list5 = new ArrayList(list);

                    int l;
                    do {
                        l = list5.size();
                        ListIterator<T> listIterator = list5.listIterator();

                        while(listIterator.hasNext()) {
                            T object2 = listIterator.next();
                            listIterator.remove();

                            try {
                                buildFeaturesPerStep(list5, function, false);
                            } catch (IllegalStateException var18) {
                                continue;
                            }

                            listIterator.add(object2);
                        }
                    } while(l != list5.size());

                    throw new IllegalStateException("Feature order cycle found, involved sources: " + list5);
                }
            }
        }

        Collections.reverse(list4);
        ImmutableList.Builder<StepFeatureData> builder = ImmutableList.builder();

        for(k = 0; k < i; ++k) {
            List<PlacedFeature> list6 = (List)list4.stream().filter((lvt1) -> {
                return lvt1.step() == k;
            }).map(FeatureData::feature).collect(Collectors.toList());
            builder.add((Object)(new StepFeatureData(list6)));
        }

        return builder.build();
    }

    public static record StepFeatureData(List<PlacedFeature> features, ToIntFunction<PlacedFeature> indexMapping) {
        StepFeatureData(List<PlacedFeature> list) {
            this(list, Util.createIndexLookup(list, (i) -> {
                return new Object2IntOpenCustomHashMap(i, Util.identityStrategy());
            }));
        }

        public StepFeatureData(List<PlacedFeature> list, ToIntFunction<PlacedFeature> toIntFunction) {
            this.features = list;
            this.indexMapping = toIntFunction;
        }

        public List<PlacedFeature> features() {
            return this.features;
        }

        public ToIntFunction<PlacedFeature> indexMapping() {
            return this.indexMapping;
        }
    }
}

