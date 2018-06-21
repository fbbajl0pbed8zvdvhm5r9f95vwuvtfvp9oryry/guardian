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

public class C_58716260 extends C_78351241 {
    private static final Direction[] f_61371284 = Direction.values();
    private static final Object2IntMap<String> f_58603942 = Utils.make(new Object2IntOpenHashMap<>(), object2IntOpenHashMap -> {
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

    public C_58716260(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    protected C_43273078 m_01806794() {
        C_50967849<?> c_50967849 = this.m_72622138().m_12844247(C_17592268.f_90491188);
        C_82644596<?> c_82644596 = c_50967849.m_75424284("Level");
        C_82644596<?> c_826445962 = c_82644596.m_45374451().m_75424284("Sections");
        C_50967849<?> c_509678492 = c_826445962.m_45374451();
        if (!(c_509678492 instanceof C_49663353.C_24725443)) {
            throw new IllegalStateException("Expecting sections to be a list.");
        }

        C_50967849<?> c_509678493 = ((C_49663353.C_24725443)c_509678492).m_71077336();
        C_82644596<?> c_826445963 = C_17592268.m_80820022(c_509678493);
        return this.m_72574737(
            "Leaves fix",
            c_50967849,
            c_32811432 -> c_32811432.m_93288156(
                c_82644596,
                c_32811432x -> {
                    int[] is = new int[]{0};
                    C_32811432<?> c_328114322 = c_32811432x.m_93288156(
                        c_826445962,
                        c_32811432xx -> {
                            Int2ObjectMap<C_58716260.C_40039418> int2ObjectMap = new Int2ObjectOpenHashMap<>(
                                c_32811432xx.m_67383198(c_826445963)
                                    .stream()
                                    .map(c_32811432xxx -> new C_58716260.C_40039418(c_32811432xxx))
                                    .collect(Collectors.toMap(C_58716260.C_40039418::m_97763238, c_40039418 -> (C_58716260.C_40039418)c_40039418))
                            );
                            if (int2ObjectMap.values().stream().allMatch(C_58716260.C_40039418::m_29935102)) {
                                return c_32811432xx;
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
                                            is[0] |= Direction8.m_85978486(l == 0, l == 15, m == 0, m == 15);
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

                                    for (Direction direction : f_61371284) {
                                        int s = p + direction.getOffsetX();
                                        int t = q + direction.getOffsetY();
                                        int u = r + direction.getOffsetZ();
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

                            return c_32811432xx.m_93288156(
                                c_826445963,
                                c_32811432xxx -> int2ObjectMap.get(c_32811432xxx.m_13619890(C_17592268.m_72489512()).m_62446335("Y")).m_66477046(c_32811432xxx)
                            );
                        }
                    );
                    if (is[0] != 0) {
                        c_328114322 = c_328114322.m_21880976(
                            C_17592268.m_72489512(),
                            c_22499196 -> {
                                C_22499196<?> c_224991962 = c_22499196.m_01189493("UpgradeData");
                                return c_22499196.m_19569765(
                                    "UpgradeData", c_224991962.m_19569765("Sides", c_22499196.m_39078229((byte)(c_224991962.m_47825650("Sides") | is[0])))
                                );
                            }
                        );
                    }

                    return c_328114322;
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

    final class C_40039418 {
        final C_50967849<C_16692459<String, C_22499196<?>>> f_25981227 = C_17592268.m_65684056(C_17592268.f_38658452.m_39296074(), C_17592268.m_30097819());
        private final C_82644596<List<C_16692459<String, C_22499196<?>>>> f_43326219 = C_17592268.m_30143339("Palette", C_17592268.m_88160853(this.f_25981227));
        private final List<C_22499196<?>> f_93010345;
        @Nullable
        private BitStorage f_86976295;
        private final IntSet f_30784814;
        private final IntSet f_71118067;
        private final Int2IntMap f_85958670;
        private final int f_60905291;

        public C_40039418(C_32811432<?> c_32811432) {
            if (!Objects.equals(C_58716260.this.m_72622138().m_12844247(C_17592268.f_38658452), this.f_25981227)) {
                throw new IllegalStateException("Block state type is not what was expected.");
            }

            this.f_30784814 = new IntOpenHashSet();
            this.f_71118067 = new IntOpenHashSet();
            this.f_85958670 = new Int2IntOpenHashMap();
            Optional<List<C_16692459<String, C_22499196<?>>>> optional = c_32811432.m_76937684(this.f_43326219);
            this.f_93010345 = optional.<List>map(list -> list.stream().map(C_16692459::m_43755248).collect(Collectors.toList())).orElse(ImmutableList.of());

            for (int i = 0; i < this.f_93010345.size(); i++) {
                C_22499196<?> c_22499196 = this.f_93010345.get(i);
                String string = c_22499196.m_54032749("Name");
                if (C_58716260.f_58603942.containsKey(string)) {
                    boolean bl = Objects.equals(
                        c_22499196.m_58132698("Properties")
                            .flatMap(c_22499196x -> c_22499196x.m_58132698("decayable"))
                            .flatMap(C_22499196::m_14072185)
                            .orElse(""),
                        "false"
                    );
                    this.f_30784814.add(i);
                    this.f_85958670.put(this.m_49361547(string, bl, 7), i);
                    this.f_93010345.set(i, this.m_53106970(c_22499196.m_46858893(), string, bl, 7));
                }

                if (C_58716260.f_43323574.contains(string)) {
                    this.f_71118067.add(i);
                }
            }

            C_22499196<?> c_224991962 = c_32811432.m_13619890(C_17592268.m_72489512());
            if (this.f_30784814.isEmpty() && this.f_71118067.isEmpty()) {
                this.f_86976295 = null;
            } else {
                long[] ls = c_224991962.m_58132698("BlockStates").flatMap(C_22499196::m_14192073).get().toArray();
                int j = Math.max(4, MathHelper.log2DeBruijn(this.f_93010345.size()));
                this.f_86976295 = new BitStorage(j, 4096, ls);
            }

            this.f_60905291 = c_224991962.m_62446335("Y");
        }

        private C_22499196<?> m_53106970(C_30519644<?> c_30519644, String string, boolean bl, int i) {
            C_22499196<?> c_22499196 = new C_22499196<>(c_30519644);
            c_22499196 = c_22499196.m_19569765("persistent", c_22499196.m_87124683(bl ? "true" : "false"));
            c_22499196 = c_22499196.m_19569765("distance", c_22499196.m_87124683(Integer.toString(i)));
            C_22499196<?> c_224991962 = new C_22499196<>(c_30519644);
            c_224991962 = c_224991962.m_19569765("Properties", c_22499196);
            return c_224991962.m_19569765("Name", c_224991962.m_87124683(string));
        }

        private C_32811432<?> m_66477046(C_32811432<?> c_32811432) {
            return this.m_29935102()
                ? c_32811432
                : c_32811432.m_21880976(
                        C_17592268.m_72489512(),
                        c_22499196 -> c_22499196.m_19569765("BlockStates", c_22499196.m_43115848(Arrays.stream(this.f_86976295.getRaw())))
                    )
                    .m_57521111(
                        this.f_43326219,
                        this.f_93010345
                            .stream()
                            .map(c_22499196 -> C_16692459.m_80240729(C_17592268.f_38658452.m_39296074(), c_22499196))
                            .collect(Collectors.toList())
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
                    this.f_93010345
                        .get(i)
                        .m_58132698("Properties")
                        .flatMap(c_22499196 -> c_22499196.m_58132698("distance"))
                        .flatMap(C_22499196::m_14072185)
                        .orElse("")
                );
        }

        private void m_56606686(int i, int j, int k) {
            C_22499196<?> c_22499196 = this.f_93010345.get(j);
            String string = c_22499196.m_54032749("Name");
            boolean bl = Objects.equals(
                c_22499196.m_58132698("Properties").flatMap(c_22499196x -> c_22499196x.m_58132698("persistent")).flatMap(C_22499196::m_14072185).orElse(""),
                "true"
            );
            int l = this.m_49361547(string, bl, k);
            if (!this.f_85958670.containsKey(l)) {
                int m = this.f_93010345.size();
                this.f_30784814.add(m);
                this.f_85958670.put(l, m);
                this.f_93010345.add(this.m_53106970(c_22499196.m_46858893(), string, bl, k));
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

