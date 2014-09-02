package net.minecraft;

import com.google.common.base.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.ReloadableResourceManagerImpl;
import net.minecraft.resource.ResourcePack;

@Environment(EnvType.CLIENT)
class class_4839 implements Function {
    class_4839(ReloadableResourceManagerImpl var1) {
        this.field_6634 = var1;
    }

    public String apply(ResourcePack var1) {
        return var1.getName();
    }
}

