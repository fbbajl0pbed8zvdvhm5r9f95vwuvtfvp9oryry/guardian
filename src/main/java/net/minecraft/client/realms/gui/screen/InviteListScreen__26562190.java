package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.dto.ServerInvitationValueObject;

@Environment(EnvType.CLIENT)
class InviteListScreen__26562190 extends Thread {
    InviteListScreen__26562190(InviteListScreen var1, String var2) {
        super(var2);
        this.f_78485814 = var1;
    }

    @Override
    public void run() {
        try {
            Session var1 = InviteListScreen.m_69558330(this.f_78485814).getSession();
            RealmsClient var2 = new RealmsClient(var1.getSessionId(), var1.getUsername(), "13w41b", Minecraft.getInstance().getNetworkProxy());
            var2.executeAcceptInvitation(
                ((ServerInvitationValueObject)InviteListScreen.m_40784752(this.f_78485814).get(InviteListScreen.m_61101991(this.f_78485814))).invitationId
            );
            InviteListScreen.m_73257781(this.f_78485814);
        } catch (RealmsException var3) {
            InviteListScreen.m_92227651().error("Couldn't accept invite", var3);
        }
    }
}

