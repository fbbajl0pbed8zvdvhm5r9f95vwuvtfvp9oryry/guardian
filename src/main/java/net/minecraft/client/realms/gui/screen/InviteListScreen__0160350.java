package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.dto.ServerInvitationValueObject;

@Environment(EnvType.CLIENT)
class InviteListScreen__0160350 extends Thread {
    InviteListScreen__0160350(InviteListScreen var1) {
        this.f_0793476 = var1;
    }

    @Override
    public void run() {
        try {
            Session var1 = InviteListScreen.m_7713860(this.f_0793476).getSession();
            RealmsClient var2 = new RealmsClient(var1.getId(), var1.getUsername(), "13w37b", Minecraft.getInstance().getNetworkProxy());
            var2.executeAcceptInvitation(
                ((ServerInvitationValueObject)InviteListScreen.m_1838684(this.f_0793476).get(InviteListScreen.m_1567155(this.f_0793476))).invitationId
            );
            InviteListScreen.m_4221574(this.f_0793476);
        } catch (RealmsException var3) {
            InviteListScreen.m_0489558(this.f_0793476).getLogger().severe(var3.toString());
        }
    }
}

