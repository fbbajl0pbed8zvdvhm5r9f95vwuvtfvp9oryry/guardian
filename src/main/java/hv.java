public class hv extends ht {
    public hv() {
        this.g = true;
    }

    public hv(int var1, byte var2, byte var3, byte var4, byte var5, byte var6) {
        super(var1);
        this.b = var2;
        this.c = var3;
        this.d = var4;
        this.e = var5;
        this.f = var6;
        this.g = true;
    }

    @Override
    public void a(fk var1) {
        super.a(var1);
        this.b = var1.readByte();
        this.c = var1.readByte();
        this.d = var1.readByte();
        this.e = var1.readByte();
        this.f = var1.readByte();
    }

    @Override
    public void b(fk var1) {
        super.b(var1);
        var1.writeByte(this.b);
        var1.writeByte(this.c);
        var1.writeByte(this.d);
        var1.writeByte(this.e);
        var1.writeByte(this.f);
    }

    @Override
    public String b() {
        return super.b() + String.format(", xa=%d, ya=%d, za=%d, yRot=%d, xRot=%d", this.b, this.c, this.d, this.e, this.f);
    }
}

