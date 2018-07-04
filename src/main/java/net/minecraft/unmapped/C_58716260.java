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

public class C_58716260 extends DataFix {
    private static final int[][] f_61371284 = new int[][]{{-1, 0, 0}, {1, 0, 0}, {0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}};
    private static final Object2IntMap<String> f_58603942 = DataFixUtils.make(new Object2IntOpenHashMap<>(), object2IntOpenHashMap -> {
        object2IntOpenHashMap.put("minecraft:acacia_leaves", 0);
        object2IntOpenHashMap.put("minecraft:birch_leaves", 1);
        object2IntOpenHashMap.put("minecraft:dark_oak_leaves", 2);
        object2IntOpenHashMap.put("minecraft:jungle_leaves", 3);
        object2IntOpenHashMap.put("minecraft:oak_leaves", 4);
        object2IntOpenHashMap.put("minecraft:spruce_leaves", 5);
    });
    private static final Set<String> f_43323574 = ImmutableSet.of(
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

    public C_58716260(Schema schema, boolean bl) {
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
                            Int2ObjectMap<C_58716260.C_40039418> int2ObjectMap = new Int2ObjectOpenHashMap<>(
                                typedxx.getAllTyped(opticFinder3)
                                    .stream()
                                    .map(typedxxx -> new C_58716260.C_40039418(typedxxx))
                                    .collect(Collectors.toMap(C_58716260.C_40039418::m_97763238, c_40039418 -> (C_58716260.C_40039418)c_40039418))
                            );
                            if (int2ObjectMap.values().stream().allMatch(C_58716260.C_40039418::m_29935102)) {
                                return typedxx;
                            }

                            List<IntSet> list = Lists.newArrayList();

                            for (int i = 0; i < 7; i++) {
                                list.add(new IntOpenHashSet());
                            }

                            for (C_58716260.C_40039418 c_40039418 : int2ObjectMap.values()) {
                                if (!c_40039418.m_29935102()) {
                                    for (int j = 0; j < 4096; j++) {
                                        int k = c_40039418.m_26934108(j);
                                        if (c_40039418.m_70008437(k)) {
                                            list.get(0).add(c_40039418.m_97763238() << 12 | j);
                                        } else if (c_40039418.m_98712729(k)) {
                                            int l = this.m_66532574(j);
                                            int m = this.m_27757608(j);
                                            is[0] |= m_67548080(l == 0, l == 15, m == 0, m == 15);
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
                                    int p = this.m_66532574(o);
                                    int q = this.m_45598545(o);
                                    int r = this.m_27757608(o);

                                    for (int[] js : f_61371284) {
                                        int s = p + js[0];
                                        int t = q + js[1];
                                        int u = r + js[2];
                                        if (s >= 0 && s <= 15 && u >= 0 && u <= 15 && t >= 0 && t <= 255) {
                                            C_58716260.C_40039418 c_400394182 = int2ObjectMap.get(t >> 4);
                                            if (c_400394182 != null && !c_400394182.m_29935102()) {
                                                int v = m_44380991(s, t & 15, u);
                                                int w = c_400394182.m_26934108(v);
                                                if (c_400394182.m_98712729(w)) {
                                                    int x = c_400394182.m_96664789(w);
                                                    if (x > n) {
                                                        c_400394182.m_56606686(v, w, n);
                                                        intSet2.add(m_44380991(s, t, u));
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            return typedxx.updateTyped(
                                opticFinder3, typedxxx -> int2ObjectMap.get(typedxxx.get(DSL.remainderFinder()).getInt("Y")).m_66477046(typedxxx)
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

    private static int m_44380991(int i, int j, int k) {
        return j << 8 | k << 4 | i;
    }

    private int m_66532574(int i) {
        return i & 15;
    }

    private int m_45598545(int i) {
        return i >> 8 & 0xFF;
    }

    private int m_27757608(int i) {
        return i >> 4 & 15;
    }

    public static int m_67548080(boolean bl, boolean bl2, boolean bl3, boolean bl4) {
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

    final class C_40039418 {
        final Type<Pair<String, Dynamic<?>>> f_25981227 = DSL.named(TypeReferences.BLOCK_STATE.typeName(), DSL.remainderType());
        private final OpticFinder<List<Pair<String, Dynamic<?>>>> f_43326219 = DSL.fieldFinder("Palette", DSL.list(this.f_25981227));
        private final List<Dynamic<?>> f_93010345;
        @Nullable
        private BitStorage f_86976295;
        private final IntSet f_30784814;
        private final IntSet f_71118067;
        private final Int2IntMap f_85958670;
        private final int f_60905291;

        public C_40039418(Typed<?> typed) {
            if (!Objects.equals(C_58716260.this.getInputSchema().getType(TypeReferences.BLOCK_STATE), this.f_25981227)) {
                throw new IllegalStateException("Block state type is not what was expected.");
            }

            this.f_30784814 = new IntOpenHashSet();
            this.f_71118067 = new IntOpenHashSet();
            this.f_85958670 = new Int2IntOpenHashMap();
            Optional<List<Pair<String, Dynamic<?>>>> optional = typed.getOptional(this.f_43326219);
            this.f_93010345 = optional.<List>map(list -> list.stream().map(Pair::getSecond).collect(Collectors.toList())).orElse(ImmutableList.of());

            for (int i = 0; i < this.f_93010345.size(); i++) {
                Dynamic<?> dynamic = this.f_93010345.get(i);
                String string = dynamic.getString("Name");
                if (C_58716260.f_58603942.containsKey(string)) {
                    boolean bl = Objects.equals(
                        dynamic.get("Properties").flatMap(dynamicx -> dynamicx.get("decayable")).flatMap(Dynamic::getStringValue).orElse(""), "false"
                    );
                    this.f_30784814.add(i);
                    this.f_85958670.put(this.m_49361547(string, bl, 7), i);
                    this.f_93010345.set(i, this.m_53106970(dynamic, string, bl, 7));
                }

                if (C_58716260.f_43323574.contains(string)) {
                    this.f_71118067.add(i);
                }
            }

            Dynamic<?> dynamic2 = typed.get(DSL.remainderFinder());
            if (this.f_30784814.isEmpty() && this.f_71118067.isEmpty()) {
                this.f_86976295 = null;
            } else {
                long[] ls = dynamic2.get("BlockStates").flatMap(Dynamic::getLongStream).get().toArray();
                int j = Math.max(4, DataFixUtils.ceillog2(this.f_93010345.size()));
                this.f_86976295 = new BitStorage(j, 4096, ls);
            }

            this.f_60905291 = dynamic2.getInt("Y");
        }

        private Dynamic<?> m_53106970(Dynamic<?> dynamic, String string, boolean bl, int i) {
            Dynamic<?> dynamic2 = dynamic.emptyMap();
            dynamic2 = dynamic2.set("persistent", dynamic2.createString(bl ? "true" : "false"));
            dynamic2 = dynamic2.set("distance", dynamic2.createString(Integer.toString(i)));
            Dynamic<?> dynamic3 = dynamic.emptyMap();
            dynamic3 = dynamic3.set("Properties", dynamic2);
            return dynamic3.set("Name", dynamic3.createString(string));
        }

        private Typed<?> m_66477046(Typed<?> typed) {
            return this.m_29935102()
                ? typed
                : typed.update(DSL.remainderFinder(), dynamic -> dynamic.set("BlockStates", dynamic.createLongList(Arrays.stream(this.f_86976295.getRaw()))))
                    .set(
                        this.f_43326219,
                        this.f_93010345.stream().map(dynamic -> Pair.of(TypeReferences.BLOCK_STATE.typeName(), dynamic)).collect(Collectors.toList())
                    );
        }

        public boolean m_29935102() {
            return this.f_86976295 == null;
        }

        public int m_26934108(int i) {
            return this.f_86976295.get(i);
        }

        public boolean m_70008437(int i) {
            return this.f_71118067.contains(i);
        }

        public boolean m_98712729(int i) {
            return this.f_30784814.contains(i);
        }

        private int m_96664789(int i) {
            return this.m_70008437(i)
                ? 0
                : Integer.parseInt(
                    this.f_93010345.get(i).get("Properties").flatMap(dynamic -> dynamic.get("distance")).flatMap(Dynamic::getStringValue).orElse("")
                );
        }

        private void m_56606686(int i, int j, int k) {
            Dynamic<?> dynamic = this.f_93010345.get(j);
            String string = dynamic.getString("Name");
            boolean bl = Objects.equals(
                dynamic.get("Properties").flatMap(dynamicx -> dynamicx.get("persistent")).flatMap(Dynamic::getStringValue).orElse(""), "true"
            );
            int l = this.m_49361547(string, bl, k);
            if (!this.f_85958670.containsKey(l)) {
                int m = this.f_93010345.size();
                this.f_30784814.add(m);
                this.f_85958670.put(l, m);
                this.f_93010345.add(this.m_53106970(dynamic, string, bl, k));
            }

            int n = this.f_85958670.get(l);
            if (1 << this.f_86976295.m_97778781() <= n) {
                BitStorage bitStorage = new BitStorage(this.f_86976295.m_97778781() + 1, 4096);

                for (int o = 0; o < 4096; o++) {
                    bitStorage.set(o, this.f_86976295.get(o));
                }

                this.f_86976295 = bitStorage;
            }

            this.f_86976295.set(i, n);
        }

        private int m_49361547(String string, boolean bl, int i) {
            return C_58716260.f_58603942.get(string) << 5 | (bl ? 16 : 0) | i;
        }

        int m_97763238() {
            return this.f_60905291;
        }
    }
}

