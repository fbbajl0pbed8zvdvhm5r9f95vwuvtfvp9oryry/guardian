package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.List;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.stream.LongStream;
import net.minecraft.util.Mth;

public class BitStorageAlignFix extends DataFix {
    private static final int BIT_TO_LONG_SHIFT = 6;
    private static final int SECTION_WIDTH = 16;
    private static final int SECTION_HEIGHT = 16;
    private static final int SECTION_SIZE = 4096;
    private static final int HEIGHTMAP_BITS = 9;
    private static final int HEIGHTMAP_SIZE = 256;

    public BitStorageAlignFix(Schema schema) {
        super(schema, false);
    }

    protected TypeRewriteRule makeRule() {
        Type<?> type = this.getInputSchema().getType(References.CHUNK);
        Type<?> type2 = type.findFieldType("Level");
        OpticFinder<?> opticFinder = DSL.fieldFinder("Level", type2);
        OpticFinder<?> opticFinder2 = opticFinder.type().findField("Sections");
        Type<?> type3 = ((List.ListType)opticFinder2.type()).getElement();
        OpticFinder<?> opticFinder3 = DSL.typeFinder(type3);
        Type<Pair<String, Dynamic<?>>> type4 = DSL.named(References.BLOCK_STATE.typeName(), DSL.remainderType());
        OpticFinder<java.util.List<Pair<String, Dynamic<?>>>> opticFinder4 = DSL.fieldFinder("Palette", DSL.list(type4));
        return this.fixTypeEverywhereTyped("BitStorageAlignFix", type, this.getOutputSchema().getType(References.CHUNK), (typed) -> {
            return typed.updateTyped(opticFinder, (typedx) -> {
                return this.updateHeightmaps(updateSections(opticFinder2, opticFinder3, opticFinder4, typedx));
            });
        });
    }

    private Typed<?> updateHeightmaps(Typed<?> typed) {
        return typed.update(DSL.remainderFinder(), (dynamic) -> {
            return dynamic.update("Heightmaps", (dynamic2) -> {
                return dynamic2.updateMapValues((pair) -> {
                    return pair.mapSecond((dynamic2) -> {
                        return updateBitStorage(dynamic, dynamic2, 256, 9);
                    });
                });
            });
        });
    }

    private static Typed<?> updateSections(OpticFinder<?> opticFinder, OpticFinder<?> opticFinder2, OpticFinder<java.util.List<Pair<String, Dynamic<?>>>> opticFinder3, Typed<?> typed) {
        return typed.updateTyped(opticFinder, (typedx) -> {
            return typedx.updateTyped(opticFinder2, (typed) -> {
                int i = (Integer)typed.getOptional(opticFinder3).map((list) -> {
                    return Math.max(4, DataFixUtils.ceillog2(list.size()));
                }).orElse(0);
                return i != 0 && !Mth.isPowerOfTwo(i) ? typed.update(DSL.remainderFinder(), (dynamic) -> {
                    return dynamic.update("BlockStates", (dynamic2) -> {
                        return updateBitStorage(dynamic, dynamic2, 4096, i);
                    });
                }) : typed;
            });
        });
    }

    private static Dynamic<?> updateBitStorage(Dynamic<?> dynamic, Dynamic<?> dynamic2, int i, int j) {
        long[] ls = dynamic2.asLongStream().toArray();
        long[] ms = addPadding(i, j, ls);
        return dynamic.createLongList(LongStream.of(ms));
    }

    public static long[] addPadding(int i, int j, long[] ls) {
        int k = ls.length;
        if (k == 0) {
            return ls;
        } else {
            long l = (1L << j) - 1L;
            int m = 64 / j;
            int n = (i + m - 1) / m;
            long[] ms = new long[n];
            int o = 0;
            int p = 0;
            long q = 0L;
            int r = 0;
            long s = ls[0];
            long t = k > 1 ? ls[1] : 0L;

            for(int u = 0; u < i; ++u) {
                int v = u * j;
                int w = v >> 6;
                int x = (u + 1) * j - 1 >> 6;
                int y = v ^ w << 6;
                if (w != r) {
                    s = t;
                    t = w + 1 < k ? ls[w + 1] : 0L;
                    r = w;
                }

                long bb;
                int cb;
                if (w == x) {
                    bb = s >>> y & l;
                } else {
                    cb = 64 - y;
                    bb = (s >>> y | t << cb) & l;
                }

                cb = p + j;
                if (cb >= 64) {
                    ms[o++] = q;
                    q = bb;
                    p = j;
                } else {
                    q |= bb << p;
                    p = cb;
                }
            }

            if (q != 0L) {
                ms[o] = q;
            }

            return ms;
        }
    }
}

