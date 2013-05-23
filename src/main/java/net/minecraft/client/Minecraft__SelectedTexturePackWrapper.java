package net.minecraft.client;

import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.pack.ResourcePack;
import net.minecraft.client.resource.pack.TexturePack;

@Environment(EnvType.CLIENT)
class Minecraft__SelectedTexturePackWrapper implements ResourcePack {
    final List namespaces;
    final TexturePack texturePack;

    Minecraft__SelectedTexturePackWrapper(Minecraft var1) {
        this.f_78493824 = var1;
        this.namespaces = Arrays.asList("minecraft");
        this.texturePack = this.f_78493824.texturePacks.getSelected();
    }

    @Override
    public InputStream getResource(Identifier var1) {
        return this.texturePack.getResource(var1.getPath());
    }

    @Override
    public boolean hasResource(Identifier var1) {
        return this.texturePack.hasResource(var1.getPath(), false);
    }

    @Override
    public List getNamespaces() {
        return this.namespaces;
    }
}

