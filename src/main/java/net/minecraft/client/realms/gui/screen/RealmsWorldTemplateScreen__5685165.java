package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;

@Environment(EnvType.CLIENT)
class RealmsWorldTemplateScreen__5685165 extends Thread {
    RealmsWorldTemplateScreen__5685165(RealmsWorldTemplateScreen var1) {
        this.templateScreen = var1;
    }

    @Override
    public void run() {
        RealmsClient var1 = new RealmsClient(RealmsWorldTemplateScreen.getScreen(this.templateScreen).getSession());

        try {
            RealmsWorldTemplateScreen.displayTemplates(this.templateScreen, var1.getTemplates().templateList);
        } catch (RealmsException var3) {
            RealmsWorldTemplateScreen.m_3337070(this.templateScreen).getLogger().severe(var3.toString());
        }
    }
}

