package net.minecraft.client.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_275;
import net.minecraft.client.class_293;

@Environment(EnvType.CLIENT)
abstract class AbstractTexture implements class_275 {
    @Override
    public final Object method_686(Object var1) {
        if (!this.method_685(var1)) {
            throw class_293.method_717(this);
        } else {
            return this.method_761(var1);
        }
    }

    protected abstract Object method_761(Object object);
}

