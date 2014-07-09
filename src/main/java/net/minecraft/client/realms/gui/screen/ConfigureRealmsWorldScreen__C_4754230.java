package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
class ConfigureRealmsWorldScreen__C_4754230 extends AbstractRealmsWorldScreen {
    public ConfigureRealmsWorldScreen__C_4754230(ConfigureRealmsWorldScreen var1) {
        super(
            ConfigureRealmsWorldScreen.m_3615517(var1),
            ConfigureRealmsWorldScreen.m_0155165(var1),
            ConfigureRealmsWorldScreen.m_0769538(var1, 2),
            ConfigureRealmsWorldScreen.m_3869792(var1) - 8,
            ConfigureRealmsWorldScreen.m_0769538(var1, 10) - ConfigureRealmsWorldScreen.m_0769538(var1, 2) - 4,
            13
        );
        this.f_4066839 = var1;
    }

    @Override
    protected int getInvitesListSize() {
        return ConfigureRealmsWorldScreen.m_9964867(this.f_4066839).invites.size() + 1;
    }

    @Override
    protected void m_5481345(int var1, boolean var2) {
        if (var1 < ConfigureRealmsWorldScreen.m_9964867(this.f_4066839).invites.size()) {
            ConfigureRealmsWorldScreen.m_1737841(this.f_4066839, var1);
            ConfigureRealmsWorldScreen.m_1355998(this.f_4066839).active = !ConfigureRealmsWorldScreen.m_9964867(this.f_4066839).expired
                && ConfigureRealmsWorldScreen.m_7445159(this.f_4066839) >= 0;
        }
    }

    @Override
    protected boolean m_6236382(int var1) {
        return var1 == ConfigureRealmsWorldScreen.m_7445159(this.f_4066839);
    }

    @Override
    protected int m_3268554() {
        return this.getInvitesListSize() * 12;
    }

    @Override
    protected void m_3721332() {
    }

    @Override
    protected void m_9650849(int var1, int var2, int var3, int var4, Tesselator var5) {
        if (var1 < ConfigureRealmsWorldScreen.m_9964867(this.f_4066839).invites.size()) {
            this.m_5035569(var1, var2, var3, var4, var5);
        }
    }

    private void m_5035569(int var1, int var2, int var3, int var4, Tesselator var5) {
        String var6 = (String)ConfigureRealmsWorldScreen.m_9964867(this.f_4066839).invites.get(var1);
        this.f_4066839.drawString(ConfigureRealmsWorldScreen.m_5847472(this.f_4066839), var6, var2 + 2 + 12, var3 + 1, 16777215);
        Identifier var7 = ClientPlayerEntity.getSkinTextureLocation(var6);
        ClientPlayerEntity.loadSkinTexture(var7, var6);
        ConfigureRealmsWorldScreen.m_2160561(this.f_4066839).getTextureManager().bind(var7);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GuiElement.drawTexture(var2 + 2, var3 + 1, 8.0F, 8.0F, 8, 8, 8, 8, 64.0F, 64.0F);
    }
}

