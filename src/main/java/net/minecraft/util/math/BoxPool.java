package net.minecraft.util.math;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class BoxPool {
    private final int cleanInterval;
    private final int cleanAmount;
    private final List pool = new ArrayList();
    private int index = 0;
    private int highestIndex = 0;
    private int tick = 0;

    public BoxPool(int var1, int var2) {
        this.cleanInterval = var1;
        this.cleanAmount = var2;
    }

    public Box getOrCreate(double var1, double var3, double var5, double var7, double var9, double var11) {
        Box var13;
        if (this.index >= this.pool.size()) {
            var13 = new Box(var1, var3, var5, var7, var9, var11);
            this.pool.add(var13);
        } else {
            var13 = (Box)this.pool.get(this.index);
            var13.set(var1, var3, var5, var7, var9, var11);
        }

        this.index++;
        return var13;
    }

    public void tick() {
        if (this.index > this.highestIndex) {
            this.highestIndex = this.index;
        }

        if (this.tick++ == this.cleanInterval) {
            int var1 = Math.max(this.highestIndex, this.pool.size() - this.cleanAmount);

            while (this.pool.size() > var1) {
                this.pool.remove(var1);
            }

            this.highestIndex = 0;
            this.tick = 0;
        }

        this.index = 0;
    }

    @Environment(EnvType.CLIENT)
    public void clear() {
        this.index = 0;
        this.pool.clear();
    }

    public int size() {
        return this.pool.size();
    }

    public int getIndex() {
        return this.index;
    }
}

