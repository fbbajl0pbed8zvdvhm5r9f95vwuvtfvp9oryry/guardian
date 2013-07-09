import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JTextField;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;

@Environment(EnvType.SERVER)
class ja implements ActionListener {
    ja(iy var1, JTextField var2) {
        this.b = var1;
        this.a = var2;
    }

    @Override
    public void actionPerformed(ActionEvent var1) {
        String var2 = this.a.getText().trim();
        if (var2.length() > 0) {
            iy.a(this.b).queueCommand(var2, MinecraftServer.getInstance());
        }

        this.a.setText("");
    }
}

