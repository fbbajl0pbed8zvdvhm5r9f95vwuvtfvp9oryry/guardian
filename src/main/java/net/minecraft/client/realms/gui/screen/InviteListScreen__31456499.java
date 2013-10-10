package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;

@Environment(EnvType.CLIENT)
class InviteListScreen__31456499 extends Thread {
    InviteListScreen__31456499(InviteListScreen var1, String var2) {
        super(var2);
        this.f_03002415 = var1;
    }

    @Override
    public void run() {
        Session var1 = InviteListScreen.m_87220839(this.f_03002415).getSession();
        RealmsClient var2 = new RealmsClient(var1.getSessionId(), var1.getUsername(), "13w41a", Minecraft.getInstance().getNetworkProxy());

        try {
            InviteListScreen.m_91106029(this.f_03002415, var2.executePendingInvites().invitesList);
        } catch (RealmsException var4) {
            InviteListScreen.m_92227651().error("Couldn't list invites", var4);
        }
    }
}

