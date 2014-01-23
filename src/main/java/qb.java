import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface qb {
    void a(String string);

    @Environment(EnvType.CLIENT)
    void b(String string);

    void c(String string);

    void a(int i);

    @Environment(EnvType.CLIENT)
    void a();
}

