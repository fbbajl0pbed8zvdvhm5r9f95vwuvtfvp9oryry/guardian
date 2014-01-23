import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
class mz implements ActionListener {
    mz(my var1) {
        this.a = var1;
    }

    @Override
    public void actionPerformed(ActionEvent var1) {
        my.a(this.a);
    }
}

