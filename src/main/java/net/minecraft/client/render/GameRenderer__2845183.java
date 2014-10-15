package net.minecraft.client.render;

import com.google.common.base.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
class GameRenderer__2845183 implements Predicate {
    GameRenderer__2845183(GameRenderer var1) {
        this.f_1366526 = var1;
    }

    public boolean apply(Entity var1) {
        return var1.hasCollision();
    }
}

