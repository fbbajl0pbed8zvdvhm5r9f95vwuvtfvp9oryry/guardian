import java.io.File;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class au extends v {
    private static final Logger a = LogManager.getLogger();
    private long b;
    private int c;

    @Override
    public String c() {
        return "debug";
    }

    @Override
    public int a() {
        return 3;
    }

    @Override
    public String c(aa var1) {
        return "commands.debug.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length == 1) {
            if (var2[0].equals("start")) {
                a(var1, "commands.debug.start");
                MinecraftServer.H().al();
                this.b = MinecraftServer.aq();
                this.c = MinecraftServer.H().ak();
                return;
            }

            if (var2[0].equals("stop")) {
                if (!MinecraftServer.H().a.a) {
                    throw new co("commands.debug.notStarted");
                }

                long var3 = MinecraftServer.aq();
                int var5 = MinecraftServer.H().ak();
                long var6 = var3 - this.b;
                int var8 = var5 - this.c;
                this.a(var6, var8);
                MinecraftServer.H().a.a = false;
                a(var1, "commands.debug.stop", (float)var6 / 1000.0F, var8);
                return;
            }
        }

        throw new cu("commands.debug.usage");
    }

    private void a(long var1, int var3) {
        File var4 = new File(MinecraftServer.H().d("debug"), "profile-results-" + new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date()) + ".txt");
        var4.getParentFile().mkdirs();

        try {
            FileWriter var5 = new FileWriter(var4);
            var5.write(this.b(var1, var3));
            var5.close();
        } catch (Throwable var6) {
            a.error("Could not save profiler results to " + var4, var6);
        }
    }

    private String b(long var1, int var3) {
        StringBuilder var4 = new StringBuilder();
        var4.append("---- Minecraft Profiler Results ----\n");
        var4.append("// ");
        var4.append(d());
        var4.append("\n\n");
        var4.append("Time span: ").append(var1).append(" ms\n");
        var4.append("Tick span: ").append(var3).append(" ticks\n");
        var4.append("// This is approximately ")
            .append(String.format("%.2f", var3 / ((float)var1 / 1000.0F)))
            .append(" ticks per second. It should be ")
            .append(20)
            .append(" ticks per second\n\n");
        var4.append("--- BEGIN PROFILE DUMP ---\n\n");
        this.a(0, "root", var4);
        var4.append("--- END PROFILE DUMP ---\n\n");
        return var4.toString();
    }

    private void a(int var1, String var2, StringBuilder var3) {
        List var4 = MinecraftServer.H().a.b(var2);
        if (var4 != null && var4.size() >= 3) {
            for (int var5 = 1; var5 < var4.size(); var5++) {
                qa var6 = (qa)var4.get(var5);
                var3.append(String.format("[%02d] ", var1));

                for (int var7 = 0; var7 < var1; var7++) {
                    var3.append(" ");
                }

                var3.append(var6.c);
                var3.append(" - ");
                var3.append(String.format("%.2f", var6.a));
                var3.append("%/");
                var3.append(String.format("%.2f", var6.b));
                var3.append("%\n");
                if (!var6.c.equals("unspecified")) {
                    try {
                        this.a(var1 + 1, var2 + "." + var6.c, var3);
                    } catch (Exception var8) {
                        var3.append("[[ EXCEPTION " + var8 + " ]]");
                    }
                }
            }
        }
    }

    private static String d() {
        String[] var0 = new String[]{
            "Shiny numbers!",
            "Am I not running fast enough? :(",
            "I'm working as hard as I can!",
            "Will I ever be good enough for you? :(",
            "Speedy. Zoooooom!",
            "Hello world",
            "40% better than a crash report.",
            "Now with extra numbers",
            "Now with less numbers",
            "Now with the same numbers",
            "You should add flames to things, it makes them go faster!",
            "Do you feel the need for... optimization?",
            "*cracks redstone whip*",
            "Maybe if you treated it better then it'll have more motivation to work faster! Poor server."
        };

        try {
            return var0[(int)(System.nanoTime() % var0.length)];
        } catch (Throwable var2) {
            return "Witty comment unavailable :(";
        }
    }

    @Override
    public List a(aa var1, String[] var2) {
        return var2.length == 1 ? a(var2, "start", "stop") : null;
    }
}

