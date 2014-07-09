package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
class ConfigureRealmsWorldScreen__C_80269589 extends AbstractRealmsWorldScreen {
    public ConfigureRealmsWorldScreen__C_80269589(ConfigureRealmsWorldScreen var1) {
        super(
            ConfigureRealmsWorldScreen.m_19639863(var1),
            ConfigureRealmsWorldScreen.m_26276632(var1),
            ConfigureRealmsWorldScreen.m_87820280(var1, 2),
            ConfigureRealmsWorldScreen.m_48437947(var1) - 8,
            ConfigureRealmsWorldScreen.m_87820280(var1, 10) - ConfigureRealmsWorldScreen.m_87820280(var1, 2) - 4,
            13
        );
        this.f_55227800 = var1;
    }

    @Override
    protected int getInvitesListSize() {
        return ConfigureRealmsWorldScreen.m_43044077(this.f_55227800).invites.size() + 1;
    }

    @Override
    protected void m_47697949(int var1, boolean var2) {
        if (var1 < ConfigureRealmsWorldScreen.m_43044077(this.f_55227800).invites.size()) {
            ConfigureRealmsWorldScreen.m_60077175(this.f_55227800, var1);
            ConfigureRealmsWorldScreen.m_79119821(this.f_55227800).active = !ConfigureRealmsWorldScreen.m_43044077(this.f_55227800).expired
                && ConfigureRealmsWorldScreen.m_57513666(this.f_55227800) >= 0;
        }
    }

    @Override
    protected boolean m_86217501(int var1) {
        return var1 == ConfigureRealmsWorldScreen.m_57513666(this.f_55227800);
    }

    @Override
    protected int m_04710025() {
        return this.getInvitesListSize() * 12;
    }

    @Override
    protected void m_77718708() {
    }

    @Override
    protected void m_59690536(int var1, int var2, int var3, int var4, Tesselator var5) {
        if (var1 < ConfigureRealmsWorldScreen.m_43044077(this.f_55227800).invites.size()) {
            this.m_42915447(var1, var2, var3, var4, var5);
        }
    }

    private void m_42915447(int var1, int var2, int var3, int var4, Tesselator var5) {
        String var6 = (String)ConfigureRealmsWorldScreen.m_43044077(this.f_55227800).invites.get(var1);
        this.f_55227800.drawString(ConfigureRealmsWorldScreen.m_45565172(this.f_55227800), var6, var2 + 2 + 12, var3 + 1, 16777215);
        Identifier var7 = ClientPlayerEntity.getSkinTextureLocation(var6);
        ClientPlayerEntity.loadSkinTexture(var7, var6);
        ConfigureRealmsWorldScreen.m_32093735(this.f_55227800).getTextureManager().bind(var7);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GuiElement.drawTexture(var2 + 2, var3 + 1, 8.0F, 8.0F, 8, 8, 8, 8, 64.0F, 64.0F);
    }
}

