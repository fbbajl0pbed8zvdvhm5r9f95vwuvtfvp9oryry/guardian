package net.minecraft.client.realms.gui.screen;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.dto.ServerInfoValueObject;
import net.minecraft.client.realms.task.RealmsTask;
import net.minecraft.locale.Language;

@Environment(EnvType.CLIENT)
class CreateRealmsServerScreen__CreateWorldTask extends RealmsTask {
    private final String worldName;
    private final String motd;
    private final String location;
    private final ServerInfoValueObject serverInfo;

    public CreateRealmsServerScreen__CreateWorldTask(CreateRealmsServerScreen var1, String var2, String var3, String var4, ServerInfoValueObject var5) {
        this.f_8854603 = var1;
        this.worldName = var2;
        this.motd = var3;
        this.location = var4;
        this.serverInfo = var5;
    }

    @Override
    public void run() {
        String var1 = Language.getInstance().translate("mco.create.world.wait");
        this.setTitle(var1);
        RealmsClient var2 = new RealmsClient(CreateRealmsServerScreen.m_0307712(this.f_8854603).getSession());

        try {
            if (this.serverInfo != null) {
                var2.getWorldByTemplate(this.worldName, this.motd, this.location, this.serverInfo.serverId);
            } else {
                var2.getWorldByTemplate(this.worldName, this.motd, this.location, "-1");
            }

            CreateRealmsServerScreen.m_2678188(this.f_8854603).openScreen(CreateRealmsServerScreen.m_0034303(this.f_8854603));
        } catch (RealmsException var4) {
            this.setMessage(var4.error);
        } catch (UnsupportedEncodingException var5) {
        } catch (IOException var6) {
        } catch (Exception var7) {
            this.setMessage("Failed");
        }
    }
}

