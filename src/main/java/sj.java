import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;

public class sj implements sf {
    private final sk a;
    private final List b = Lists.newArrayList();

    public sj(sk var1, sf... var2) {
        this.a = var1;
        Collections.addAll(this.b, var2);
    }

    @Override
    public boolean a(ru var1) {
        if (this.a == sk.a) {
            for (sf var5 : this.b) {
                if (var5.a(var1)) {
                    return true;
                }
            }

            return false;
        } else {
            for (sf var3 : this.b) {
                if (!var3.a(var1)) {
                    return false;
                }
            }

            return true;
        }
    }

    public sj a(sf... var1) {
        Collections.addAll(this.b, var1);
        return this;
    }
}

