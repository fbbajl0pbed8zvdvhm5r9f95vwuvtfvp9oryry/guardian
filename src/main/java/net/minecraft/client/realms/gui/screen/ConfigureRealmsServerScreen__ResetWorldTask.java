package net.minecraft.client.realms.gui.screen;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.dto.ServerInfoValueObject;
import net.minecraft.client.realms.task.RealmsTask;
import net.minecraft.locale.Language;

@Environment(EnvType.CLIENT)
class ConfigureRealmsServerScreen__ResetWorldTask extends RealmsTask {
    private final long serverId;
    private final String serverName;
    private final ServerInfoValueObject serverInfo;

    public ConfigureRealmsServerScreen__ResetWorldTask(ConfigureRealmsServerScreen var1, long var2, String var4, ServerInfoValueObject var5) {
        this.f_27506200 = var1;
        this.serverId = var2;
        this.serverName = var4;
        this.serverInfo = var5;
    }

    @Override
    public void run() {
        RealmsClient var1 = new RealmsClient(this.getMinecraft().getSession());
        String var2 = Language.getInstance().translate("mco.reset.world.resetting.screen.title");
        this.setTitle(var2);

        try {
            if (this.serverInfo != null) {
                var1.setTemplate(this.serverId, this.serverInfo.serverId);
            } else {
                var1.setSeed(this.serverId, this.serverName);
            }

            ConfigureRealmsServerScreen.m_44569987(this.f_27506200).openScreen(ConfigureRealmsServerScreen.m_52025555(this.f_27506200));
        } catch (RealmsException var4) {
            this.setMessage(var4.error);
        } catch (IOException var5) {
        }
    }
}

