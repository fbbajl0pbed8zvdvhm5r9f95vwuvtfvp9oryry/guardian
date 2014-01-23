import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.StringUtils;

@Environment(EnvType.CLIENT)
public class lx {
    private String a = null;
    private final List b = Lists.newArrayList();

    private lx() {
    }

    private void a(String var1) {
        this.b.add(0, var1);
    }

    public String b() {
        return StringUtils.join(this.b, "->");
    }

    @Override
    public String toString() {
        if (this.a != null) {
            return !this.b.isEmpty() ? this.a + " " + this.b() : this.a;
        } else {
            return !this.b.isEmpty() ? "(Unknown file) " + this.b() : "(Unknown file)";
        }
    }
}

