package net.minecraft.world.phys.shapes;

import com.google.common.math.IntMath;
import it.unimi.dsi.fastutil.doubles.DoubleList;

public final class DiscreteCubeMerger implements IndexMerger {
    private final CubePointRange result;
    private final int firstSize;
    private final int secondSize;
    private final int gcd;

    DiscreteCubeMerger(int aa, int bb) {
        this.result = new CubePointRange((int)Shapes.lcm(aa, bb));
        this.firstSize = aa;
        this.secondSize = bb;
        this.gcd = IntMath.gcd(aa, bb);
    }

    @Override
    public boolean forMergedIndexes(IndexMerger.IndexConsumer consumer) {
        int i = this.firstSize / this.gcd;
        int j = this.secondSize / this.gcd;

        for (int k = 0; k <= this.result.size(); k++) {
            if (!consumer.merge(k / j, k / i, k)) {
                return false;
            }
        }

        return true;
    }

    @Override
    public DoubleList getList() {
        return this.result;
    }
}

