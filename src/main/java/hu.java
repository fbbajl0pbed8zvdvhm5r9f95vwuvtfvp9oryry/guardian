public class hu extends ht {
    public hu() {
    }

    public hu(int var1, byte var2, byte var3, byte var4) {
        super(var1);
        this.b = var2;
        this.c = var3;
        this.d = var4;
    }

    @Override
    public void a(fk var1) {
        super.a(var1);
        this.b = var1.readByte();
        this.c = var1.readByte();
        this.d = var1.readByte();
    }

    @Override
    public void b(fk var1) {
        super.b(var1);
        var1.writeByte(this.b);
        var1.writeByte(this.c);
        var1.writeByte(this.d);
    }

    @Override
    public String b() {
        return super.b() + String.format(", xa=%d, ya=%d, za=%d", this.b, this.c, this.d);
    }
}

