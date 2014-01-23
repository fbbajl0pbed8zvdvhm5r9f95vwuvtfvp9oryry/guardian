import java.util.List;

public class bbq extends bbp {
    public bbq(String var1) {
        super(var1);
    }

    @Override
    public int a(List var1) {
        float var2 = 0.0F;

        for (zh var4 : var1) {
            var2 += var4.aU() + var4.bv();
        }

        if (var1.size() > 0) {
            var2 /= var1.size();
        }

        return py.f(var2);
    }

    @Override
    public boolean b() {
        return true;
    }
}

