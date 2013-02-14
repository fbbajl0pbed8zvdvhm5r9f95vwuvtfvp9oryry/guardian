package net.minecraft.client.realms.gui.screen;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.task.RealmsTask;
import net.minecraft.locale.Language;

@Environment(EnvType.CLIENT)
class ConfigureRealmsServerScreen__ResetWorldTask extends RealmsTask {
    private final long serverId;

    public ConfigureRealmsServerScreen__ResetWorldTask(ConfigureRealmsServerScreen var1, long var2) {
        this.f_5313205 = var1;
        this.serverId = var2;
    }

    @Override
    public void run() {
        RealmsClient var1 = new RealmsClient(this.getMinecraft().session.id);
        String var2 = Language.getInstance().translate("mco.reset.world.resetting.screen.title");
        this.setTitle(var2);

        try {
            var1.setSeed(this.serverId);
            ConfigureRealmsServerScreen.m_6664291(this.f_5313205).openScreen(ConfigureRealmsServerScreen.m_6025644(this.f_5313205));
        } catch (RealmsException var4) {
            this.setMessage(var4.httpResponseContent);
        } catch (IOException var5) {
        }
    }
}

