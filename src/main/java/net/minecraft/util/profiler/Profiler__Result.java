package net.minecraft.util.profiler;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public final class Profiler__Result implements Comparable<Profiler__Result> {
    public double percentageOfParent;
    public double percentageOfTotal;
    public String location;

    public Profiler__Result(String var1, double var2, double var4) {
        this.location = var1;
        this.percentageOfParent = var2;
        this.percentageOfTotal = var4;
    }

    public int compareTo(Profiler__Result var1) {
        if (var1.percentageOfParent < this.percentageOfParent) {
            return -1;
        } else {
            return var1.percentageOfParent > this.percentageOfParent ? 1 : var1.location.compareTo(this.location);
        }
    }

    @Environment(EnvType.CLIENT)
    public int getColor() {
        return (this.location.hashCode() & 11184810) + 4473924;
    }
}

