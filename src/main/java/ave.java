import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;

public class ave extends aun {
    public avb b;
    public List c;
    public List d;
    public List e = Lists.newArrayList();

    public ave() {
    }

    public ave(Random var1, int var2, int var3) {
        super(var1, var2, var3);
        this.c = Lists.newArrayList();

        for (avb var7 : aul.b()) {
            var7.c = 0;
            this.c.add(var7);
        }

        this.d = Lists.newArrayList();

        for (avb var11 : aul.c()) {
            var11.c = 0;
            this.d.add(var11);
        }
    }

    @Override
    protected void b(ea var1) {
        super.b(var1);
    }

    @Override
    protected void a(ea var1) {
        super.a(var1);
    }
}

