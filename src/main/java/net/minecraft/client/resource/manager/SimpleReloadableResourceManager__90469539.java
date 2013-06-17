package net.minecraft.client.resource.manager;

import com.google.common.base.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.pack.ResourcePack;

@Environment(EnvType.CLIENT)
class SimpleReloadableResourceManager__90469539 implements Function {
    SimpleReloadableResourceManager__90469539(SimpleReloadableResourceManager var1) {
        this.manager = var1;
    }

    public String apply(ResourcePack var1) {
        return var1.getName();
    }
}

