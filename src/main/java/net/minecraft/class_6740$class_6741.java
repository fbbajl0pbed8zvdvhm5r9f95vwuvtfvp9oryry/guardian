package net.minecraft;

import com.mojang.serialization.Dynamic;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.datafixer.fix.ChunkHeightAndBiomeFix;

public final class class_6740$class_6741 {
    private static final long field_35448 = 4L;
    private final List<? extends Dynamic<?>> field_35449;
    private final long[] field_35450;
    private final int field_35451;
    private final long field_35452;
    private final int field_35453;

    public class_6740$class_6741(List<? extends Dynamic<?>> list, long[] ls) {
        this.field_35449 = list;
        this.field_35450 = ls;
        this.field_35451 = Math.max(4, ChunkHeightAndBiomeFix.ceilLog2(list.size()));
        this.field_35452 = (1L << this.field_35451) - 1L;
        this.field_35453 = (char)(64 / this.field_35451);
    }

    @Nullable
    public Dynamic<?> method_39265(int i, int j, int k) {
        int l = this.field_35449.size();
        if (l < 1) {
            return null;
        } else if (l == 1) {
            return (Dynamic<?>)this.field_35449.get(0);
        } else {
            int m = this.method_39267(i, j, k);
            int n = m / this.field_35453;
            if (n >= 0 && n < this.field_35450.length) {
                long o = this.field_35450[n];
                int p = (m - n * this.field_35453) * this.field_35451;
                int q = (int)(o >> p & this.field_35452);
                return (Dynamic<?>)(q >= 0 && q < l ? this.field_35449.get(q) : null);
            } else {
                return null;
            }
        }
    }

    private int method_39267(int i, int j, int k) {
        return (j << 4 | k) << 4 | i;
    }

    public List<? extends Dynamic<?>> method_39264() {
        return this.field_35449;
    }

    public long[] method_39266() {
        return this.field_35450;
    }
}

