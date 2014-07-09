package net.minecraft.client.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.unmapped.C_8759485;

@Environment(EnvType.CLIENT)
class RealmsServerList__C_7578932 implements Runnable {
    private RealmsServerList__C_7578932(RealmsServerList var1) {
        this.f_9302274 = var1;
    }

    @Override
    public void run() {
        if (RealmsServerList.m_4618268(this.f_9302274)) {
            this.m_9647621();
        }
    }

    private void m_9647621() {
        try {
            Session var1 = Minecraft.getInstance().getSession();
            if (var1 != null) {
                RealmsClient var2 = new RealmsClient(var1.getSessionId(), var1.getUsername(), "14w28a", Minecraft.getInstance().getNetworkProxy());
                RealmsServerList.m_8742547(this.f_9302274, var2.executeNumberOfPendingInvites());
                RealmsServerList.m_5435696(this.f_9302274).put(C_8759485.f_7001892.toString(), true);
            }
        } catch (RealmsException var3) {
            RealmsServerList.getLogger().error("Couldn't get pending invite count", var3);
        }
    }
}

