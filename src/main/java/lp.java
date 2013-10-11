import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_39296101;

@Environment(EnvType.SERVER)
class lp implements ActionListener {
    lp(C_39296101 var1) {
        this.a = var1;
    }

    @Override
    public void actionPerformed(ActionEvent var1) {
        C_39296101.a(this.a);
    }
}

