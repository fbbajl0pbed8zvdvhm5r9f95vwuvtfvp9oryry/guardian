package net.minecraft.client.gui.screen;

import java.io.IOException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.metadata.ResourcePackMetadata;
import net.minecraft.client.resource.pack.ResourcePack;
import net.minecraft.client.resource.pack.ResourcePacks;
import net.minecraft.client.resource.pack.ResourcePacks__Entry;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class ResourcePacksScreen__ResourcePackList extends ListWidget {
    private final ResourcePacks resourcePacks;
    private Identifier iconLocation;

    public ResourcePacksScreen__ResourcePackList(ResourcePacksScreen var1, ResourcePacks var2) {
        super(ResourcePacksScreen.m_37791024(var1), var1.width, var1.height, 32, var1.height - 55 + 4, 36);
        this.f_57127443 = var1;
        this.resourcePacks = var2;
        var2.load();
    }

    @Override
    protected int size() {
        return 1 + this.resourcePacks.getAvailable().size();
    }

    @Override
    protected void entryClicked(int var1, boolean var2) {
        List var3 = this.resourcePacks.getAvailable();

        try {
            if (var1 == 0) {
                throw new RuntimeException("This is so horrible ;D");
            }

            this.resourcePacks.apply((ResourcePacks__Entry)var3.get(var1 - 1));
            ResourcePacksScreen.m_91491537(this.f_57127443).reloadResources();
            ResourcePacksScreen.m_30995151(this.f_57127443).worldRenderer.reload();
        } catch (Exception var5) {
            this.resourcePacks.apply();
            ResourcePacksScreen.m_00660973(this.f_57127443).reloadResources();
            ResourcePacksScreen.m_91799129(this.f_57127443).worldRenderer.reload();
        }

        ResourcePacksScreen.m_59654979(this.f_57127443).options.skin = this.resourcePacks.getTopAppliedName();
        ResourcePacksScreen.m_69878091(this.f_57127443).options.save();
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        List var2 = this.resourcePacks.getApplied();
        return var1 == 0 ? var2.isEmpty() : var2.contains(this.resourcePacks.getAvailable().get(var1 - 1));
    }

    @Override
    protected int getHeight() {
        return this.size() * 36;
    }

    @Override
    protected void renderBackground() {
        this.f_57127443.renderBackground();
    }

    @Override
    protected void renderEntry(int var1, int var2, int var3, int var4, Tesselator var5) {
        TextureManager var6 = ResourcePacksScreen.m_61663022(this.f_57127443).getTextureManager();
        if (var1 == 0) {
            try {
                ResourcePack var12 = this.resourcePacks.defaultPack;
                ResourcePackMetadata var13 = var12.getMetadataSection(this.resourcePacks.metadataSerializers);
                if (this.iconLocation == null) {
                    this.iconLocation = var6.register("texturepackicon", new DynamicTexture(var12.getIcon()));
                }

                var6.bind(this.iconLocation);
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                var5.begin();
                var5.color(16777215);
                var5.vertex(var2, var3 + var4, 0.0, 0.0, 1.0);
                var5.vertex(var2 + 32, var3 + var4, 0.0, 1.0, 1.0);
                var5.vertex(var2 + 32, var3, 0.0, 1.0, 0.0);
                var5.vertex(var2, var3, 0.0, 0.0, 0.0);
                var5.end();
                this.f_57127443.drawString(ResourcePacksScreen.m_58526143(this.f_57127443), "Default", var2 + 32 + 2, var3 + 1, 16777215);
                this.f_57127443.drawString(ResourcePacksScreen.m_24778436(this.f_57127443), var13.getDescription(), var2 + 32 + 2, var3 + 12 + 10, 8421504);
            } catch (IOException var11) {
            }
        } else {
            ResourcePacks__Entry var7 = (ResourcePacks__Entry)this.resourcePacks.getAvailable().get(var1 - 1);
            var7.bindIconTexture(var6);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            var5.begin();
            var5.color(16777215);
            var5.vertex(var2, var3 + var4, 0.0, 0.0, 1.0);
            var5.vertex(var2 + 32, var3 + var4, 0.0, 1.0, 1.0);
            var5.vertex(var2 + 32, var3, 0.0, 1.0, 0.0);
            var5.vertex(var2, var3, 0.0, 0.0, 0.0);
            var5.end();
            String var8 = var7.getName();
            if (var8.length() > 32) {
                var8 = var8.substring(0, 32).trim() + "...";
            }

            this.f_57127443.drawString(ResourcePacksScreen.m_73446466(this.f_57127443), var8, var2 + 32 + 2, var3 + 1, 16777215);
            List var9 = ResourcePacksScreen.m_92816832(this.f_57127443).split(var7.getDescription(), 183);

            for (int var10 = 0; var10 < 2 && var10 < var9.size(); var10++) {
                this.f_57127443
                    .drawString(ResourcePacksScreen.m_86694412(this.f_57127443), (String)var9.get(var10), var2 + 32 + 2, var3 + 12 + 10 * var10, 8421504);
            }
        }
    }
}

