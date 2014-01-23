public class jf extends gf {
    private jg a;

    public jf() {
    }

    public jf(jg var1) {
        this.a = var1;
    }

    @Override
    public void a(fk var1) {
        this.a = jg.a()[var1.readUnsignedByte() % jg.a().length];
    }

    @Override
    public void b(fk var1) {
        var1.writeByte(jg.a(this.a));
    }

    public void a(jc var1) {
        var1.a(this);
    }

    public jg c() {
        return this.a;
    }
}

