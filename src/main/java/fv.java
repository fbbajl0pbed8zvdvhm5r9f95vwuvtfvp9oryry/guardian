import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface fv extends Iterable {
    fv a(fz var1);

    fz b();

    fv a(String string);

    fv a(fv iterable);

    String e();

    String c();

    @Environment(EnvType.CLIENT)
    String d();

    List a();

    fv f();
}

