package net.minecraft;

import com.google.common.base.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
class class_4779 implements Predicate {
    class_4779(GameRenderer var1) {
        this.field_5173 = var1;
    }

    public boolean apply(Entity var1) {
        return var1.collides();
    }
}

