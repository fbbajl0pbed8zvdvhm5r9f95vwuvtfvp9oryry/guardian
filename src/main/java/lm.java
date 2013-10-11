import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_82617060;

@Environment(EnvType.SERVER)
class lm extends FocusAdapter {
    lm(C_82617060 var1) {
        this.a = var1;
    }

    @Override
    public void focusGained(FocusEvent var1) {
    }
}

