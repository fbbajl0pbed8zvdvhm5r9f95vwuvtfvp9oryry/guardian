import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.TimerTask;

class rd extends TimerTask {
    rd(rc var1) {
        this.a = var1;
    }

    @Override
    public void run() {
        if (rc.a(this.a).V()) {
            HashMap var1;
            synchronized (rc.b(this.a)) {
                var1 = Maps.newHashMap(rc.c(this.a));
                if (rc.d(this.a) == 0) {
                    var1.putAll(rc.e(this.a));
                }

                var1.put("snooper_count", rc.f(this.a));
                var1.put("snooper_token", rc.g(this.a));
            }

            pm.a(rc.h(this.a), var1, true);
        }
    }
}

