import java.text.DateFormat;
import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;

@Environment(EnvType.CLIENT)
class bhl extends bid {
    public bhl(bhj var1) {
        super(bhj.f(var1), var1.l, var1.m, 32, var1.m - 64, 36);
        this.a = var1;
    }

    @Override
    protected int a() {
        return bhj.g(this.a).size() + 1;
    }

    @Override
    protected void a(int var1, boolean var2) {
        if (var1 < bhj.g(this.a).size()) {
            bhj.a(this.a, var1);
        }
    }

    @Override
    protected boolean a(int var1) {
        return var1 == bhj.h(this.a);
    }

    @Override
    protected boolean b(int var1) {
        return false;
    }

    @Override
    protected int b() {
        return this.a() * 36;
    }

    @Override
    protected void c() {
        this.a.s_();
    }

    @Override
    protected void a(int var1, int var2, int var3, int var4, bpw var5) {
        if (var1 < bhj.g(this.a).size()) {
            this.b(var1, var2, var3, var4, var5);
        }
    }

    private void b(int var1, int var2, int var3, int var4, bpw var5) {
        cap var6 = (cap)bhj.g(this.a).get(var1);
        this.a.b(bhj.i(this.a), "Backup (" + bhj.a(this.a, MinecraftServer.aq() - var6.b.getTime()) + ")", var2 + 2, var3 + 1, 16777215);
        this.a.b(bhj.j(this.a), this.a(var6.b), var2 + 2, var3 + 12, 7105644);
    }

    private String a(Date var1) {
        return DateFormat.getDateTimeInstance(3, 3).format(var1);
    }
}

