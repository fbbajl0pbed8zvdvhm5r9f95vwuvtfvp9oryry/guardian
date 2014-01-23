import com.google.common.collect.Lists;
import java.util.List;

public class auj extends awl {
    private List e = Lists.newArrayList();

    public auj() {
        this.e.add(new aii(xy.class, 10, 2, 3));
        this.e.add(new aii(yi.class, 5, 4, 4));
        this.e.add(new aii(ym.class, 10, 4, 4));
        this.e.add(new aii(yg.class, 3, 4, 4));
    }

    @Override
    public String a() {
        return "Fortress";
    }

    public List b() {
        return this.e;
    }

    @Override
    protected boolean a(int var1, int var2) {
        int var3 = var1 >> 4;
        int var4 = var2 >> 4;
        this.b.setSeed(var3 ^ var4 << 4 ^ this.c.I());
        this.b.nextInt();
        if (this.b.nextInt(3) != 0) {
            return false;
        } else {
            return var1 != (var3 << 4) + 4 + this.b.nextInt(8) ? false : var2 == (var4 << 4) + 4 + this.b.nextInt(8);
        }
    }

    @Override
    protected awu b(int var1, int var2) {
        return new auk(this.c, this.b, var1, var2);
    }
}

