public class aig {
    public float a;
    public float b;

    public aig(float var1, float var2) {
        this.a = var1;
        this.b = var2;
    }

    public aig a() {
        return new aig(this.a * 0.8F, this.b * 0.6F);
    }
}

