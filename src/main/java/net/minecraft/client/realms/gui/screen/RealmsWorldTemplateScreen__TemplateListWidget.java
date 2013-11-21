package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.dto.ServerInfoValueObject;
import net.minecraft.client.render.vertex.Tesselator;

@Environment(EnvType.CLIENT)
class RealmsWorldTemplateScreen__TemplateListWidget extends RealmsListWidget {
    public RealmsWorldTemplateScreen__TemplateListWidget(RealmsWorldTemplateScreen var1) {
        super(RealmsWorldTemplateScreen.method_11024(var1), var1.width, var1.height, 32, var1.height - 64, 36);
        this.realmsWorldTemplateScreen = var1;
    }

    @Override
    protected int getInviteListSize() {
        return RealmsWorldTemplateScreen.method_11025(this.realmsWorldTemplateScreen).size() + 1;
    }

    @Override
    protected void m_63499157(int var1, boolean var2) {
        if (var1 < RealmsWorldTemplateScreen.method_11025(this.realmsWorldTemplateScreen).size()) {
            RealmsWorldTemplateScreen.method_11021(this.realmsWorldTemplateScreen, var1);
            RealmsWorldTemplateScreen.valueObject11(this.realmsWorldTemplateScreen, null);
        }
    }

    @Override
    protected boolean m_09550648(int var1) {
        if (RealmsWorldTemplateScreen.method_11025(this.realmsWorldTemplateScreen).size() == 0) {
            return false;
        }

        if (var1 >= RealmsWorldTemplateScreen.method_11025(this.realmsWorldTemplateScreen).size()) {
            return false;
        }

        if (RealmsWorldTemplateScreen.method_11026(this.realmsWorldTemplateScreen) != null) {
            boolean var2 = RealmsWorldTemplateScreen.method_11026(this.realmsWorldTemplateScreen)
                .serverName
                .equals(((ServerInfoValueObject)RealmsWorldTemplateScreen.method_11025(this.realmsWorldTemplateScreen).get(var1)).serverName);
            if (var2) {
                RealmsWorldTemplateScreen.method_11021(this.realmsWorldTemplateScreen, var1);
            }

            return var2;
        } else {
            return var1 == RealmsWorldTemplateScreen.method_11027(this.realmsWorldTemplateScreen);
        }
    }

    @Override
    protected boolean m_09495885(int var1) {
        return false;
    }

    @Override
    protected int getListSize() {
        return this.getInviteListSize() * 36;
    }

    @Override
    protected void renderBackground() {
        this.realmsWorldTemplateScreen.renderBackground();
    }

    @Override
    protected void m_50169803(int var1, int var2, int var3, int var4, Tesselator var5) {
        if (var1 < RealmsWorldTemplateScreen.method_11025(this.realmsWorldTemplateScreen).size()) {
            this.m_38139772(var1, var2, var3, var4, var5);
        }
    }

    private void m_38139772(int var1, int var2, int var3, int var4, Tesselator var5) {
        ServerInfoValueObject var6 = (ServerInfoValueObject)RealmsWorldTemplateScreen.method_11025(this.realmsWorldTemplateScreen).get(var1);
        this.realmsWorldTemplateScreen
            .drawString(RealmsWorldTemplateScreen.syntheticGetter1(this.realmsWorldTemplateScreen), var6.serverName, var2 + 2, var3 + 1, 16777215);
        this.realmsWorldTemplateScreen
            .drawString(RealmsWorldTemplateScreen.syntheticGetter2(this.realmsWorldTemplateScreen), var6.serverAuthor, var2 + 2, var3 + 12, 7105644);
        this.realmsWorldTemplateScreen
            .drawString(
                RealmsWorldTemplateScreen.syntheticGetter3(this.realmsWorldTemplateScreen),
                var6.serverVersion,
                var2 + 2 + 207 - RealmsWorldTemplateScreen.syntheticGetter4(this.realmsWorldTemplateScreen).getWidth(var6.serverVersion),
                var3 + 1,
                5000268
            );
    }
}

