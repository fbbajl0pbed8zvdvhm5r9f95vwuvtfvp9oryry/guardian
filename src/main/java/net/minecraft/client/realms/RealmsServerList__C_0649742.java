package net.minecraft.client.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.unmapped.C_8759485;

@Environment(EnvType.CLIENT)
class RealmsServerList__C_0649742 implements Runnable {
    private RealmsServerList__C_0649742(RealmsServerList var1) {
        this.f_9442729 = var1;
    }

    @Override
    public void run() {
        if (RealmsServerList.m_4618268(this.f_9442729)) {
            this.m_0544575();
        }
    }

    private void m_0544575() {
        try {
            Session var1 = Minecraft.getInstance().getSession();
            if (var1 != null) {
                RealmsClient var2 = new RealmsClient(var1.getSessionId(), var1.getUsername(), "14w08a", Minecraft.getInstance().getNetworkProxy());
                RealmsServerList.m_4486933(this.f_9442729, var2.payumentUnused());
                RealmsServerList.m_5435696(this.f_9442729).put(C_8759485.f_8304575.toString(), true);
            }
        } catch (RealmsException var3) {
            RealmsServerList.getLogger().error("Couldn't get token count", var3);
            RealmsServerList.m_4486933(this.f_9442729, 0);
        }
    }
}

