public class hw extends ht {
    public hw() {
        this.g = true;
    }

    public hw(int var1, byte var2, byte var3) {
        super(var1);
        this.e = var2;
        this.f = var3;
        this.g = true;
    }

    @Override
    public void a(fk var1) {
        super.a(var1);
        this.e = var1.readByte();
        this.f = var1.readByte();
    }

    @Override
    public void b(fk var1) {
        super.b(var1);
        var1.writeByte(this.e);
        var1.writeByte(this.f);
    }

    @Override
    public String b() {
        return super.b() + String.format(", yRot=%d, xRot=%d", this.e, this.f);
    }
}

