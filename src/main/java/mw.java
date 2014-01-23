import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
class mw implements Runnable {
    mw(mr var1, JTextArea var2, JScrollPane var3, String var4) {
        this.d = var1;
        this.a = var2;
        this.b = var3;
        this.c = var4;
    }

    @Override
    public void run() {
        this.d.a(this.a, this.b, this.c);
    }
}

