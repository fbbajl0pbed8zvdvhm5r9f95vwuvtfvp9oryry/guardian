package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;

@Environment(EnvType.CLIENT)
class RealmsWorldTemplateScreen__96161026 extends Thread {
    RealmsWorldTemplateScreen__96161026(RealmsWorldTemplateScreen var1) {
        this.templateScreen = var1;
    }

    @Override
    public void run() {
        RealmsClient var1 = new RealmsClient(RealmsWorldTemplateScreen.getScreen(this.templateScreen).getSession());

        try {
            RealmsWorldTemplateScreen.displayTemplates(this.templateScreen, var1.getTemplates().templateList);
        } catch (RealmsException var3) {
            RealmsWorldTemplateScreen.m_00863647(this.templateScreen).getLogger().severe(var3.toString());
        }
    }
}

