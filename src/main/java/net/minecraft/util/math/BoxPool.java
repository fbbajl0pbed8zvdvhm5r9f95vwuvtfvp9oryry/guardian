package net.minecraft.util.math;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class BoxPool {
    private final int trimPeriod;
    private final int trimSize;
    private final List<Box> boxes = new ArrayList<>();
    private int sizeThisTick = 0;
    private int activeSize = 0;
    private int ticks = 0;

    public BoxPool(int var1, int var2) {
        this.trimPeriod = var1;
        this.trimSize = var2;
    }

    public Box create(double var1, double var3, double var5, double var7, double var9, double var11) {
        Box var13;
        if (this.sizeThisTick >= this.boxes.size()) {
            var13 = new Box(var1, var3, var5, var7, var9, var11);
            this.boxes.add(var13);
        } else {
            var13 = this.boxes.get(this.sizeThisTick);
            var13.set(var1, var3, var5, var7, var9, var11);
        }

        this.sizeThisTick++;
        return var13;
    }

    public void tick() {
        if (this.sizeThisTick > this.activeSize) {
            this.activeSize = this.sizeThisTick;
        }

        if (this.ticks++ == this.trimPeriod) {
            int var1 = Math.max(this.activeSize, this.boxes.size() - this.trimSize);

            while (this.boxes.size() > var1) {
                this.boxes.remove(var1);
            }

            this.activeSize = 0;
            this.ticks = 0;
        }

        this.sizeThisTick = 0;
    }

    @Environment(EnvType.CLIENT)
    public void clear() {
        this.sizeThisTick = 0;
        this.boxes.clear();
    }

    public int getSize() {
        return this.boxes.size();
    }

    public int getSizeThisTick() {
        return this.sizeThisTick;
    }
}

