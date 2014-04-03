package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_5009;
import net.minecraft.client.class_5058;
import net.minecraft.client.class_5084;
import net.minecraft.client.util.Session;

@Environment(EnvType.CLIENT)
class class_5010 extends Thread {
    class_5010(class_5009 var1) {
        this.field_22596 = var1;
    }

    @Override
    public void run() {
        Session var1 = class_5009.method_21993(this.field_22596).getSession();
        class_5058 var2 = new class_5058(var1.getSessionId(), var1.getUsername(), "1.7.6-pre1", class_5009.method_21997(this.field_22596).getNetworkProxy());

        try {
            class_5009.method_21996(this.field_22596, var2.method_22281(class_5009.method_22002(this.field_22596).field_22850).field_22878);
        } catch (class_5084 var4) {
            class_5009.method_22011().error("Couldn't fetch ops");
        } catch (Exception var5) {
            class_5009.method_22011().error("Couldn't parse response of fetching ops");
        }
    }
}

