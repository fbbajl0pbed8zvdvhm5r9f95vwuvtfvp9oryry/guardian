package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.dto.ServerInvitationValueObject;

@Environment(EnvType.CLIENT)
class InviteListScreen__84367341 extends Thread {
    InviteListScreen__84367341(InviteListScreen var1, String var2) {
        super(var2);
        this.f_62065423 = var1;
    }

    @Override
    public void run() {
        try {
            Session var1 = InviteListScreen.m_96233241(this.f_62065423).getSession();
            RealmsClient var2 = new RealmsClient(var1.getSessionId(), var1.getUsername(), "13w41a", Minecraft.getInstance().getNetworkProxy());
            var2.executeInviteRejection(
                ((ServerInvitationValueObject)InviteListScreen.m_40784752(this.f_62065423).get(InviteListScreen.m_61101991(this.f_62065423))).invitationId
            );
            InviteListScreen.m_73257781(this.f_62065423);
        } catch (RealmsException var3) {
            InviteListScreen.m_92227651().error("Couldn't reject invite", var3);
        }
    }
}

