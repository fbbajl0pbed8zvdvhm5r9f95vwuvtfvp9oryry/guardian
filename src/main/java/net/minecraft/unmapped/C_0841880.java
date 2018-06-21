package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.util.BitStorage;
import net.minecraft.util.Utils;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction8;
import net.minecraft.util.math.MathHelper;

public class C_0841880 extends C_2182729 {
    private static final Direction[] f_4590730 = Direction.values();
    private static final Object2IntMap<String> f_2372058 = Utils.make(new Object2IntOpenHashMap<>(), object2IntOpenHashMap -> {
        object2IntOpenHashMap.put("minecraft:acacia_leaves", 0);
        object2IntOpenHashMap.put("minecraft:birch_leaves", 1);
        object2IntOpenHashMap.put("minecraft:dark_oak_leaves", 2);
        object2IntOpenHashMap.put("minecraft:jungle_leaves", 3);
        object2IntOpenHashMap.put("minecraft:oak_leaves", 4);
        object2IntOpenHashMap.put("minecraft:spruce_leaves", 5);
    });
    private static final Set<String> f_5225435 = ImmutableSet.of(
        "minecraft:acacia_bark",
        "minecraft:birch_bark",
        "minecraft:dark_oak_bark",
        "minecraft:jungle_bark",
        "minecraft:oak_bark",
        "minecraft:spruce_bark",
        "minecraft:acacia_log",
        "minecraft:birch_log",
        "minecraft:dark_oak_log",
        "minecraft:jungle_log",
        "minecraft:oak_log",
        "minecraft:spruce_log",
        "minecraft:stripped_acacia_log",
        "minecraft:stripped_birch_log",
        "minecraft:stripped_dark_oak_log",
        "minecraft:stripped_jungle_log",
        "minecraft:stripped_oak_log",
        "minecraft:stripped_spruce_log"
    );

