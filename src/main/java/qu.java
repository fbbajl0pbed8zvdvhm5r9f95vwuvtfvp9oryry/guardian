import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface qu {
    @Environment(EnvType.CLIENT)
    int a();

    @Environment(EnvType.CLIENT)
    int b();

    @Environment(EnvType.CLIENT)
    float c();

    @Environment(EnvType.CLIENT)
    float d();

    @Environment(EnvType.CLIENT)
    float a(double d);

    @Environment(EnvType.CLIENT)
    float e();

    @Environment(EnvType.CLIENT)
    float f();

    @Environment(EnvType.CLIENT)
    float b(double d);

    @Environment(EnvType.CLIENT)
    String g();
}

