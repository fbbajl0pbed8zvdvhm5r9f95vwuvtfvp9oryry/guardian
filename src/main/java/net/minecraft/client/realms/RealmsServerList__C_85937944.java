package net.minecraft.client.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.unmapped.C_16001007;

@Environment(EnvType.CLIENT)
class RealmsServerList__C_85937944 implements Runnable {
    private RealmsServerList__C_85937944(RealmsServerList var1) {
        this.f_55408705 = var1;
    }

    @Override
    public void run() {
        if (RealmsServerList.m_91873456(this.f_55408705)) {
            this.m_88752471();
        }
    }

    private void m_88752471() {
        try {
            Session var1 = Minecraft.getInstance().getSession();
            if (var1 != null) {
                RealmsClient var2 = new RealmsClient(var1.getSessionId(), var1.getUsername(), "14w05b", Minecraft.getInstance().getNetworkProxy());
                RealmsServerList.m_34451468(this.f_55408705, var2.executeNumberOfPendingInvites());
                RealmsServerList.m_45576044(this.f_55408705).put(C_16001007.PENDING_INVITE.toString(), true);
            }
        } catch (RealmsException var3) {
            RealmsServerList.getLogger().error("Couldn't get pending invite count", var3);
        }
    }
}

