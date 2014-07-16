package net.minecraft.client.render.world;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import java.util.BitSet;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class OcclusionData {
    private final BitSet data = new BitSet(Direction.values().length * Direction.values().length);
    private Table facings = HashBasedTable.create();

    public void add(Set var1) {
        for (Direction var3 : var1) {
            for (Direction var5 : var1) {
                this.facings.put(var3, var5, true);
                this.facings.put(var5, var3, true);
            }
        }
    }

    public void fill(boolean var1) {
        if (!var1) {
            this.facings.clear();
        } else {
            for (Direction var5 : Direction.values()) {
                for (Direction var9 : Direction.values()) {
                    this.facings.put(var5, var9, true);
                }
            }
        }
    }

    public boolean isVisible(Direction var1, Direction var2) {
        return this.facings.get(var1, var2) == Boolean.TRUE;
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
                    boolean var10 = this.isVisible(var14, var9);
                    var1.append(' ').append((char)(var10 ? 'Y' : 'n'));
                }
            }

            var1.append('\n');
        }

        return var1.toString();
    }
}

