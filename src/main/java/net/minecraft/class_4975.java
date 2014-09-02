package net.minecraft;

import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.TimerTask;
import net.minecraft.client.util.NetworkUtils;
import net.minecraft.util.snooper.Snooper;

class class_4975 extends TimerTask {
    class_4975(Snooper var1) {
        this.field_3127 = var1;
    }

    @Override
    public void run() {
        if (Snooper.isSnooped(this.field_3127).isSnooperEnabled()) {
            HashMap var1;
            synchronized (Snooper.getLock(this.field_3127)) {
                var1 = Maps.newHashMap(Snooper.method_2401(this.field_3127));
                if (Snooper.method_8355(this.field_3127) == 0) {
                    var1.putAll(Snooper.method_8356(this.field_3127));
                }

                var1.put("snooper_count", Snooper.getSnoopedCount(this.field_3127));
                var1.put("snooper_token", Snooper.method_8357(this.field_3127));
            }

            NetworkUtils.post(Snooper.getSnooperUrl(this.field_3127), var1, true);
        }
    }
}

