package net.minecraft.client.realms.gui.screen;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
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
class CreateRealmsServerScreen__CreateWorldTask extends RealmsTask {
    private final String worldName;
    private final ServerInfoValueObject serverInfo;

    public CreateRealmsServerScreen__CreateWorldTask(CreateRealmsServerScreen var1, String var2, ServerInfoValueObject var3) {
        this.f_60848643 = var1;
        this.worldName = var2;
        this.serverInfo = var3;
    }

    @Override
    public void run() {
        String var1 = I18n.translate("mco.create.world.wait");
        this.setTitle(var1);
        Session var2 = CreateRealmsServerScreen.m_14083552(this.f_60848643).getSession();
        RealmsClient var3 = new RealmsClient(var2.getSessionId(), var2.getUsername(), "13w41a", Minecraft.getInstance().getNetworkProxy());

        try {
            if (this.serverInfo != null) {
                var3.getWorldByTemplate(this.worldName, this.serverInfo.serverId);
            } else {
                var3.getWorldByTemplate(this.worldName, "-1");
            }

            CreateRealmsServerScreen.m_70663374(this.f_60848643).openScreen(CreateRealmsServerScreen.m_91082921(this.f_60848643));
        } catch (RealmsException var5) {
            CreateRealmsServerScreen.getLogger().error("Couldn't create world", var5);
            this.setMessage(var5.toString());
        } catch (UnsupportedEncodingException var6) {
            CreateRealmsServerScreen.getLogger().error("Couldn't create world", var6);
            this.setMessage(var6.getLocalizedMessage());
        } catch (IOException var7) {
            CreateRealmsServerScreen.getLogger().error("Could not parse response creating world", var7);
            this.setMessage(var7.getLocalizedMessage());
        } catch (Exception var8) {
            CreateRealmsServerScreen.getLogger().error("Could not create world", var8);
            this.setMessage(var8.getLocalizedMessage());
        }
    }
}

