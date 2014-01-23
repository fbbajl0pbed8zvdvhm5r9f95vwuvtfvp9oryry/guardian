import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.SERVER)
public class ml extends mg {
    private static final Logger d = LogManager.getLogger();
    private File e;
    private File f;

    public ml(mm var1) {
        super(var1);
        this.e = var1.d("ops.txt");
        this.f = var1.d("white-list.txt");
        this.a(var1.a("view-distance", 10));
        this.c = var1.a("max-players", 20);
        this.a(var1.a("white-list", false));
        if (!var1.M()) {
            this.e().a(true);
            this.f().a(true);
        }

        this.e().e();
        this.e().f();
        this.f().e();
        this.f().f();
        this.t();
        this.v();
        this.u();
        if (!this.f.exists()) {
            this.w();
        }
    }

    @Override
    public void a(boolean var1) {
        super.a(var1);
        this.s().a("white-list", Boolean.valueOf(var1));
        this.s().a();
    }

    @Override
    public void a(String var1) {
        super.a(var1);
        this.u();
    }

    @Override
    public void b(String var1) {
        super.b(var1);
        this.u();
    }

    @Override
    public void g(String var1) {
        super.g(var1);
        this.w();
    }

    @Override
    public void f(String var1) {
        super.f(var1);
        this.w();
    }

    @Override
    public void j() {
        this.v();
    }

    private void t() {
        try {
            this.i().clear();
            BufferedReader var1 = new BufferedReader(new FileReader(this.e));
            String var2 = "";

            while ((var2 = var1.readLine()) != null) {
                this.i().add(var2.trim().toLowerCase());
            }

            var1.close();
        } catch (Exception var3) {
            d.warn("Failed to load operators list: " + var3);
        }
    }

    private void u() {
        try {
            PrintWriter var1 = new PrintWriter(new FileWriter(this.e, false));

            for (String var3 : this.i()) {
                var1.println(var3);
            }

            var1.close();
        } catch (Exception var4) {
            d.warn("Failed to save operators list: " + var4);
        }
    }

    private void v() {
        try {
            this.h().clear();
            BufferedReader var1 = new BufferedReader(new FileReader(this.f));
            String var2 = "";

            while ((var2 = var1.readLine()) != null) {
                this.h().add(var2.trim().toLowerCase());
            }

            var1.close();
        } catch (Exception var3) {
            d.warn("Failed to load white-list: " + var3);
        }
    }

    private void w() {
        try {
            PrintWriter var1 = new PrintWriter(new FileWriter(this.f, false));

            for (String var3 : this.h()) {
                var1.println(var3);
            }

            var1.close();
        } catch (Exception var4) {
            d.warn("Failed to save white-list: " + var4);
        }
    }

    @Override
    public boolean c(String var1) {
        var1 = var1.trim().toLowerCase();
        return !this.n() || this.d(var1) || this.h().contains(var1);
    }

    public mm s() {
        return (mm)super.p();
    }
}

