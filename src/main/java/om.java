import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;

@Environment(EnvType.SERVER)
public class om implements aa {
    public static final om a = new om();
    private StringBuffer b = new StringBuffer();

    public void f() {
        this.b.setLength(0);
    }

    public String g() {
        return this.b.toString();
    }

    @Override
    public String b_() {
        return "Rcon";
    }

    @Override
    public fv c_() {
        return new gc(this.b_());
    }

    @Override
    public void a(fv var1) {
        this.b.append(var1.c());
    }

    @Override
    public boolean a(int var1, String var2) {
        return true;
    }

    @Override
    public cw e_() {
        return new cw(0, 0, 0);
    }

    @Override
    public ahn d() {
        return MinecraftServer.H().d();
    }

    @Override
    public ru g_() {
        return null;
    }
}

