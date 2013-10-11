import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_75791876;

@Environment(EnvType.SERVER)
class lg extends Thread {
    lg(C_75791876 var1, String var2) {
        super(var2);
        this.a = var1;
    }

    @Override
    public void run() {
        BufferedReader var1 = new BufferedReader(new InputStreamReader(System.in));

        String var2;
        try {
            while (!this.a.ae() && this.a.isRunning() && (var2 = var1.readLine()) != null) {
                this.a.a(var2, this.a);
            }
        } catch (IOException var4) {
            C_75791876.ay().error("Exception handling console input", var4);
        }
    }
}

