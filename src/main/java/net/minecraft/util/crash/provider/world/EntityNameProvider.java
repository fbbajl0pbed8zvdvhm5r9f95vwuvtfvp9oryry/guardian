package net.minecraft.util.crash.provider.world;

import java.util.concurrent.Callable;
import net.minecraft.entity.Entity;

class EntityNameProvider implements Callable {
    EntityNameProvider(Entity var1) {
        this.entity = var1;
    }

    public String call() {
        return this.entity.getTranslationKey();
    }
}

