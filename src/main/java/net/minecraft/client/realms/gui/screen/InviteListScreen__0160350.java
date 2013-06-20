package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
            RealmsClient var1 = new RealmsClient(InviteListScreen.m_7713860(this.f_0793476).getSession());
            var1.executeAcceptInvitation(
                ((ServerInvitationValueObject)InviteListScreen.m_1838684(this.f_0793476).get(InviteListScreen.m_1567155(this.f_0793476))).invitationId
            );
            InviteListScreen.m_4221574(this.f_0793476);
        } catch (RealmsException var2) {
            InviteListScreen.m_0489558(this.f_0793476).getLogger().severe(var2.toString());
        }
    }
}