    public C_0841880(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    protected C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_6724949().m_2073957(C_3580359.f_6861002);
        C_4742812<?> c_4742812 = c_9475358.m_7558365("Level");
        C_4742812<?> c_47428122 = c_4742812.m_3528141().m_7558365("Sections");
        C_9475358<?> c_94753582 = c_47428122.m_3528141();
        if (!(c_94753582 instanceof C_7470289.C_1583387)) {
            throw new IllegalStateException("Expecting sections to be a list.");
        }

        C_9475358<?> c_94753583 = ((C_7470289.C_1583387)c_94753582).m_4298319();
        C_4742812<?> c_47428123 = C_3580359.m_5371591(c_94753583);
        return this.m_2540837(
            "Leaves fix",
            c_9475358,
            c_2062529 -> c_2062529.m_4467880(
                c_4742812,
                c_2062529x -> {
                    int[] is = new int[]{0};
                    C_2062529<?> c_20625292 = c_2062529x.m_4467880(
                        c_47428122,
                        c_2062529xx -> {
                            Int2ObjectMap<C_0841880.C_8681366> int2ObjectMap = new Int2ObjectOpenHashMap<>(
                                c_2062529xx.m_1932826(c_47428123)
                                    .stream()
                                    .map(c_2062529xxx -> new C_0841880.C_8681366(c_2062529xxx))
                                    .collect(Collectors.toMap(C_0841880.C_8681366::m_1313372, c_8681366 -> (C_0841880.C_8681366)c_8681366))
                            );
                            if (int2ObjectMap.values().stream().allMatch(C_0841880.C_8681366::m_7502354)) {
                                return c_2062529xx;
                            }

                            List<IntSet> list = Lists.newArrayList();

                            for (int i = 0; i < 7; i++) {
                                list.add(new IntOpenHashSet());
                            }

                            for (C_0841880.C_8681366 c_8681366 : int2ObjectMap.values()) {
                                if (!c_8681366.m_7502354()) {
                                    for (int j = 0; j < 4096; j++) {
                                        int k = c_8681366.m_2606893(j);
                                        if (c_8681366.m_3748482(k)) {
                                            list.get(0).add(c_8681366.m_1313372() << 12 | j);
                                        } else if (c_8681366.m_7515671(k)) {
                                            int l = this.m_5628739(j);
                                            int m = this.m_4109444(j);
                                            is[0] |= Direction8.m_3319722(l == 0, l == 15, m == 0, m == 15);
                                        }
                                    }
                                }
                            }

                            for (int n = 1; n < 7; n++) {
                                IntSet intSet = list.get(n - 1);
                                IntSet intSet2 = list.get(n);
                                IntIterator intIterator = intSet.iterator();

                                while (intIterator.hasNext()) {
                                    int o = intIterator.nextInt();
                                    int p = this.m_5628739(o);
                                    int q = this.m_8074910(o);
                                    int r = this.m_4109444(o);

                                    for (Direction direction : f_4590730) {
                                        int s = p + direction.getOffsetX();
                                        int t = q + direction.getOffsetY();
                                        int u = r + direction.getOffsetZ();
                                        if (s >= 0 && s <= 15 && u >= 0 && u <= 15 && t >= 0 && t <= 255) {
                                            C_0841880.C_8681366 c_86813662 = int2ObjectMap.get(t >> 4);
                                            if (c_86813662 != null && !c_86813662.m_7502354()) {
                                                int v = m_2369680(s, t & 15, u);
                                                int w = c_86813662.m_2606893(v);
                                                if (c_86813662.m_7515671(w)) {
                                                    int x = c_86813662.m_0766642(w);
                                                    if (x > n) {
                                                        c_86813662.m_2632353(v, w, n);
                                                        intSet2.add(m_2369680(s, t, u));
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            return c_2062529xx.m_4467880(
                                c_47428123,
                                c_2062529xxx -> int2ObjectMap.get(c_2062529xxx.m_9099615(C_3580359.m_4619061()).m_5130177("Y")).m_2842302(c_2062529xxx)
                            );
                        }
                    );
                    if (is[0] != 0) {
                        c_20625292 = c_20625292.m_9613191(
                            C_3580359.m_4619061(),
                            c_8215692 -> {
                                C_8215692<?> c_82156922 = c_8215692.m_9719591("UpgradeData");
                                return c_8215692.m_8354728(
                                    "UpgradeData", c_82156922.m_8354728("Sides", c_8215692.m_5470005((byte)(c_82156922.m_2926390("Sides") | is[0])))
                                );
                            }
                        );
                    }

                    return c_20625292;
                }
            )
        );
    }

    private static int m_2369680(int i, int j, int k) {
        return j << 8 | k << 4 | i;
    }

    private int m_5628739(int i) {
        return i & 15;
    }

    private int m_8074910(int i) {
        return i >> 8 & 0xFF;
    }

    private int m_4109444(int i) {
        return i >> 4 & 15;
    }

    final class C_8681366 {
        final C_9475358<C_3327223<String, C_8215692<?>>> f_4370019 = C_3580359.m_5125751(C_3580359.f_5092771.typeName(), C_3580359.m_3300846());
        private final C_4742812<List<C_3327223<String, C_8215692<?>>>> f_4848387 = C_3580359.m_8534045("Palette", C_3580359.m_5294473(this.f_4370019));
        private final List<C_8215692<?>> f_0500925;
        @Nullable
        private BitStorage f_1784820;
        private final IntSet f_9807099;
        private final IntSet f_7532958;
        private final Int2IntMap f_9829770;
        private final int f_4588397;

        public C_8681366(C_2062529<?> c_2062529) {
            if (!Objects.equals(C_0841880.this.m_6724949().m_2073957(C_3580359.f_5092771), this.f_4370019)) {
                throw new IllegalStateException("Block state type is not what was expected.");
            }

            this.f_9807099 = new IntOpenHashSet();
            this.f_7532958 = new IntOpenHashSet();
            this.f_9829770 = new Int2IntOpenHashMap();
            Optional<List<C_3327223<String, C_8215692<?>>>> optional = c_2062529.m_3064709(this.f_4848387);
            this.f_0500925 = optional.<List>map(list -> list.stream().map(C_3327223::m_2074969).collect(Collectors.toList())).orElse(ImmutableList.of());

            for (int i = 0; i < this.f_0500925.size(); i++) {
                C_8215692<?> c_8215692 = this.f_0500925.get(i);
                String string = c_8215692.m_6577351("Name");
                if (C_0841880.f_2372058.containsKey(string)) {
                    boolean bl = Objects.equals(
                        c_8215692.m_4434135("Properties").flatMap(c_8215692x -> c_8215692x.m_4434135("decayable")).flatMap(C_8215692::m_4405949).orElse(""),
                        "false"
                    );
                    this.f_9807099.add(i);
                    this.f_9829770.put(this.m_7869950(string, bl, 7), i);
                    this.f_0500925.set(i, this.m_7556216(c_8215692.m_6161240(), string, bl, 7));
                }

                if (C_0841880.f_5225435.contains(string)) {
                    this.f_7532958.add(i);
                }
            }

            C_8215692<?> c_82156922 = c_2062529.m_9099615(C_3580359.m_4619061());
            if (this.f_9807099.isEmpty() && this.f_7532958.isEmpty()) {
                this.f_1784820 = null;
            } else {
                long[] ls = c_82156922.m_4434135("BlockStates").flatMap(C_8215692::m_0238463).get().toArray();
                int j = Math.max(4, MathHelper.log2DeBruijn(this.f_0500925.size()));
                this.f_1784820 = new BitStorage(j, 4096, ls);
            }

            this.f_4588397 = c_82156922.m_5130177("Y");
        }

        private C_8215692<?> m_7556216(C_8785082<?> c_8785082, String string, boolean bl, int i) {
            C_8215692<?> c_8215692 = new C_8215692<>(c_8785082);
            c_8215692 = c_8215692.m_8354728("persistent", c_8215692.m_7591689(bl ? "true" : "false"));
            c_8215692 = c_8215692.m_8354728("distance", c_8215692.m_7591689(Integer.toString(i)));
            C_8215692<?> c_82156922 = new C_8215692<>(c_8785082);
            c_82156922 = c_82156922.m_8354728("Properties", c_8215692);
            return c_82156922.m_8354728("Name", c_82156922.m_7591689(string));
        }

        private C_2062529<?> m_2842302(C_2062529<?> c_2062529) {
            return this.m_7502354()
                ? c_2062529
                : c_2062529.m_9613191(
                        C_3580359.m_4619061(), c_8215692 -> c_8215692.m_8354728("BlockStates", c_8215692.m_7180596(Arrays.stream(this.f_1784820.getRaw())))
                    )
                    .m_1112527(
                        this.f_4848387,
                        this.f_0500925.stream().map(c_8215692 -> C_3327223.m_4516495(C_3580359.f_5092771.typeName(), c_8215692)).collect(Collectors.toList())
                    );
        }

        public boolean m_7502354() {
            return this.f_1784820 == null;
        }

        public int m_2606893(int i) {
            return this.f_1784820.get(i);
        }

        public boolean m_3748482(int i) {
            return this.f_7532958.contains(i);
        }

        public boolean m_7515671(int i) {
            return this.f_9807099.contains(i);
        }

        private int m_0766642(int i) {
            return this.m_3748482(i)
                ? 0
                : Integer.parseInt(
                    this.f_0500925
                        .get(i)
                        .m_4434135("Properties")
                        .flatMap(c_8215692 -> c_8215692.m_4434135("distance"))
                        .flatMap(C_8215692::m_4405949)
                        .orElse("")
                );
        }

        private void m_2632353(int i, int j, int k) {
            C_8215692<?> c_8215692 = this.f_0500925.get(j);
            String string = c_8215692.m_6577351("Name");
            boolean bl = Objects.equals(
                c_8215692.m_4434135("Properties").flatMap(c_8215692x -> c_8215692x.m_4434135("persistent")).flatMap(C_8215692::m_4405949).orElse(""), "true"
            );
            int l = this.m_7869950(string, bl, k);
            if (!this.f_9829770.containsKey(l)) {
                int m = this.f_0500925.size();
                this.f_9807099.add(m);
                this.f_9829770.put(l, m);
                this.f_0500925.add(this.m_7556216(c_8215692.m_6161240(), string, bl, k));
            }

            int n = this.f_9829770.get(l);
            if (1 << this.f_1784820.m_0819310() <= n) {
                BitStorage bitStorage = new BitStorage(this.f_1784820.m_0819310() + 1, 4096);

                for (int o = 0; o < 4096; o++) {
                    bitStorage.set(o, this.f_1784820.get(o));
                }

                this.f_1784820 = bitStorage;
            }

            this.f_1784820.set(i, n);
        }

        private int m_7869950(String string, boolean bl, int i) {
            return C_0841880.f_2372058.get(string) << 5 | (bl ? 16 : 0) | i;
        }

        int m_1313372() {
            return this.f_4588397;
        }
    }
}

