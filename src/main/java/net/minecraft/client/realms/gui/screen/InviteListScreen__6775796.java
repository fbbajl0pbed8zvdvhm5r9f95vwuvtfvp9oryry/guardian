package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.dto.ServerInvitationValueObject;

@Environment(EnvType.CLIENT)
class InviteListScreen__6775796 extends Thread {
    InviteListScreen__6775796(InviteListScreen var1) {
        this.f_3626451 = var1;
    }

    @Override
    public void run() {
        try {
            RealmsClient var1 = new RealmsClient(InviteListScreen.m_3240291(this.f_3626451).getSession());
            var1.executeInviteRejection(
                ((ServerInvitationValueObject)InviteListScreen.m_1838684(this.f_3626451).get(InviteListScreen.m_1567155(this.f_3626451))).invitationId
            );
            InviteListScreen.m_4221574(this.f_3626451);
        } catch (RealmsException var2) {
            InviteListScreen.m_3954508(this.f_3626451).getLogger().severe(var2.toString());
        }
    }
}

