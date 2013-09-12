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
    InviteListScreen__26562190(InviteListScreen var1) {
        this.f_78485814 = var1;
    }

    @Override
    public void run() {
        try {
            Session var1 = InviteListScreen.m_23962655(this.f_78485814).getSession();
            RealmsClient var2 = new RealmsClient(var1.getId(), var1.getUsername(), "13w37a", Minecraft.getInstance().getNetworkProxy());
            var2.executeAcceptInvitation(
                ((ServerInvitationValueObject)InviteListScreen.m_40784752(this.f_78485814).get(InviteListScreen.m_61101991(this.f_78485814))).invitationId
            );
            InviteListScreen.m_73257781(this.f_78485814);
        } catch (RealmsException var3) {
            InviteListScreen.m_09268789(this.f_78485814).getLogger().severe(var3.toString());
        }
    }
}

