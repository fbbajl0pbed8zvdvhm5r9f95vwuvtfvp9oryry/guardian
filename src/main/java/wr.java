public class wr extends wt {
    public float a;
    public float b;
    public float br;
    public float bs;
    public float bt;
    public float bu;
    public float bv;
    public float bw;
    private float bx;
    private float by;
    private float bz;
    private float bA;
    private float bB;
    private float bC;

    public wr(ahn var1) {
        super(var1);
        this.a((float)0.95F, 0.95F);
        this.by = 1.0F / (this.Z.nextFloat() + 1.0F) * 0.2F;
    }

    @Override
    protected void aF() {
        super.aF();
        this.a(yk.a).a(10.0);
    }

    @Override
    protected String v() {
        return null;
    }

    @Override
    protected String aV() {
        return null;
    }

    @Override
    protected String aW() {
        return null;
    }

    @Override
    protected float bi() {
        return 0.4F;
    }

    @Override
    protected adm w() {
        return adm.d(0);
    }

    @Override
    protected boolean f_() {
        return false;
    }

    @Override
    protected void b(boolean var1, int var2) {
        int var3 = this.Z.nextInt(3 + var2) + 1;

        for (int var4 = 0; var4 < var3; var4++) {
            this.a(new ado(adp.aR, 1, 0), 0.0F);
        }
    }

    @Override
    public boolean P() {
        return this.o.a(this.C.b(0.0, -0.6F, 0.0), ayc.h, this);
    }

    @Override
    public void e() {
        super.e();
        this.b = this.a;
        this.bs = this.br;
        this.bu = this.bt;
        this.bw = this.bv;
        this.bt = this.bt + this.by;
        if (this.bt > Math.PI * 2) {
            this.bt = (float)(this.bt - (Math.PI * 2));
            if (this.Z.nextInt(10) == 0) {
                this.by = 1.0F / (this.Z.nextFloat() + 1.0F) * 0.2F;
            }
        }

        if (this.P()) {
            if (this.bt < (float) Math.PI) {
                float var1 = this.bt / (float) Math.PI;
                this.bv = py.a(var1 * var1 * (float) Math.PI) * (float) Math.PI * 0.25F;
                if (var1 > 0.75) {
                    this.bx = 1.0F;
                    this.bz = 1.0F;
                } else {
                    this.bz *= 0.8F;
                }
            } else {
                this.bv = 0.0F;
                this.bx *= 0.9F;
                this.bz *= 0.99F;
            }

            if (!this.o.C) {
                this.v = this.bA * this.bx;
                this.w = this.bB * this.bx;
                this.x = this.bC * this.bx;
            }

            float var2 = py.a(this.v * this.v + this.x * this.x);
            this.aM = this.aM + (-((float)Math.atan2(this.v, this.x)) * 180.0F / (float) Math.PI - this.aM) * 0.1F;
            this.y = this.aM;
            this.br = (float)(this.br + Math.PI * this.bz * 1.5);
            this.a = this.a + (-((float)Math.atan2(var2, this.w)) * 180.0F / (float) Math.PI - this.a) * 0.1F;
        } else {
            this.bv = py.e(py.a(this.bt)) * (float) Math.PI * 0.25F;
            if (!this.o.C) {
                this.v = 0.0;
                this.w -= 0.08;
                this.w *= 0.98F;
                this.x = 0.0;
            }

            this.a = (float)(this.a + (-90.0F - this.a) * 0.02);
        }
    }

    @Override
    public void f(float var1, float var2) {
        this.d(this.v, this.w, this.x);
    }

    @Override
    protected void bt() {
        this.aU++;
        if (this.aU > 100) {
            this.bA = this.bB = this.bC = 0.0F;
        } else if (this.Z.nextInt(50) == 0 || !this.ac || this.bA == 0.0F && this.bB == 0.0F && this.bC == 0.0F) {
            float var1 = this.Z.nextFloat() * (float) Math.PI * 2.0F;
            this.bA = py.b(var1) * 0.2F;
            this.bB = -0.1F + this.Z.nextFloat() * 0.2F;
            this.bC = py.a(var1) * 0.2F;
        }

        this.y();
    }

    @Override
    public boolean bz() {
        return this.t > 45.0 && this.t < 63.0 && super.bz();
    }
}

