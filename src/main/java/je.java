import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
class je implements ActionListener {
    je(jd var1) {
        this.a = var1;
    }

    @Override
    public void actionPerformed(ActionEvent var1) {
        jd.a(this.a);
    }
}

