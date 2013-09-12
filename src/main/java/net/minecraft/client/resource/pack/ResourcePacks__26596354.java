package net.minecraft.client.resource.pack;

import java.io.File;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
class ResourcePacks__26596354 implements ServerResourcePack {
    ResourcePacks__26596354(ResourcePacks var1) {
        this.loader = var1;
    }

    @Override
    public void apply(File var1) {
        if (ResourcePacks.isSet(this.loader)) {
            ResourcePacks.setIsSet(this.loader, false);
            ResourcePacks.setResourcePack(this.loader, new ZippedResourcePack(var1));
            Minecraft.getInstance().onApplyServerResourcePack();
        }
    }
}

