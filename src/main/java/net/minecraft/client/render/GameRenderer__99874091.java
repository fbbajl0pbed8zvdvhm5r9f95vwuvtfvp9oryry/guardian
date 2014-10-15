package net.minecraft.client.render;

import com.google.common.base.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
class GameRenderer__99874091 implements Predicate {
    GameRenderer__99874091(GameRenderer var1) {
        this.f_78254748 = var1;
    }

    public boolean apply(Entity var1) {
        return var1.hasCollision();
    }
}

