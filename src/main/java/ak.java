import com.google.common.collect.ComparisonChain;
import java.util.Comparator;

final class ak implements Comparator {
    ak(cw var1) {
        this.a = var1;
    }

    public int a(ru var1, ru var2) {
        return ComparisonChain.start().compare(var1.b(this.a), var2.b(this.a)).result();
    }
}

