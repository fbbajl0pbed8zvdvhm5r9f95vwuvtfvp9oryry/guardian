package net.minecraft.client.render.chunk;

import java.util.BitSet;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class ChunkOcclusionData {
    private static final int DIRECTION_COUNT = Direction.values().length;
    private final BitSet visibility = new BitSet(DIRECTION_COUNT * DIRECTION_COUNT);

    public void addOpenEdgeFaces(Set var1) {
        for (Direction var3 : var1) {
            for (Direction var5 : var1) {
                this.setVisibleThrough(var3, var5, true);
            }
        }
    }

    public void setVisibleThrough(Direction var1, Direction var2, boolean var3) {
        this.visibility.set(var1.ordinal() + var2.ordinal() * DIRECTION_COUNT, var3);
        this.visibility.set(var2.ordinal() + var1.ordinal() * DIRECTION_COUNT, var3);
    }

    public void fill(boolean var1) {
        this.visibility.set(0, this.visibility.size(), var1);
    }

    public boolean isVisibleThrough(Direction var1, Direction var2) {
        return this.visibility.get(var1.ordinal() + var2.ordinal() * DIRECTION_COUNT);
    }

    @Override
    public String toString() {
        StringBuilder var1 = new StringBuilder();
        var1.append(' ');

        for (Direction var5 : Direction.values()) {
            var1.append(' ').append(var5.toString().toUpperCase().charAt(0));
        }

        var1.append('\n');

        for (Direction var14 : Direction.values()) {
            var1.append(var14.toString().toUpperCase().charAt(0));

            for (Direction var9 : Direction.values()) {
                if (var14 == var9) {
                    var1.append("  ");
                } else {
                    boolean var10 = this.isVisibleThrough(var14, var9);
                    var1.append(' ').append((char)(var10 ? 'Y' : 'n'));
                }
            }

            var1.append('\n');
        }

        return var1.toString();
    }
}

