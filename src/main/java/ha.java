public class ha extends gf {
    private int a;

    public ha() {
    }

    public ha(int var1) {
        this.a = var1;
    }

    public void a(gi var1) {
        var1.a(this);
    }

    @Override
    public void a(fk var1) {
        this.a = var1.readUnsignedByte();
    }

    @Override
    public void b(fk var1) {
        var1.writeByte(this.a);
    }
}

