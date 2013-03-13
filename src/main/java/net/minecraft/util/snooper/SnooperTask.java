package net.minecraft.util.snooper;

import java.util.HashMap;
import java.util.TimerTask;
import net.minecraft.client.util.NetworkUtils;

class SnooperTask extends TimerTask {
    SnooperTask(Snooper var1) {
        this.snooper = var1;
    }

    @Override
    public void run() {
        if (Snooper.isSnooped(this.snooper).isSnooperEnabled()) {
            HashMap var1;
            synchronized (Snooper.getLock(this.snooper)) {
                var1 = new HashMap(Snooper.method_2401(this.snooper));
                var1.put("snooper_count", Snooper.getSnoopedCount(this.snooper));
            }

            NetworkUtils.post(Snooper.isSnooped(this.snooper).getLogManager(), Snooper.getSnooperUrl(this.snooper), var1, true);
        }
    }
}

