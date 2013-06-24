package net.minecraft.client.realms.gui.screen;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.dto.ServerInfoValueObject;
import net.minecraft.client.realms.task.RealmsTask;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
class CreateRealmsServerScreen__CreateWorldTask extends RealmsTask {
    private final String worldName;
    private final String motd;
    private final String location;
    private final ServerInfoValueObject serverInfo;

    public CreateRealmsServerScreen__CreateWorldTask(CreateRealmsServerScreen var1, String var2, String var3, String var4, ServerInfoValueObject var5) {
        this.f_60848643 = var1;
        this.worldName = var2;
        this.motd = var3;
        this.location = var4;
        this.serverInfo = var5;
    }

    @Override
    public void run() {
        String var1 = I18n.translate("mco.create.world.wait");
        this.setTitle(var1);
        RealmsClient var2 = new RealmsClient(CreateRealmsServerScreen.m_14083552(this.f_60848643).getSession());

        try {
            if (this.serverInfo != null) {
                var2.getWorldByTemplate(this.worldName, this.motd, this.location, this.serverInfo.serverId);
            } else {
                var2.getWorldByTemplate(this.worldName, this.motd, this.location, "-1");
            }

            CreateRealmsServerScreen.m_70663374(this.f_60848643).openScreen(CreateRealmsServerScreen.m_91082921(this.f_60848643));
        } catch (RealmsException var4) {
            CreateRealmsServerScreen.m_18096723(this.f_60848643).getLogger().severe(var4.toString());
            this.setMessage(var4.toString());
        } catch (UnsupportedEncodingException var5) {
            CreateRealmsServerScreen.m_21473231(this.f_60848643).getLogger().warning("Realms: " + var5.getLocalizedMessage());
            this.setMessage(var5.getLocalizedMessage());
        } catch (IOException var6) {
            CreateRealmsServerScreen.m_05633627(this.f_60848643).getLogger().warning("Realms: could not parse response");
            this.setMessage(var6.getLocalizedMessage());
        } catch (Exception var7) {
            this.setMessage(var7.getLocalizedMessage());
        }
    }
}

