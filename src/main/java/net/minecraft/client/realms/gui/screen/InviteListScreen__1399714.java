package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;

@Environment(EnvType.CLIENT)
class InviteListScreen__1399714 extends Thread {
    InviteListScreen__1399714(InviteListScreen var1) {
        this.f_5987065 = var1;
    }

    @Override
    public void run() {
        RealmsClient var1 = new RealmsClient(InviteListScreen.m_8509298(this.f_5987065).getSession());

        try {
            InviteListScreen.m_5851640(this.f_5987065, var1.executePendingInvites().invitesList);
        } catch (RealmsException var3) {
            InviteListScreen.m_1697067(this.f_5987065).getLogger().severe(var3.toString());
        }
    }
}

