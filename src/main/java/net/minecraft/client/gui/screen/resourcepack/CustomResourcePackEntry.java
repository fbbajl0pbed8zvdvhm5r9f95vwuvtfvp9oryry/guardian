package net.minecraft.client.gui.screen.resourcepack;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ResourcePacksScreen;
import net.minecraft.client.resource.pack.ResourcePacks__Entry;

@Environment(EnvType.CLIENT)
public class CustomResourcePackEntry extends ResourcePackEntry {
    private final ResourcePacks__Entry pack;

    public CustomResourcePackEntry(ResourcePacksScreen var1, ResourcePacks__Entry var2) {
        super(var1);
        this.pack = var2;
    }

    @Override
    protected void bindIcon() {
        this.pack.bindIconTexture(this.minecraft.getTextureManager());
    }

    @Override
    protected String getDescription() {
        return this.pack.getDescription();
    }

    @Override
    protected String getName() {
        return this.pack.getName();
    }

    public ResourcePacks__Entry getPack() {
        return this.pack;
    }
}

