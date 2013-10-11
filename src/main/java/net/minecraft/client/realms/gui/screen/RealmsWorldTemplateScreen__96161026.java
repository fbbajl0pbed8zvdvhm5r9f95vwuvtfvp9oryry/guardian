package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;

@Environment(EnvType.CLIENT)
class RealmsWorldTemplateScreen__96161026 extends Thread {
    RealmsWorldTemplateScreen__96161026(RealmsWorldTemplateScreen var1, String var2) {
        super(var2);
        this.templateScreen = var1;
    }

    @Override
    public void run() {
        Session var1 = RealmsWorldTemplateScreen.getScreen(this.templateScreen).getSession();
        RealmsClient var2 = new RealmsClient(var1.getSessionId(), var1.getUsername(), "13w41b", Minecraft.getInstance().getNetworkProxy());

        try {
            RealmsWorldTemplateScreen.displayTemplates(this.templateScreen, var2.getTemplates().templateList);
        } catch (RealmsException var4) {
            RealmsWorldTemplateScreen.getLogger().error("Couldn't fetch templates", var4);
        }
    }
}

