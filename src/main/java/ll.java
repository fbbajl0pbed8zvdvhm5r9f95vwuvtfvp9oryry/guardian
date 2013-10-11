import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JTextField;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;
import net.minecraft.unmapped.C_82617060;

@Environment(EnvType.SERVER)
class ll implements ActionListener {
    ll(C_82617060 var1, JTextField var2) {
        this.b = var1;
        this.a = var2;
    }

    @Override
    public void actionPerformed(ActionEvent var1) {
        String var2 = this.a.getText().trim();
        if (var2.length() > 0) {
            C_82617060.a(this.b).a(var2, MinecraftServer.getInstance());
        }

        this.a.setText("");
    }
}

