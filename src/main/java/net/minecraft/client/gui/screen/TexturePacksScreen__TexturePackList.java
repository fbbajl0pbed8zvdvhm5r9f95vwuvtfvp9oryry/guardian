package net.minecraft.client.gui.screen;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.pack.TexturePack;
import net.minecraft.locale.I18n;
import net.minecraft.text.Formatting;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
class TexturePacksScreen__TexturePackList extends ListWidget {
    public TexturePacksScreen__TexturePackList(TexturePacksScreen var1) {
        super(TexturePacksScreen.m_1844425(var1), var1.width, var1.height, 32, var1.height - 55 + 4, 36);
        this.f_4093489 = var1;
    }

    @Override
    protected int size() {
        return TexturePacksScreen.m_1780997(this.f_4093489).texturePacks.getAvailable().size();
    }

    @Override
    protected void entryClicked(int var1, boolean var2) {
        List var3 = TexturePacksScreen.m_8557662(this.f_4093489).texturePacks.getAvailable();

        try {
            TexturePack var4 = (TexturePack)var3.get(var1);
            TexturePacksScreen.m_3967972(this.f_4093489).texturePacks.select(var4);
            TexturePacksScreen.m_9269183(this.f_4093489).getTextureManager().reload(var4);
            TexturePacksScreen.m_7234846(this.f_4093489).worldRenderer.reload();
        } catch (Exception var6) {
            TexturePack var5 = (TexturePack)var3.get(0);
            TexturePacksScreen.m_4853714(this.f_4093489).texturePacks.select(var5);
            TexturePacksScreen.m_8447206(this.f_4093489).getTextureManager().reload(var5);
            TexturePacksScreen.m_0545067(this.f_4093489).worldRenderer.reload();
            TexturePacksScreen.m_3181914(this.f_4093489).worldRenderer.reload();
        }
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        List var2 = TexturePacksScreen.m_9551970(this.f_4093489).texturePacks.getAvailable();
        return TexturePacksScreen.m_0207630(this.f_4093489).texturePacks.getSelected() == var2.get(var1);
    }

    @Override
    protected int getHeight() {
        return this.size() * 36;
    }

    @Override
    protected void renderBackground() {
        this.f_4093489.renderBackground();
    }

    @Override
    protected void renderEntry(int var1, int var2, int var3, int var4, Tesselator var5) {
        TexturePack var6 = (TexturePack)TexturePacksScreen.m_2363505(this.f_4093489).texturePacks.getAvailable().get(var1);
        var6.bindIcon(TexturePacksScreen.m_0617012(this.f_4093489).getTextureManager());
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        var5.begin();
        var5.color(16777215);
        var5.vertex(var2, var3 + var4, 0.0, 0.0, 1.0);
        var5.vertex(var2 + 32, var3 + var4, 0.0, 1.0, 1.0);
        var5.vertex(var2 + 32, var3, 0.0, 1.0, 0.0);
        var5.vertex(var2, var3, 0.0, 0.0, 0.0);
        var5.end();
        String var7 = var6.getName();
        if (!var6.isCompatible()) {
            var7 = Formatting.DARK_RED + I18n.translate("texturePack.incompatible") + " - " + var7;
        }

        if (var7.length() > 32) {
            var7 = var7.substring(0, 32).trim() + "...";
        }

        this.f_4093489.drawString(TexturePacksScreen.m_6058509(this.f_4093489), var7, var2 + 32 + 2, var3 + 1, 16777215);
        this.f_4093489.drawString(TexturePacksScreen.m_2878364(this.f_4093489), var6.getDescriptionLine1(), var2 + 32 + 2, var3 + 12, 8421504);
        this.f_4093489.drawString(TexturePacksScreen.m_6124896(this.f_4093489), var6.getDescriptionLine2(), var2 + 32 + 2, var3 + 12 + 10, 8421504);
    }
}

