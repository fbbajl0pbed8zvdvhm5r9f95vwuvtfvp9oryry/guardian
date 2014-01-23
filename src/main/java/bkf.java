import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum bkf {
    a(new gd("stream.unavailable.no_fbo")),
    b(new gd("stream.unavailable.library_arch_mismatch")),
    c(new gd("stream.unavailable.library_failure"), new gd("stream.unavailable.report_to_mojang")),
    d(new gd("stream.unavailable.not_supported.windows")),
    e(new gd("stream.unavailable.not_supported.mac"), new gd("stream.unavailable.not_supported.mac.okay")),
    f(new gd("stream.unavailable.not_supported.other")),
    g(new gd("stream.unavailable.account_not_migrated"), new gd("stream.unavailable.account_not_migrated.okay")),
    h(new gd("stream.unavailable.account_not_bound"), new gd("stream.unavailable.account_not_bound.okay")),
    i(new gd("stream.unavailable.failed_auth"), new gd("stream.unavailable.failed_auth.okay")),
    j(new gd("stream.unavailable.failed_auth_error")),
    k(new gd("stream.unavailable.initialization_failure"), new gd("stream.unavailable.report_to_mojang")),
    l(new gd("stream.unavailable.unknown"), new gd("stream.unavailable.report_to_mojang"));

    private final fv m;
    private final fv n;

    bkf(fv var3) {
        this(var3, null);
    }

    bkf(fv var3, fv var4) {
        this.m = var3;
        this.n = var4;
    }

    public fv a() {
        return this.m;
    }

    public fv b() {
        return this.n;
    }
}

