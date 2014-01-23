import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
class mo extends Thread {
    mo(mm var1, String var2) {
        super(var2);
        this.a = var1;
    }

    @Override
    public void run() {
        BufferedReader var1 = new BufferedReader(new InputStreamReader(System.in));

        String var2;
        try {
            while (!this.a.af() && this.a.q() && (var2 = var1.readLine()) != null) {
                this.a.a(var2, this.a);
            }
        } catch (IOException var4) {
            mm.aA().error("Exception handling console input", var4);
        }
    }
}

