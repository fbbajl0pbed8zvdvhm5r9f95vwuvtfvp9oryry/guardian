import java.util.Random;

class zd extends ql {
    public zd(int var1, int var2) {
        super(var1, var2);
    }

    public int a(Random var1) {
        return this.a() >= this.b() ? (Integer)this.a() : (Integer)this.a() + var1.nextInt((Integer)this.b() - (Integer)this.a() + 1);
    }
}

