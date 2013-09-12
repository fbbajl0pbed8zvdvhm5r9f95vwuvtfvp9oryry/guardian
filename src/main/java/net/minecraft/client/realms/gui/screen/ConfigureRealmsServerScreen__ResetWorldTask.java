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
        this.f_5313205 = var1;
        this.serverId = var2;
        this.serverName = var4;
        this.serverInfo = var5;
    }

    @Override
    public void run() {
        Session var1 = ConfigureRealmsServerScreen.getClientA(this.f_5313205).getSession();
        RealmsClient var2 = new RealmsClient(var1.getId(), var1.getUsername(), "13w37a", Minecraft.getInstance().getNetworkProxy());
        String var3 = I18n.translate("mco.reset.world.resetting.screen.title");
        this.setTitle(var3);

        try {
            if (this.serverInfo != null) {
                var2.setTemplate(this.serverId, this.serverInfo.serverId);
            } else {
                var2.setSeed(this.serverId, this.serverName);
            }

            ConfigureRealmsServerScreen.m_6664291(this.f_5313205).openScreen(ConfigureRealmsServerScreen.m_6025644(this.f_5313205));
        } catch (RealmsException var5) {
            ConfigureRealmsServerScreen.m_8390817(this.f_5313205).getLogger().severe(var5.toString());
            this.setMessage(var5.toString());
        } catch (Exception var6) {
            ConfigureRealmsServerScreen.m_0381786(this.f_5313205).getLogger().warning("Realms: ");
            this.setMessage(var6.toString());
        }
    }
}

