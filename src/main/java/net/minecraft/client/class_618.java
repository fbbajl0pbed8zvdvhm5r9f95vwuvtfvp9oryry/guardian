package net.minecraft.client;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ResourcePackScreen;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.texture.ITexturePack;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class class_618 extends ListWidget {
    public class_618(ResourcePackScreen var1) {
        super(ResourcePackScreen.method_1694(var1), var1.width, var1.height, 32, var1.height - 55 + 4, 36);
        this.field_2252 = var1;
    }

    @Override
    protected int getEntryCount() {
        return ResourcePackScreen.method_1695(this.field_2252).texturePackManager.method_1688().size();
    }

    @Override
    protected void method_1057(int var1, boolean var2) {
        List var3 = ResourcePackScreen.method_1696(this.field_2252).texturePackManager.method_1688();

        try {
            ResourcePackScreen.method_1697(this.field_2252).texturePackManager.setCurrentPack((ITexturePack)var3.get(var1));
            ResourcePackScreen.method_1698(this.field_2252).textureManager.updateAnaglyph3D();
        } catch (Exception var5) {
            ResourcePackScreen.method_1699(this.field_2252).texturePackManager.setCurrentPack((ITexturePack)var3.get(0));
            ResourcePackScreen.method_1700(this.field_2252).textureManager.updateAnaglyph3D();
        }
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        List var2 = ResourcePackScreen.method_1701(this.field_2252).texturePackManager.method_1688();
        return ResourcePackScreen.method_1702(this.field_2252).texturePackManager.getCurrentTexturePack() == var2.get(var1);
    }

    @Override
    protected int getMaxPosition() {
        return this.getEntryCount() * 36;
    }

    @Override
    protected void renderBackground() {
        this.field_2252.renderBackground();
    }

    @Override
    protected void method_1055(int var1, int var2, int var3, int var4, Tessellator var5) {
        ITexturePack var6 = (ITexturePack)ResourcePackScreen.method_1703(this.field_2252).texturePackManager.method_1688().get(var1);
        var6.bindIcon(ResourcePackScreen.method_1704(this.field_2252).textureManager);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        var5.begin();
        var5.color(16777215);
        var5.vertex(var2, var3 + var4, 0.0, 0.0, 1.0);
        var5.vertex(var2 + 32, var3 + var4, 0.0, 1.0, 1.0);
        var5.vertex(var2 + 32, var3, 0.0, 1.0, 0.0);
        var5.vertex(var2, var3, 0.0, 0.0, 0.0);
        var5.end();
        this.field_2252.drawWithShadow(ResourcePackScreen.method_1705(this.field_2252), var6.getName(), var2 + 32 + 2, var3 + 1, 16777215);
        this.field_2252.drawWithShadow(ResourcePackScreen.method_1706(this.field_2252), var6.getDescription(), var2 + 32 + 2, var3 + 12, 8421504);
        this.field_2252.drawWithShadow(ResourcePackScreen.method_1707(this.field_2252), var6.method_1675(), var2 + 32 + 2, var3 + 12 + 10, 8421504);
    }
}

