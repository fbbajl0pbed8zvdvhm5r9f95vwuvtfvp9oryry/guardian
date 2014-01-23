import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class lc {
    private static final Logger a = LogManager.getLogger();
    private final pp b = new pp();
    private final File c;
    private boolean d = true;

    public lc(File var1) {
        this.c = var1;
    }

    public boolean b() {
        return this.d;
    }

    public void a(boolean var1) {
        this.d = var1;
    }

    public Map c() {
        this.d();
        return this.b;
    }

    public boolean a(String var1) {
        if (!this.b()) {
            return false;
        }

        this.d();
        return this.b.containsKey(var1);
    }

    public void a(lb var1) {
        this.b.a(var1.a(), var1);
        this.f();
    }

    public void b(String var1) {
        this.b.remove(var1);
        this.f();
    }

    public void d() {
        Iterator var1 = this.b.values().iterator();

        while (var1.hasNext()) {
            lb var2 = (lb)var1.next();
            if (var2.e()) {
                var1.remove();
            }
        }
    }

    @Environment(EnvType.SERVER)
    public void e() {
        if (this.c.isFile()) {
            BufferedReader var1;
            try {
                var1 = new BufferedReader(new FileReader(this.c));
            } catch (FileNotFoundException var4) {
                throw new Error();
            }

            String var2;
            try {
                while ((var2 = var1.readLine()) != null) {
                    if (!var2.startsWith("#")) {
                        lb var3 = lb.c(var2);
                        if (var3 != null) {
                            this.b.a(var3.a(), var3);
                        }
                    }
                }
            } catch (IOException var5) {
                a.error("Could not load ban list", var5);
            }
        }
    }

    public void b(boolean var1) {
        this.d();

        try {
            PrintWriter var2 = new PrintWriter(new FileWriter(this.c, false));
            if (var1) {
                var2.println("# Updated " + new SimpleDateFormat().format(new Date()) + " by Minecraft " + "14w04a");
                var2.println("# victim name | ban date | banned by | banned until | reason");
                var2.println();
            }

            for (lb var4 : this.b.values()) {
                var2.println(var4.g());
            }

            var2.close();
        } catch (IOException var5) {
            a.error("Could not save ban list", var5);
        }
    }

    public void f() {
        this.b(true);
    }
}

