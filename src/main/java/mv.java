import com.mojang.util.QueueLogAppender;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
class mv implements Runnable {
    mv(mr var1, JTextArea var2, JScrollPane var3) {
        this.c = var1;
        this.a = var2;
        this.b = var3;
    }

    @Override
    public void run() {
        String var1;
        while ((var1 = QueueLogAppender.getNextLogEvent("ServerGuiConsole")) != null) {
            this.c.a(this.a, this.b, var1);
        }
    }
}

