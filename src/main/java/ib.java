import com.google.common.collect.Maps;
import java.util.Map;

public enum ib {
    a(0),
    b(1),
    c(2);

    public static final Map d = Maps.newHashMap();
    public final int e;

    ib(int var3) {
        this.e = var3;
    }

    static {
        for (ib var3 : values()) {
            d.put(var3.e, var3);
        }
    }
}

