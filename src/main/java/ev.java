import com.google.common.collect.Lists;
import java.util.List;

class ev extends et {
    protected List b = Lists.newArrayList();

    public ev(String var1) {
        this.a = var1;
    }

    @Override
    public ep a() {
        ei var1 = new ei();

        for (et var3 : this.b) {
            var1.a(var3.a());
        }

        return var1;
    }
}

