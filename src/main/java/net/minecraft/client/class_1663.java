package net.minecraft.client;

import java.io.IOException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ResourcePackScreen;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.resource.ResourcePackLoader;
import net.minecraft.client.resource.ResourcePackMetadata;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.resource.ResourcePack;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class class_1663 extends ListWidget {
    private final ResourcePackLoader field_6643;
    private Identifier field_6644;

    public class_1663(ResourcePackScreen var1, ResourcePackLoader var2) {
        super(ResourcePackScreen.method_5920(var1), var1.width, var1.height, 32, var1.height - 55 + 4, 36);
        this.field_6642 = var1;
        this.field_6643 = var2;
        var2.initResourcePacks();
    }

    @Override
    protected int getEntryCount() {
        return 1 + this.field_6643.getAvailableResourcePacks().size();
    }

    @Override
    protected void method_1057(int var1, boolean var2) {
        List var3 = this.field_6643.getAvailableResourcePacks();

        try {
            if (var1 == 0) {
                throw new RuntimeException("This is so horrible ;D");
            }

            this.field_6643.method_5903((class_1659)var3.get(var1 - 1));
            ResourcePackScreen.method_5921(this.field_6642).reloadResources();
        } catch (Exception var5) {
            this.field_6643.method_5903();
            ResourcePackScreen.method_5922(this.field_6642).reloadResources();
        }

        ResourcePackScreen.method_5923(this.field_6642).options.currentTexturePackName = this.field_6643.method_5906();
        ResourcePackScreen.method_5924(this.field_6642).options.save();
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        List var2 = this.field_6643.getSelectedResourcePacks();
        return var1 == 0 ? var2.isEmpty() : var2.contains(this.field_6643.getAvailableResourcePacks().get(var1 - 1));
    }

    @Override
    protected int getMaxPosition() {
        return this.getEntryCount() * 36;
    }

    @Override
    protected void renderBackground() {
        this.field_6642.renderBackground();
    }

    @Override
    protected void method_1055(int var1, int var2, int var3, int var4, Tessellator var5) {
        TextureManager var6 = ResourcePackScreen.method_5925(this.field_6642).getTextureManager();
        if (var1 == 0) {
            try {
                ResourcePack var12 = this.field_6643.defaultResourcePack;
                ResourcePackMetadata var13 = (ResourcePackMetadata)var12.parseMetadata(this.field_6643.metadataSerializer, "pack");
                if (this.field_6644 == null) {
                    this.field_6644 = var6.registerDynamicTexture("texturepackicon", new NativeImageBackedTexture(var12.getIcon()));
                }

                var6.bindTexture(this.field_6644);
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                var5.begin();
                var5.color(16777215);
                var5.vertex(var2, var3 + var4, 0.0, 0.0, 1.0);
                var5.vertex(var2 + 32, var3 + var4, 0.0, 1.0, 1.0);
                var5.vertex(var2 + 32, var3, 0.0, 1.0, 0.0);
                var5.vertex(var2, var3, 0.0, 0.0, 0.0);
                var5.end();
                this.field_6642.drawWithShadow(ResourcePackScreen.method_5926(this.field_6642), "Default", var2 + 32 + 2, var3 + 1, 16777215);
                this.field_6642.drawWithShadow(ResourcePackScreen.method_5927(this.field_6642), var13.method_5976(), var2 + 32 + 2, var3 + 12 + 10, 8421504);
            } catch (IOException var11) {
            }
        } else {
            class_1659 var7 = (class_1659)this.field_6643.getAvailableResourcePacks().get(var1 - 1);
            var7.method_5911(var6);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            var5.begin();
            var5.color(16777215);
            var5.vertex(var2, var3 + var4, 0.0, 0.0, 1.0);
            var5.vertex(var2 + 32, var3 + var4, 0.0, 1.0, 1.0);
            var5.vertex(var2 + 32, var3, 0.0, 1.0, 0.0);
            var5.vertex(var2, var3, 0.0, 0.0, 0.0);
            var5.end();
            String var8 = var7.method_5914();
            if (var8.length() > 32) {
                var8 = var8.substring(0, 32).trim() + "...";
            }

            this.field_6642.drawWithShadow(ResourcePackScreen.method_5928(this.field_6642), var8, var2 + 32 + 2, var3 + 1, 16777215);
            List var9 = ResourcePackScreen.method_5929(this.field_6642).wrapLines(var7.method_5915(), 183);

            for (int var10 = 0; var10 < 2 && var10 < var9.size(); var10++) {
                this.field_6642
                    .drawWithShadow(ResourcePackScreen.method_5930(this.field_6642), (String)var9.get(var10), var2 + 32 + 2, var3 + 12 + 10 * var10, 8421504);
            }
        }
    }
}

