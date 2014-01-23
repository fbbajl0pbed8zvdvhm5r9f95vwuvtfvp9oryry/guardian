import net.minecraft.server.MinecraftServer;

public class oj implements kx {
    private final MinecraftServer a;
    private final fa b;

    public oj(MinecraftServer var1, fa var2) {
        this.a = var1;
        this.b = var2;
    }

    @Override
    public void a(fv var1) {
    }

    @Override
    public void a(ff var1, ff var2) {
        if (var2 != ff.c) {
            throw new UnsupportedOperationException("Unexpected change in protocol to " + var2);
        }
    }

    @Override
    public void a() {
    }

    @Override
    public void a(kz var1) {
        this.b.a(new kq(this.a.au()));
    }

    @Override
    public void a(ky var1) {
        this.b.a(new kp(var1.c()));
    }
}

