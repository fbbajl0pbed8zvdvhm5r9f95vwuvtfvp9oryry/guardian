public class hz extends gf {
    public ib a;
    public int b;
    public int c;
    public int d;
    public String e;

    public hz() {
    }

    public hz(rh var1, ib var2) {
        this.a = var2;
        sr var3 = var1.c();
        switch (var2) {
            case b:
                this.d = var1.f();
                this.c = var3 == null ? -1 : var3.A();
                break;
            case c:
                this.b = var1.h().A();
                this.c = var3 == null ? -1 : var3.A();
                this.e = var1.b().c();
        }
    }

    @Override
    public void a(fk var1) {
        this.a = (ib)ib.d.get(Integer.valueOf(var1.readUnsignedByte()));
        if (this.a == ib.b) {
            this.d = var1.b();
            this.c = var1.readInt();
        } else if (this.a == ib.c) {
            this.b = var1.b();
            this.c = var1.readInt();
            this.e = var1.c(32767);
        }
    }

    @Override
    public void b(fk var1) {
        var1.writeInt(this.a.e);
        if (this.a == ib.b) {
            var1.b(this.d);
            var1.writeInt(this.c);
        } else if (this.a == ib.c) {
            var1.b(this.b);
            var1.writeInt(this.c);
            var1.a(this.e);
        }
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Override
    public String b() {
        return "event=" + this.a + ", playerId=" + this.b + ", entityId=" + this.c + ", duration=" + this.d + ", message='" + this.e + '\'';
    }
}

