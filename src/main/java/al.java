import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.MinecraftServer;

public class al extends v {
    @Override
    public String c() {
        return "achievement";
    }

    @Override
    public int a() {
        return 2;
    }

    @Override
    public String c(aa var1) {
        return "commands.achievement.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length >= 2) {
            oy var3 = pg.a(var2[1]);
            if (var3 == null && !var2[1].equals("*")) {
                throw new co("commands.achievement.unknownAchievement", var2[1]);
            }

            np var4;
            if (var2.length >= 3) {
                var4 = a(var1, var2[2]);
            } else {
                var4 = b(var1);
            }

            if (var2[0].equalsIgnoreCase("give")) {
                if (var3 == null) {
                    for (os var6 : ot.e) {
                        var4.a(var6);
                    }

                    a(var1, "commands.achievement.give.success.all", var4.b_());
                } else {
                    if (var3 instanceof os) {
                        os var9 = (os)var3;
                        ArrayList var10 = Lists.newArrayList();

                        while (var9.c != null && !var4.z().a(var9.c)) {
                            var10.add(var9.c);
                            var9 = var9.c;
                        }

                        for (os var8 : Lists.reverse(var10)) {
                            var4.a(var8);
                        }
                    }

                    var4.a(var3);
                    a(var1, "commands.achievement.give.success.one", var4.b_(), var3.j());
                }

                return;
            }
        }

        throw new cu("commands.achievement.usage");
    }

    @Override
    public List a(aa var1, String[] var2) {
        if (var2.length == 1) {
            return a(var2, "give");
        }

        if (var2.length != 2) {
            return var2.length == 3 ? a(var2, MinecraftServer.H().E()) : null;
        }

        ArrayList var3 = Lists.newArrayList();

        for (oy var5 : pg.b) {
            var3.add(var5.e);
        }

        return a(var2, var3);
    }

    @Override
    public boolean b(String[] var1, int var2) {
        return var2 == 2;
    }
}

