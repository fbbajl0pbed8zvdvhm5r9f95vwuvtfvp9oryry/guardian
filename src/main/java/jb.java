import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
class jb extends FocusAdapter {
    jb(iy var1) {
        this.a = var1;
    }

    @Override
    public void focusGained(FocusEvent var1) {
    }
}

