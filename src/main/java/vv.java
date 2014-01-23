import com.google.common.collect.Lists;
import java.util.List;

public class vv {
    ss a;
    List b = Lists.newArrayList();
    List c = Lists.newArrayList();

    public vv(ss var1) {
        this.a = var1;
    }

    public void a() {
        this.b.clear();
        this.c.clear();
    }

    public boolean a(ru var1) {
        if (this.b.contains(var1)) {
            return true;
        }

        if (this.c.contains(var1)) {
            return false;
        }

        this.a.o.A.a("canSee");
        boolean var2 = this.a.q(var1);
        this.a.o.A.b();
        if (var2) {
            this.b.add(var1);
        } else {
            this.c.add(var1);
        }

        return var2;
    }
}

