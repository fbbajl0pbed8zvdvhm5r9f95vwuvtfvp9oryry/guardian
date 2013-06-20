package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;

@Environment(EnvType.CLIENT)
class InviteListScreen__31456499 extends Thread {
    InviteListScreen__31456499(InviteListScreen var1) {
        this.f_03002415 = var1;
    }

    @Override
    public void run() {
        RealmsClient var1 = new RealmsClient(InviteListScreen.m_87220839(this.f_03002415).getSession());

        try {
            InviteListScreen.m_91106029(this.f_03002415, var1.executePendingInvites().invitesList);
        } catch (RealmsException var3) {
            InviteListScreen.m_14491962(this.f_03002415).getLogger().severe(var3.toString());
        }
    }
}

