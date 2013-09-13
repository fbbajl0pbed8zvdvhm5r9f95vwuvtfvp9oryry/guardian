package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;

@Environment(EnvType.CLIENT)
class RealmsWorldTemplateScreen__96161026 extends Thread {
    RealmsWorldTemplateScreen__96161026(RealmsWorldTemplateScreen var1) {
        this.templateScreen = var1;
    }

    @Override
    public void run() {
        Session var1 = RealmsWorldTemplateScreen.getScreen(this.templateScreen).getSession();
        RealmsClient var2 = new RealmsClient(var1.getId(), var1.getUsername(), "13w37b", Minecraft.getInstance().getNetworkProxy());

        try {
            RealmsWorldTemplateScreen.displayTemplates(this.templateScreen, var2.getTemplates().templateList);
        } catch (RealmsException var4) {
            RealmsWorldTemplateScreen.m_00863647(this.templateScreen).getLogger().severe(var4.toString());
        }
    }
}

