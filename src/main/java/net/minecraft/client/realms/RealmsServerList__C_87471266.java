package net.minecraft.client.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.unmapped.C_16001007;

@Environment(EnvType.CLIENT)
class RealmsServerList__C_87471266 implements Runnable {
    private RealmsServerList__C_87471266(RealmsServerList var1) {
        this.f_05929172 = var1;
    }

    @Override
    public void run() {
        if (RealmsServerList.m_91873456(this.f_05929172)) {
            this.m_52892409();
        }
    }

    private void m_52892409() {
        try {
            Session var1 = Minecraft.getInstance().getSession();
            if (var1 != null) {
                RealmsClient var2 = new RealmsClient(var1.getSessionId(), var1.getUsername(), "14w26a", Minecraft.getInstance().getNetworkProxy());
                RealmsServerList.m_89658504(this.f_05929172, var2.payumentUnused());
                RealmsServerList.m_45576044(this.f_05929172).put(C_16001007.UNUSED_TOKENS.toString(), true);
            }
        } catch (RealmsException var3) {
            RealmsServerList.getLogger().error("Couldn't get token count", var3);
            RealmsServerList.m_89658504(this.f_05929172, 0);
        }
    }
}

