import io.netty.buffer.ByteBuf;
import java.text.SimpleDateFormat;
import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;

public abstract class agz implements aa {
    private static final SimpleDateFormat a = new SimpleDateFormat("HH:mm:ss");
    private int b;
    private boolean c = true;
    private fv d = null;
    private String e = "";
    private String f = "@";

    public int h() {
        return this.b;
    }

    public fv i() {
        return this.d;
    }

    public void a(ea var1) {
        var1.a("Command", this.e);
        var1.a("SuccessCount", this.b);
        var1.a("CustomName", this.f);
        if (this.d != null) {
            var1.a("LastOutput", fw.a(this.d));
        }

        var1.a("TrackOutput", this.c);
    }

    public void b(ea var1) {
        this.e = var1.j("Command");
        this.b = var1.f("SuccessCount");
        if (var1.b("CustomName", 8)) {
            this.f = var1.j("CustomName");
        }

        if (var1.b("LastOutput", 8)) {
            this.d = fw.a(var1.j("LastOutput"));
        }

        if (var1.b("TrackOutput", 1)) {
            this.c = var1.n("TrackOutput");
        }
    }

    @Override
    public boolean a(int var1, String var2) {
        return var1 <= 2;
    }

    public void a(String var1) {
        this.e = var1;
        this.b = 0;
    }

    public String j() {
        return this.e;
    }

    public void a(ahn var1) {
        if (var1.C) {
            this.b = 0;
        }

        MinecraftServer var2 = MinecraftServer.H();
        if (var2 != null && var2.ac()) {
            z var3 = var2.I();

            try {
                this.b = var3.a(this, this.e);
            } catch (Throwable var7) {
                b var5 = b.a(var7, "Executing command block");
                j var6 = var5.a("Command to be executed");
                var6.a("Command", new aha(this));
                var6.a("Name", new ahb(this));
                throw new q(var5);
            }
        } else {
            this.b = 0;
        }
    }

    @Override
    public String b_() {
        return this.f;
    }

    @Override
    public fv c_() {
        return new gc(this.b_());
    }

    public void b(String var1) {
        this.f = var1;
    }

    @Override
    public void a(fv var1) {
        if (this.c && this.d() != null && !this.d().C) {
            this.d = new gc("[" + a.format(new Date()) + "] ").a(var1);
            this.f();
        }
    }

    public abstract void f();

    @Environment(EnvType.CLIENT)
    public abstract int g();

    @Environment(EnvType.CLIENT)
    public abstract void a(ByteBuf byteBuf);

    public void b(fv var1) {
        this.d = var1;
    }
}

