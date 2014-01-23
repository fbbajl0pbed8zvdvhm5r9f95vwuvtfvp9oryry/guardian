import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bjz extends bjy {
    public bjz(bby var1, int var2, int var3, List var4) {
        super(var1, var2, var3, var4);
    }

    @Override
    protected String k() {
        return bxe.a("resourcePack.selected.title");
    }
}

