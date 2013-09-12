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
        RealmsClient var3 = new RealmsClient(var2.getId(), var2.getUsername(), "13w37a", Minecraft.getInstance().getNetworkProxy());

        try {
            if (this.serverInfo != null) {
                var3.getWorldByTemplate(this.worldName, this.serverInfo.serverId);
            } else {
                var3.getWorldByTemplate(this.worldName, "-1");
            }

            CreateRealmsServerScreen.m_70663374(this.f_60848643).openScreen(CreateRealmsServerScreen.m_91082921(this.f_60848643));
        } catch (RealmsException var5) {
            CreateRealmsServerScreen.m_18096723(this.f_60848643).getLogger().severe(var5.toString());
            this.setMessage(var5.toString());
        } catch (UnsupportedEncodingException var6) {
            CreateRealmsServerScreen.m_21473231(this.f_60848643).getLogger().warning("Realms: " + var6.getLocalizedMessage());
            this.setMessage(var6.getLocalizedMessage());
        } catch (IOException var7) {
            CreateRealmsServerScreen.m_05633627(this.f_60848643).getLogger().warning("Realms: could not parse response");
            this.setMessage(var7.getLocalizedMessage());
        } catch (Exception var8) {
            this.setMessage(var8.getLocalizedMessage());
        }
    }
}

