package net.minecraft.entity.ai.pathing;

import java.util.concurrent.Callable;
import net.minecraft.entity.Entity;

class PathNavigation__0412608 implements Callable {
    PathNavigation__0412608(PathNavigation var1, Entity var2) {
        this.f_0063407 = var1;
        this.f_9297254 = var2;
    }

    public Path call() {
        return this.f_0063407.findPath(this.f_9297254);
    }
}

