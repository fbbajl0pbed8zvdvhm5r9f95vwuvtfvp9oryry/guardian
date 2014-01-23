public class ke extends gf {
    private static final cw a = new cw(-1, -1, -1);
    private cw b;
    private int c;
    private ado d;
    private float e;
    private float f;
    private float g;

    public ke() {
    }

    public ke(ado var1) {
        this(a, 255, var1, 0.0F, 0.0F, 0.0F);
    }

    public ke(cw var1, int var2, ado var3, float var4, float var5, float var6) {
        this.b = var1;
        this.c = var2;
        this.d = var3 != null ? var3.m() : null;
        this.e = var4;
        this.f = var5;
        this.g = var6;
    }

    @Override
    public void a(fk var1) {
        this.b = var1.a();
        this.c = var1.readUnsignedByte();
        this.d = var1.e();
        this.e = var1.readUnsignedByte() / 16.0F;
        this.f = var1.readUnsignedByte() / 16.0F;
        this.g = var1.readUnsignedByte() / 16.0F;
    }

    @Override
    public void b(fk var1) {
        var1.a(this.b);
        var1.writeByte(this.c);
        var1.a(this.d);
        var1.writeByte((int)(this.e * 16.0F));
        var1.writeByte((int)(this.f * 16.0F));
        var1.writeByte((int)(this.g * 16.0F));
    }

    public void a(jc var1) {
        var1.a(this);
    }

    public cw c() {
        return this.b;
    }

    public int d() {
        return this.c;
    }

    public ado e() {
        return this.d;
    }

    public float f() {
        return this.e;
    }

    public float g() {
        return this.f;
    }

    public float h() {
        return this.g;
    }
}

