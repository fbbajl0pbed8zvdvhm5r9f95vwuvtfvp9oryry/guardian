public class uz extends ue {
    private ss a;
    private double b;
    private double c;
    private int d;

    public uz(ss var1) {
        this.a = var1;
        this.a(3);
    }

    @Override
    public boolean a() {
        return this.a.aK().nextFloat() < 0.02F;
    }

    @Override
    public boolean b() {
        return this.d >= 0;
    }

    @Override
    public void c() {
        double var1 = (Math.PI * 2) * this.a.aK().nextDouble();
        this.b = Math.cos(var1);
        this.c = Math.sin(var1);
        this.d = 20 + this.a.aK().nextInt(20);
    }

    @Override
    public void e() {
        this.d--;
        this.a.l().a(this.a.s + this.b, this.a.t + this.a.h(), this.a.u + this.c, 10.0F, this.a.z());
    }
}

