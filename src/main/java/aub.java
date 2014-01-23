import java.util.Map;
import java.util.Map.Entry;

public class aub extends awl {
    private double e = 0.004;

    public aub() {
    }

    @Override
    public String a() {
        return "Mineshaft";
    }

    public aub(Map var1) {
        for (Entry var3 : var1.entrySet()) {
            if (((String)var3.getKey()).equals("chance")) {
                this.e = py.a((String)var3.getValue(), this.e);
            }
        }
    }

    @Override
    protected boolean a(int var1, int var2) {
        return this.b.nextDouble() < this.e && this.b.nextInt(80) < Math.max(Math.abs(var1), Math.abs(var2));
    }

    @Override
    protected awu b(int var1, int var2) {
        return new aui(this.c, this.b, var1, var2);
    }
}

