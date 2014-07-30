package net.minecraft.entity.ai.pathing;

import java.util.concurrent.Callable;
import net.minecraft.entity.Entity;

class PathNavigation__93827292 implements Callable {
    PathNavigation__93827292(PathNavigation var1, Entity var2) {
        this.f_09072716 = var1;
        this.f_11752123 = var2;
    }

    public Path call() {
        return this.f_09072716.findPath(this.f_11752123);
    }
}

