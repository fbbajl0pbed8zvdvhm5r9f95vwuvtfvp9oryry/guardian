package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.dto.ServerInfoValueObject;
import net.minecraft.client.realms.task.RealmsTask;
import net.minecraft.client.resource.language.I18n;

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
        Session var1 = ConfigureRealmsServerScreen.getClientA(this.f_27506200).getSession();
        RealmsClient var2 = new RealmsClient(var1.getSessionId(), var1.getUsername(), "14w11b", Minecraft.getInstance().getNetworkProxy());
        String var3 = I18n.translate("mco.reset.world.resetting.screen.title");
        this.setTitle(var3);

        try {
            if (this.isCancelled()) {
                return;
            }

            if (this.serverInfo != null) {
                var2.setTemplate(this.serverId, this.serverInfo.serverId);
            } else {
                var2.setSeed(this.serverId, this.serverName);
            }

            if (this.isCancelled()) {
                return;
            }

            ConfigureRealmsServerScreen.m_44569987(this.f_27506200).openScreen(ConfigureRealmsServerScreen.m_52025555(this.f_27506200));
        } catch (RealmsException var5) {
            if (this.isCancelled()) {
                return;
            }

            ConfigureRealmsServerScreen.getlogger().error("Couldn't reset world");
            this.setMessage(var5.toString());
        } catch (Exception var6) {
            if (this.isCancelled()) {
                return;
            }

            ConfigureRealmsServerScreen.getlogger().error("Couldn't reset world");
            this.setMessage(var6.toString());
        }
    }
}

