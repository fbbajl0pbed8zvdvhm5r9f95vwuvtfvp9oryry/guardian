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
                                    .map(typedxxx -> new C_58716260.C_40039418(typedxxx, this.getInputSchema()))
                                    .collect(Collectors.toMap(C_58716260.C_02589617::m_60409978, c_40039418 -> (C_58716260.C_40039418)c_40039418))
                            );
                            if (int2ObjectMap.values().stream().allMatch(C_58716260.C_02589617::m_57300313)) {
                                return typedxx;
                            }

                            List<IntSet> list = Lists.newArrayList();

                            for (int i = 0; i < 7; i++) {
                                list.add(new IntOpenHashSet());
                            }

                            for (C_58716260.C_40039418 c_40039418 : int2ObjectMap.values()) {
                                if (!c_40039418.m_57300313()) {
                                    for (int j = 0; j < 4096; j++) {
                                        int k = c_40039418.m_18027702(j);
                                        if (c_40039418.m_70008437(k)) {
                                            list.get(0).add(c_40039418.m_60409978() << 12 | j);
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
                                            if (c_400394182 != null && !c_400394182.m_57300313()) {
                                                int v = m_44380991(s, t & 15, u);
                                                int w = c_400394182.m_18027702(v);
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
                                opticFinder3, typedxxx -> int2ObjectMap.get(typedxxx.get(DSL.remainderFinder()).getInt("Y")).m_55320165(typedxxx)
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

    public static int m_44380991(int i, int j, int k) {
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

    public abstract static class C_02589617 {
        final Type<Pair<String, Dynamic<?>>> f_12647212 = DSL.named(TypeReferences.BLOCK_STATE.typeName(), DSL.remainderType());
        protected final OpticFinder<List<Pair<String, Dynamic<?>>>> f_48872025 = DSL.fieldFinder("Palette", DSL.list(this.f_12647212));
        protected final List<Dynamic<?>> f_37093738;
        protected final int f_76067675;
        @Nullable
        protected BitStorage f_15018550;

        public C_02589617(Typed<?> typed, Schema schema) {
            if (!Objects.equals(schema.getType(TypeReferences.BLOCK_STATE), this.f_12647212)) {
                throw new IllegalStateException("Block state type is not what was expected.");
            }

            Optional<List<Pair<String, Dynamic<?>>>> optional = typed.getOptional(this.f_48872025);
            this.f_37093738 = optional.<List>map(list -> list.stream().map(Pair::getSecond).collect(Collectors.toList())).orElse(ImmutableList.of());
            Dynamic<?> dynamic = typed.get(DSL.remainderFinder());
            this.f_76067675 = dynamic.getInt("Y");
            this.m_32705239(dynamic);
        }

        protected void m_32705239(Dynamic<?> dynamic) {
            if (this.m_55948705()) {
                this.f_15018550 = null;
            } else {
                long[] ls = dynamic.get("BlockStates").flatMap(Dynamic::getLongStream).get().toArray();
                int i = Math.max(4, DataFixUtils.ceillog2(this.f_37093738.size()));
                this.f_15018550 = new BitStorage(i, 4096, ls);
            }
        }

        public Typed<?> m_55320165(Typed<?> typed) {
            return this.m_57300313()
                ? typed
                : typed.update(DSL.remainderFinder(), dynamic -> dynamic.set("BlockStates", dynamic.createLongList(Arrays.stream(this.f_15018550.getRaw()))))
                    .set(
                        this.f_48872025,
                        this.f_37093738.stream().map(dynamic -> Pair.of(TypeReferences.BLOCK_STATE.typeName(), dynamic)).collect(Collectors.toList())
                    );
        }

        public boolean m_57300313() {
            return this.f_15018550 == null;
        }

        public int m_18027702(int i) {
            return this.f_15018550.get(i);
        }

        protected int m_64610047(String string, boolean bl, int i) {
            return C_58716260.f_58603942.get(string) << 5 | (bl ? 16 : 0) | i;
        }

        int m_60409978() {
            return this.f_76067675;
        }

        protected abstract boolean m_55948705();
    }

    public static final class C_40039418 extends C_58716260.C_02589617 {
        @Nullable
        private IntSet f_30784814;
        @Nullable
        private IntSet f_71118067;
        @Nullable
        private Int2IntMap f_85958670;

        public C_40039418(Typed<?> typed, Schema schema) {
            super(typed, schema);
        }

        @Override
        protected boolean m_55948705() {
            this.f_30784814 = new IntOpenHashSet();
            this.f_71118067 = new IntOpenHashSet();
            this.f_85958670 = new Int2IntOpenHashMap();

            for (int i = 0; i < this.f_37093738.size(); i++) {
                Dynamic<?> dynamic = this.f_37093738.get(i);
                String string = dynamic.getString("Name");
                if (C_58716260.f_58603942.containsKey(string)) {
                    boolean bl = Objects.equals(
                        dynamic.get("Properties").flatMap(dynamicx -> dynamicx.get("decayable")).flatMap(Dynamic::getStringValue).orElse(""), "false"
                    );
                    this.f_30784814.add(i);
                    this.f_85958670.put(this.m_64610047(string, bl, 7), i);
                    this.f_37093738.set(i, this.m_53106970(dynamic, string, bl, 7));
                }

                if (C_58716260.f_43323574.contains(string)) {
                    this.f_71118067.add(i);
                }
            }

            return this.f_30784814.isEmpty() && this.f_71118067.isEmpty();
        }

        private Dynamic<?> m_53106970(Dynamic<?> dynamic, String string, boolean bl, int i) {
            Dynamic<?> dynamic2 = dynamic.emptyMap();
            dynamic2 = dynamic2.set("persistent", dynamic2.createString(bl ? "true" : "false"));
            dynamic2 = dynamic2.set("distance", dynamic2.createString(Integer.toString(i)));
            Dynamic<?> dynamic3 = dynamic.emptyMap();
            dynamic3 = dynamic3.set("Properties", dynamic2);
            return dynamic3.set("Name", dynamic3.createString(string));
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
                    this.f_37093738.get(i).get("Properties").flatMap(dynamic -> dynamic.get("distance")).flatMap(Dynamic::getStringValue).orElse("")
                );
        }

        private void m_56606686(int i, int j, int k) {
            Dynamic<?> dynamic = this.f_37093738.get(j);
            String string = dynamic.getString("Name");
            boolean bl = Objects.equals(
                dynamic.get("Properties").flatMap(dynamicx -> dynamicx.get("persistent")).flatMap(Dynamic::getStringValue).orElse(""), "true"
            );
            int l = this.m_64610047(string, bl, k);
            if (!this.f_85958670.containsKey(l)) {
                int m = this.f_37093738.size();
                this.f_30784814.add(m);
                this.f_85958670.put(l, m);
                this.f_37093738.add(this.m_53106970(dynamic, string, bl, k));
            }

            int n = this.f_85958670.get(l);
            if (1 << this.f_15018550.m_97778781() <= n) {
                BitStorage bitStorage = new BitStorage(this.f_15018550.m_97778781() + 1, 4096);

                for (int o = 0; o < 4096; o++) {
                    bitStorage.set(o, this.f_15018550.get(o));
                }

                this.f_15018550 = bitStorage;
            }

            this.f_15018550.set(i, n);
        }
    }
}

