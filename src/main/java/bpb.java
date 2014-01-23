import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bpb extends rb implements qz {
    private String a;
    private Map b = Maps.newHashMap();

    public bpb(String var1, fv var2, int var3) {
        super(var2, var3);
        this.a = var1;
    }

    @Override
    public int a_(int var1) {
        return this.b.containsKey(var1) ? (Integer)this.b.get(var1) : 0;
    }

    @Override
    public void b(int var1, int var2) {
        this.b.put(var1, var2);
    }

    @Override
    public int i() {
        return this.b.size();
    }

    @Override
    public boolean j() {
        return false;
    }

    @Override
    public void a(qy var1) {
    }

    @Override
    public qy k() {
        return qy.a;
    }

    @Override
    public String m() {
        return this.a;
    }

    @Override
    public aac a(zf var1) {
        throw new UnsupportedOperationException();
    }
}

