import com.google.common.collect.Lists;
import java.net.InetAddress;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class byt {
    private List b = Lists.newArrayList();
    boolean a;

    public synchronized boolean a() {
        return this.a;
    }

    public synchronized void b() {
        this.a = false;
    }

    public synchronized List c() {
        return Collections.unmodifiableList(this.b);
    }

    public synchronized void a(String var1, InetAddress var2) {
        String var3 = byu.a(var1);
        String var4 = byu.b(var1);
        if (var4 != null) {
            var4 = var2.getHostAddress() + ":" + var4;
            boolean var5 = false;

            for (byr var7 : this.b) {
                if (var7.b().equals(var4)) {
                    var7.c();
                    var5 = true;
                    break;
                }
            }

            if (!var5) {
                this.b.add(new byr(var3, var4));
                this.a = true;
            }
        }
    }
}

