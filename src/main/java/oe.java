import net.minecraft.server.MinecraftServer;

public class oe implements kg {
    private final MinecraftServer a;
    private final fa b;

    public oe(MinecraftServer var1, fa var2) {
        this.a = var1;
        this.b = var2;
    }

    @Override
    public void a(kf var1) {
        switch (var1.c()) {
            case d:
                this.b.a(ff.d);
                if (var1.d() > 7) {
                    gc var2 = new gc("Outdated server! I'm still on 14w04a");
                    this.b.a(new kk(var2));
                    this.b.a(var2);
                } else if (var1.d() < 7) {
                    gc var3 = new gc("Outdated client! Please use 14w04a");
                    this.b.a(new kk(var3));
                    this.b.a(var3);
                } else {
                    this.b.a(new og(this.a, this.b));
                }
                break;
            case c:
                this.b.a(ff.c);
                this.b.a(new oj(this.a, this.b));
                break;
            default:
                throw new UnsupportedOperationException("Invalid intention " + var1.c());
        }
    }

    @Override
    public void a(fv var1) {
    }

    @Override
    public void a(ff var1, ff var2) {
        if (var2 != ff.d && var2 != ff.c) {
            throw new UnsupportedOperationException("Invalid state " + var2);
        }
    }

    @Override
    public void a() {
    }
}

