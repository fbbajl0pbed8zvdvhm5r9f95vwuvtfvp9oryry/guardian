package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.List.ListType;
import com.mojang.datafixers.util.Pair;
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
import net.minecraft.datafixer.TypeReferences;
import net.minecraft.util.BitStorage;

public class C_0841880 extends DataFix {
    private static final int[][] f_4590730 = new int[][]{{-1, 0, 0}, {1, 0, 0}, {0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}};
    private static final Object2IntMap<String> f_2372058 = DataFixUtils.make(new Object2IntOpenHashMap<>(), object2IntOpenHashMap -> {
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

    public C_0841880(Schema schema, boolean bl) {
        super(schema, bl);
    }

    @Override
    protected TypeRewriteRule makeRule() {
        Type<?> type = this.getInputSchema().getType(TypeReferences.CHUNK);
        OpticFinder<?> opticFinder = type.findField("Level");
        OpticFinder<?> opticFinder2 = opticFinder.type().findField("Sections");
        Type<?> type2 = opticFinder2.type();
        if (!(type2 instanceof ListType)) {
            throw new IllegalStateException("Expecting sections to be a list.");
        }

        Type<?> type3 = ((ListType)type2).getElement();
        OpticFinder<?> opticFinder3 = DSL.typeFinder(type3);
        return this.fixTypeEverywhereTyped(
            "Leaves fix",
            type,
            typed -> typed.updateTyped(
                opticFinder,
                typedx -> {
                    int[] is = new int[]{0};
                    Typed<?> typed2 = typedx.updateTyped(
                        opticFinder2,
                        typedxx -> {
                            Int2ObjectMap<C_0841880.C_8681366> int2ObjectMap = new Int2ObjectOpenHashMap<>(
                                typedxx.getAllTyped(opticFinder3)
                                    .stream()
                                    .map(typedxxx -> new C_0841880.C_8681366(typedxxx, this.getInputSchema()))
                                    .collect(Collectors.toMap(C_0841880.C_0626363::m_6321563, c_8681366 -> (C_0841880.C_8681366)c_8681366))
                            );
                            if (int2ObjectMap.values().stream().allMatch(C_0841880.C_0626363::m_0797500)) {
                                return typedxx;
                            }

                            List<IntSet> list = Lists.newArrayList();

                            for (int i = 0; i < 7; i++) {
                                list.add(new IntOpenHashSet());
                            }

                            for (C_0841880.C_8681366 c_8681366 : int2ObjectMap.values()) {
                                if (!c_8681366.m_0797500()) {
                                    for (int j = 0; j < 4096; j++) {
                                        int k = c_8681366.m_2094978(j);
                                        if (c_8681366.m_3748482(k)) {
                                            list.get(0).add(c_8681366.m_6321563() << 12 | j);
                                        } else if (c_8681366.m_7515671(k)) {
                                            int l = this.m_5628739(j);
                                            int m = this.m_4109444(j);
                                            is[0] |= m_9013537(l == 0, l == 15, m == 0, m == 15);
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

                                    for (int[] js : f_4590730) {
                                        int s = p + js[0];
                                        int t = q + js[1];
                                        int u = r + js[2];
                                        if (s >= 0 && s <= 15 && u >= 0 && u <= 15 && t >= 0 && t <= 255) {
                                            C_0841880.C_8681366 c_86813662 = int2ObjectMap.get(t >> 4);
                                            if (c_86813662 != null && !c_86813662.m_0797500()) {
                                                int v = m_2369680(s, t & 15, u);
                                                int w = c_86813662.m_2094978(v);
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

                            return typedxx.updateTyped(
                                opticFinder3, typedxxx -> int2ObjectMap.get(typedxxx.get(DSL.remainderFinder()).getInt("Y")).m_8744972(typedxxx)
                            );
                        }
                    );
                    if (is[0] != 0) {
                        typed2 = typed2.update(DSL.remainderFinder(), dynamic -> {
                            Dynamic<?> dynamic2 = DataFixUtils.orElse(dynamic.get("UpgradeData"), dynamic.emptyMap());
                            return dynamic.set("UpgradeData", dynamic2.set("Sides", dynamic.createByte((byte)(dynamic2.getByte("Sides") | is[0]))));
                        });
                    }

                    return typed2;
                }
            )
        );
    }

    public static int m_2369680(int i, int j, int k) {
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

    public static int m_9013537(boolean bl, boolean bl2, boolean bl3, boolean bl4) {
        int i = 0;
        if (bl3) {
            if (bl2) {
                i |= 2;
            } else if (bl) {
                i |= 128;
            } else {
                i |= 1;
            }
        } else if (bl4) {
            if (bl) {
                i |= 32;
            } else if (bl2) {
                i |= 8;
            } else {
                i |= 16;
            }
        } else if (bl2) {
            i |= 4;
        } else if (bl) {
            i |= 64;
        }

        return i;
    }

    public abstract static class C_0626363 {
        final Type<Pair<String, Dynamic<?>>> f_5702359 = DSL.named(TypeReferences.BLOCK_STATE.typeName(), DSL.remainderType());
        protected final OpticFinder<List<Pair<String, Dynamic<?>>>> f_2565106 = DSL.fieldFinder("Palette", DSL.list(this.f_5702359));
        protected final List<Dynamic<?>> f_7668342;
        protected final int f_5013202;
        @Nullable
        protected BitStorage f_4292371;

        public C_0626363(Typed<?> typed, Schema schema) {
            if (!Objects.equals(schema.getType(TypeReferences.BLOCK_STATE), this.f_5702359)) {
                throw new IllegalStateException("Block state type is not what was expected.");
            }

            Optional<List<Pair<String, Dynamic<?>>>> optional = typed.getOptional(this.f_2565106);
            this.f_7668342 = optional.<List>map(list -> list.stream().map(Pair::getSecond).collect(Collectors.toList())).orElse(ImmutableList.of());
            Dynamic<?> dynamic = typed.get(DSL.remainderFinder());
            this.f_5013202 = dynamic.getInt("Y");
            this.m_5304890(dynamic);
        }

        protected void m_5304890(Dynamic<?> dynamic) {
            if (this.m_0324872()) {
                this.f_4292371 = null;
            } else {
                long[] ls = dynamic.get("BlockStates").flatMap(Dynamic::getLongStream).get().toArray();
                int i = Math.max(4, DataFixUtils.ceillog2(this.f_7668342.size()));
                this.f_4292371 = new BitStorage(i, 4096, ls);
            }
        }

        public Typed<?> m_8744972(Typed<?> typed) {
            return this.m_0797500()
                ? typed
                : typed.update(DSL.remainderFinder(), dynamic -> dynamic.set("BlockStates", dynamic.createLongList(Arrays.stream(this.f_4292371.getRaw()))))
                    .set(
                        this.f_2565106,
                        this.f_7668342.stream().map(dynamic -> Pair.of(TypeReferences.BLOCK_STATE.typeName(), dynamic)).collect(Collectors.toList())
                    );
        }

        public boolean m_0797500() {
            return this.f_4292371 == null;
        }

        public int m_2094978(int i) {
            return this.f_4292371.get(i);
        }

        protected int m_1573588(String string, boolean bl, int i) {
            return C_0841880.f_2372058.get(string) << 5 | (bl ? 16 : 0) | i;
        }

        int m_6321563() {
            return this.f_5013202;
        }

        protected abstract boolean m_0324872();
    }

    public static final class C_8681366 extends C_0841880.C_0626363 {
        @Nullable
        private IntSet f_9807099;
        @Nullable
        private IntSet f_7532958;
        @Nullable
        private Int2IntMap f_9829770;

        public C_8681366(Typed<?> typed, Schema schema) {
            super(typed, schema);
        }

        @Override
        protected boolean m_0324872() {
            this.f_9807099 = new IntOpenHashSet();
            this.f_7532958 = new IntOpenHashSet();
            this.f_9829770 = new Int2IntOpenHashMap();

            for (int i = 0; i < this.f_7668342.size(); i++) {
                Dynamic<?> dynamic = this.f_7668342.get(i);
                String string = dynamic.getString("Name");
                if (C_0841880.f_2372058.containsKey(string)) {
                    boolean bl = Objects.equals(
                        dynamic.get("Properties").flatMap(dynamicx -> dynamicx.get("decayable")).flatMap(Dynamic::getStringValue).orElse(""), "false"
                    );
                    this.f_9807099.add(i);
                    this.f_9829770.put(this.m_1573588(string, bl, 7), i);
                    this.f_7668342.set(i, this.m_7556216(dynamic, string, bl, 7));
                }

                if (C_0841880.f_5225435.contains(string)) {
                    this.f_7532958.add(i);
                }
            }

            return this.f_9807099.isEmpty() && this.f_7532958.isEmpty();
        }

        private Dynamic<?> m_7556216(Dynamic<?> dynamic, String string, boolean bl, int i) {
            Dynamic<?> dynamic2 = dynamic.emptyMap();
            dynamic2 = dynamic2.set("persistent", dynamic2.createString(bl ? "true" : "false"));
            dynamic2 = dynamic2.set("distance", dynamic2.createString(Integer.toString(i)));
            Dynamic<?> dynamic3 = dynamic.emptyMap();
            dynamic3 = dynamic3.set("Properties", dynamic2);
            return dynamic3.set("Name", dynamic3.createString(string));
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
                    this.f_7668342.get(i).get("Properties").flatMap(dynamic -> dynamic.get("distance")).flatMap(Dynamic::getStringValue).orElse("")
                );
        }

        private void m_2632353(int i, int j, int k) {
            Dynamic<?> dynamic = this.f_7668342.get(j);
            String string = dynamic.getString("Name");
            boolean bl = Objects.equals(
                dynamic.get("Properties").flatMap(dynamicx -> dynamicx.get("persistent")).flatMap(Dynamic::getStringValue).orElse(""), "true"
            );
            int l = this.m_1573588(string, bl, k);
            if (!this.f_9829770.containsKey(l)) {
                int m = this.f_7668342.size();
                this.f_9807099.add(m);
                this.f_9829770.put(l, m);
                this.f_7668342.add(this.m_7556216(dynamic, string, bl, k));
            }

            int n = this.f_9829770.get(l);
            if (1 << this.f_4292371.m_0819310() <= n) {
                BitStorage bitStorage = new BitStorage(this.f_4292371.m_0819310() + 1, 4096);

                for (int o = 0; o < 4096; o++) {
                    bitStorage.set(o, this.f_4292371.get(o));
                }

                this.f_4292371 = bitStorage;
            }

            this.f_4292371.set(i, n);
        }
    }
}

