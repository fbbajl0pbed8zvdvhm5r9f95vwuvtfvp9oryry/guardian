import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bcg implements ou {
    bcg(bby var1) {
        this.a = var1;
    }

    @Override
    public String a(String var1) {
        try {
            return String.format(var1, bcr.c(this.a.u.aa.i()));
        } catch (Exception var3) {
            return "Error: " + var3.getLocalizedMessage();
        }
    }
}

