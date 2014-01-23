import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.server.MinecraftServer;

public class bv extends v {
    @Override
    public String c() {
        return "scoreboard";
    }

    @Override
    public int a() {
        return 2;
    }

    @Override
    public String c(aa var1) {
        return "commands.scoreboard.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length >= 1) {
            if (var2[0].equalsIgnoreCase("objectives")) {
                if (var2.length == 1) {
                    throw new cu("commands.scoreboard.objectives.usage");
                }

                if (var2[1].equalsIgnoreCase("list")) {
                    this.d(var1);
                } else if (var2[1].equalsIgnoreCase("add")) {
                    if (var2.length < 4) {
                        throw new cu("commands.scoreboard.objectives.add.usage");
                    }

                    this.b(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("remove")) {
                    if (var2.length != 3) {
                        throw new cu("commands.scoreboard.objectives.remove.usage");
                    }

                    this.f(var1, var2[2]);
                } else {
                    if (!var2[1].equalsIgnoreCase("setdisplay")) {
                        throw new cu("commands.scoreboard.objectives.usage");
                    }

                    if (var2.length != 3 && var2.length != 4) {
                        throw new cu("commands.scoreboard.objectives.setdisplay.usage");
                    }

                    this.j(var1, var2, 2);
                }

                return;
            }

            if (var2[0].equalsIgnoreCase("players")) {
                if (var2.length == 1) {
                    throw new cu("commands.scoreboard.players.usage");
                }

                if (var2[1].equalsIgnoreCase("list")) {
                    if (var2.length > 3) {
                        throw new cu("commands.scoreboard.players.list.usage");
                    }

                    this.k(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("add")) {
                    if (var2.length != 5) {
                        throw new cu("commands.scoreboard.players.add.usage");
                    }

                    this.l(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("remove")) {
                    if (var2.length != 5) {
                        throw new cu("commands.scoreboard.players.remove.usage");
                    }

                    this.l(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("set")) {
                    if (var2.length != 5) {
                        throw new cu("commands.scoreboard.players.set.usage");
                    }

                    this.l(var1, var2, 2);
                } else {
                    if (!var2[1].equalsIgnoreCase("reset")) {
                        throw new cu("commands.scoreboard.players.usage");
                    }

                    if (var2.length != 3) {
                        throw new cu("commands.scoreboard.players.reset.usage");
                    }

                    this.m(var1, var2, 2);
                }

                return;
            }

            if (var2[0].equalsIgnoreCase("teams")) {
                if (var2.length == 1) {
                    throw new cu("commands.scoreboard.teams.usage");
                }

                if (var2[1].equalsIgnoreCase("list")) {
                    if (var2.length > 3) {
                        throw new cu("commands.scoreboard.teams.list.usage");
                    }

                    this.f(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("add")) {
                    if (var2.length < 3) {
                        throw new cu("commands.scoreboard.teams.add.usage");
                    }

                    this.c(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("remove")) {
                    if (var2.length != 3) {
                        throw new cu("commands.scoreboard.teams.remove.usage");
                    }

                    this.e(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("empty")) {
                    if (var2.length != 3) {
                        throw new cu("commands.scoreboard.teams.empty.usage");
                    }

                    this.i(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("join")) {
                    if (var2.length < 4 && (var2.length != 3 || !(var1 instanceof zh))) {
                        throw new cu("commands.scoreboard.teams.join.usage");
                    }

                    this.g(var1, var2, 2);
                } else if (var2[1].equalsIgnoreCase("leave")) {
                    if (var2.length < 3 && !(var1 instanceof zh)) {
                        throw new cu("commands.scoreboard.teams.leave.usage");
                    }

                    this.h(var1, var2, 2);
                } else {
                    if (!var2[1].equalsIgnoreCase("option")) {
                        throw new cu("commands.scoreboard.teams.usage");
                    }

                    if (var2.length != 4 && var2.length != 5) {
                        throw new cu("commands.scoreboard.teams.option.usage");
                    }

                    this.d(var1, var2, 2);
                }

                return;
            }
        }

        throw new cu("commands.scoreboard.usage");
    }

    protected bbm d() {
        return MinecraftServer.H().a(0).Y();
    }

    protected bbh a(String var1, boolean var2) {
        bbm var3 = this.d();
        bbh var4 = var3.b(var1);
        if (var4 == null) {
            throw new co("commands.scoreboard.objectiveNotFound", var1);
        } else if (var2 && var4.c().b()) {
            throw new co("commands.scoreboard.objectiveReadOnly", var1);
        } else {
            return var4;
        }
    }

    protected bbi d(String var1) {
        bbm var2 = this.d();
        bbi var3 = var2.e(var1);
        if (var3 == null) {
            throw new co("commands.scoreboard.teamNotFound", var1);
        } else {
            return var3;
        }
    }

    protected void b(aa var1, String[] var2, int var3) {
        String var4 = var2[var3++];
        String var5 = var2[var3++];
        bbm var6 = this.d();
        bbr var7 = (bbr)bbr.a.get(var5);
        if (var7 == null) {
            throw new cu("commands.scoreboard.objectives.add.wrongType", var5);
        }

        if (var6.b(var4) != null) {
            throw new co("commands.scoreboard.objectives.add.alreadyExists", var4);
        }

        if (var4.length() > 16) {
            throw new cr("commands.scoreboard.objectives.add.tooLong", var4, 16);
        }

        if (var4.length() == 0) {
            throw new cu("commands.scoreboard.objectives.add.usage");
        }

        if (var2.length > var3) {
            String var8 = a(var1, var2, var3).c();
            if (var8.length() > 32) {
                throw new cr("commands.scoreboard.objectives.add.displayTooLong", var8, 32);
            }

            if (var8.length() > 0) {
                var6.a(var4, var7).a(var8);
            } else {
                var6.a(var4, var7);
            }
        } else {
            var6.a(var4, var7);
        }

        a(var1, "commands.scoreboard.objectives.add.success", var4);
    }

    protected void c(aa var1, String[] var2, int var3) {
        String var4 = var2[var3++];
        bbm var5 = this.d();
        if (var5.e(var4) != null) {
            throw new co("commands.scoreboard.teams.add.alreadyExists", var4);
        }

        if (var4.length() > 16) {
            throw new cr("commands.scoreboard.teams.add.tooLong", var4, 16);
        }

        if (var4.length() == 0) {
            throw new cu("commands.scoreboard.teams.add.usage");
        }

        if (var2.length > var3) {
            String var6 = a(var1, var2, var3).c();
            if (var6.length() > 32) {
                throw new cr("commands.scoreboard.teams.add.displayTooLong", var6, 32);
            }

            if (var6.length() > 0) {
                var5.f(var4).a(var6);
            } else {
                var5.f(var4);
            }
        } else {
            var5.f(var4);
        }

        a(var1, "commands.scoreboard.teams.add.success", var4);
    }

    protected void d(aa var1, String[] var2, int var3) {
        bbi var4 = this.d(var2[var3++]);
        if (var4 != null) {
            String var5 = var2[var3++].toLowerCase();
            if (!var5.equalsIgnoreCase("color") && !var5.equalsIgnoreCase("friendlyfire") && !var5.equalsIgnoreCase("seeFriendlyInvisibles")) {
                throw new cu("commands.scoreboard.teams.option.usage");
            }

            if (var2.length == 4) {
                if (var5.equalsIgnoreCase("color")) {
                    throw new cu("commands.scoreboard.teams.option.noValue", var5, a(a.a(true, false)));
                } else if (!var5.equalsIgnoreCase("friendlyfire") && !var5.equalsIgnoreCase("seeFriendlyInvisibles")) {
                    throw new cu("commands.scoreboard.teams.option.usage");
                } else {
                    throw new cu("commands.scoreboard.teams.option.noValue", var5, a((Collection)Arrays.asList("true", "false")));
                }
            } else {
                String var6 = var2[var3++];
                if (var5.equalsIgnoreCase("color")) {
                    a var7 = a.b(var6);
                    if (var7 == null || var7.b()) {
                        throw new cu("commands.scoreboard.teams.option.noValue", var5, a(a.a(true, false)));
                    }

                    var4.b(var7.toString());
                    var4.c(a.v.toString());
                } else if (var5.equalsIgnoreCase("friendlyfire")) {
                    if (!var6.equalsIgnoreCase("true") && !var6.equalsIgnoreCase("false")) {
                        throw new cu("commands.scoreboard.teams.option.noValue", var5, a((Collection)Arrays.asList("true", "false")));
                    }

                    var4.a(var6.equalsIgnoreCase("true"));
                } else if (var5.equalsIgnoreCase("seeFriendlyInvisibles")) {
                    if (!var6.equalsIgnoreCase("true") && !var6.equalsIgnoreCase("false")) {
                        throw new cu("commands.scoreboard.teams.option.noValue", var5, a((Collection)Arrays.asList("true", "false")));
                    }

                    var4.b(var6.equalsIgnoreCase("true"));
                }

                a(var1, "commands.scoreboard.teams.option.success", var5, var4.b(), var6);
            }
        }
    }

    protected void e(aa var1, String[] var2, int var3) {
        bbm var4 = this.d();
        bbi var5 = this.d(var2[var3++]);
        if (var5 != null) {
            var4.d(var5);
            a(var1, "commands.scoreboard.teams.remove.success", var5.b());
        }
    }

    protected void f(aa var1, String[] var2, int var3) {
        bbm var4 = this.d();
        if (var2.length > var3) {
            bbi var5 = this.d(var2[var3++]);
            if (var5 == null) {
                return;
            }

            Collection var6 = var5.d();
            if (var6.size() <= 0) {
                throw new co("commands.scoreboard.teams.list.player.empty", var5.b());
            }

            gd var7 = new gd("commands.scoreboard.teams.list.player.count", var6.size(), var5.b());
            var7.b().a(a.c);
            var1.a(var7);
            var1.a(new gc(a(var6.toArray())));
        } else {
            Collection var10 = var4.g();
            if (var10.size() <= 0) {
                throw new co("commands.scoreboard.teams.list.empty");
            }

            gd var11 = new gd("commands.scoreboard.teams.list.count", var10.size());
            var11.b().a(a.c);
            var1.a(var11);

            for (bbi var8 : var10) {
                var1.a(new gd("commands.scoreboard.teams.list.entry", var8.b(), var8.c(), var8.d().size()));
            }
        }
    }

    protected void g(aa var1, String[] var2, int var3) {
        bbm var4 = this.d();
        String var5 = var2[var3++];
        HashSet var6 = Sets.newHashSet();
        HashSet var7 = Sets.newHashSet();
        if (var1 instanceof zh && var3 == var2.length) {
            String var10 = b(var1).b_();
            if (var4.a(var10, var5)) {
                var6.add(var10);
            } else {
                var7.add(var10);
            }
        } else {
            while (var3 < var2.length) {
                String var8 = c(var1, var2[var3++]);
                if (var4.a(var8, var5)) {
                    var6.add(var8);
                } else {
                    var7.add(var8);
                }
            }
        }

        if (!var6.isEmpty()) {
            a(var1, "commands.scoreboard.teams.join.success", var6.size(), var5, a(var6.toArray(new String[0])));
        }

        if (!var7.isEmpty()) {
            throw new co("commands.scoreboard.teams.join.failure", var7.size(), var5, a(var7.toArray(new String[0])));
        }
    }

    protected void h(aa var1, String[] var2, int var3) {
        bbm var4 = this.d();
        HashSet var5 = Sets.newHashSet();
        HashSet var6 = Sets.newHashSet();
        if (var1 instanceof zh && var3 == var2.length) {
            String var8 = b(var1).b_();
            if (var4.g(var8)) {
                var5.add(var8);
            } else {
                var6.add(var8);
            }
        } else {
            while (var3 < var2.length) {
                String var7 = c(var1, var2[var3++]);
                if (var4.g(var7)) {
                    var5.add(var7);
                } else {
                    var6.add(var7);
                }
            }
        }

        if (!var5.isEmpty()) {
            a(var1, "commands.scoreboard.teams.leave.success", var5.size(), a(var5.toArray(new String[0])));
        }

        if (!var6.isEmpty()) {
            throw new co("commands.scoreboard.teams.leave.failure", var6.size(), a(var6.toArray(new String[0])));
        }
    }

    protected void i(aa var1, String[] var2, int var3) {
        bbm var4 = this.d();
        bbi var5 = this.d(var2[var3++]);
        if (var5 != null) {
            ArrayList var6 = Lists.newArrayList(var5.d());
            if (var6.isEmpty()) {
                throw new co("commands.scoreboard.teams.empty.alreadyEmpty", var5.b());
            }

            for (String var8 : var6) {
                var4.a(var8, var5);
            }

            a(var1, "commands.scoreboard.teams.empty.success", var6.size(), var5.b());
        }
    }

    protected void f(aa var1, String var2) {
        bbm var3 = this.d();
        bbh var4 = this.a(var2, false);
        var3.k(var4);
        a(var1, "commands.scoreboard.objectives.remove.success", var2);
    }

    protected void d(aa var1) {
        bbm var2 = this.d();
        Collection var3 = var2.c();
        if (var3.size() <= 0) {
            throw new co("commands.scoreboard.objectives.list.empty");
        }

        gd var4 = new gd("commands.scoreboard.objectives.list.count", var3.size());
        var4.b().a(a.c);
        var1.a(var4);

        for (bbh var6 : var3) {
            var1.a(new gd("commands.scoreboard.objectives.list.entry", var6.b(), var6.d(), var6.c().a()));
        }
    }

    protected void j(aa var1, String[] var2, int var3) {
        bbm var4 = this.d();
        String var5 = var2[var3++];
        int var6 = bbm.j(var5);
        bbh var7 = null;
        if (var2.length == 4) {
            var7 = this.a(var2[var3++], false);
        }

        if (var6 < 0) {
            throw new co("commands.scoreboard.objectives.setdisplay.invalidSlot", var5);
        }

        var4.a(var6, var7);
        if (var7 != null) {
            a(var1, "commands.scoreboard.objectives.setdisplay.successSet", bbm.b(var6), var7.b());
        } else {
            a(var1, "commands.scoreboard.objectives.setdisplay.successCleared", bbm.b(var6));
        }
    }

    protected void k(aa var1, String[] var2, int var3) {
        bbm var4 = this.d();
        if (var2.length > var3) {
            String var5 = c(var1, var2[var3++]);
            Map var6 = var4.d(var5);
            if (var6.size() <= 0) {
                throw new co("commands.scoreboard.players.list.player.empty", var5);
            }

            gd var7 = new gd("commands.scoreboard.players.list.player.count", var6.size(), var5);
            var7.b().a(a.c);
            var1.a(var7);

            for (bbj var9 : var6.values()) {
                var1.a(new gd("commands.scoreboard.players.list.player.entry", var9.c(), var9.d().d(), var9.d().b()));
            }
        } else {
            Collection var11 = var4.d();
            if (var11.size() <= 0) {
                throw new co("commands.scoreboard.players.list.empty");
            }

            gd var12 = new gd("commands.scoreboard.players.list.count", var11.size());
            var12.b().a(a.c);
            var1.a(var12);
            var1.a(new gc(a(var11.toArray())));
        }
    }

    protected void l(aa var1, String[] var2, int var3) {
        String var4 = var2[var3 - 1];
        String var5 = c(var1, var2[var3++]);
        bbh var6 = this.a(var2[var3++], true);
        int var7 = var4.equalsIgnoreCase("set") ? a(var2[var3++]) : a(var2[var3++], 1);
        bbm var8 = this.d();
        bbj var9 = var8.a(var5, var6);
        if (var4.equalsIgnoreCase("set")) {
            var9.c(var7);
        } else if (var4.equalsIgnoreCase("add")) {
            var9.a(var7);
        } else {
            var9.b(var7);
        }

        a(var1, "commands.scoreboard.players.set.success", var6.b(), var5, var9.c());
    }

    protected void m(aa var1, String[] var2, int var3) {
        bbm var4 = this.d();
        String var5 = c(var1, var2[var3++]);
        var4.c(var5);
        a(var1, "commands.scoreboard.players.reset.success", var5);
    }

    @Override
    public List a(aa var1, String[] var2) {
        if (var2.length == 1) {
            return a(var2, "objectives", "players", "teams");
        }

        if (var2[0].equalsIgnoreCase("objectives")) {
            if (var2.length == 2) {
                return a(var2, "list", "add", "remove", "setdisplay");
            }

            if (var2[1].equalsIgnoreCase("add")) {
                if (var2.length == 4) {
                    Set var3 = bbr.a.keySet();
                    return a(var2, var3);
                }
            } else if (var2[1].equalsIgnoreCase("remove")) {
                if (var2.length == 3) {
                    return a(var2, this.a(false));
                }
            } else if (var2[1].equalsIgnoreCase("setdisplay")) {
                if (var2.length == 3) {
                    return a(var2, "list", "sidebar", "belowName");
                }

                if (var2.length == 4) {
                    return a(var2, this.a(false));
                }
            }
        } else if (var2[0].equalsIgnoreCase("players")) {
            if (var2.length == 2) {
                return a(var2, "set", "add", "remove", "reset", "list");
            }

            if (!var2[1].equalsIgnoreCase("set") && !var2[1].equalsIgnoreCase("add") && !var2[1].equalsIgnoreCase("remove")) {
                if ((var2[1].equalsIgnoreCase("reset") || var2[1].equalsIgnoreCase("list")) && var2.length == 3) {
                    return a(var2, this.d().d());
                }
            } else {
                if (var2.length == 3) {
                    return a(var2, MinecraftServer.H().E());
                }

                if (var2.length == 4) {
                    return a(var2, this.a(true));
                }
            }
        } else if (var2[0].equalsIgnoreCase("teams")) {
            if (var2.length == 2) {
                return a(var2, "add", "remove", "join", "leave", "empty", "list", "option");
            }

            if (var2[1].equalsIgnoreCase("join")) {
                if (var2.length == 3) {
                    return a(var2, this.d().f());
                }

                if (var2.length >= 4) {
                    return a(var2, MinecraftServer.H().E());
                }
            } else {
                if (var2[1].equalsIgnoreCase("leave")) {
                    return a(var2, MinecraftServer.H().E());
                }

                if (!var2[1].equalsIgnoreCase("empty") && !var2[1].equalsIgnoreCase("list") && !var2[1].equalsIgnoreCase("remove")) {
                    if (var2[1].equalsIgnoreCase("option")) {
                        if (var2.length == 3) {
                            return a(var2, this.d().f());
                        }

                        if (var2.length == 4) {
                            return a(var2, "color", "friendlyfire", "seeFriendlyInvisibles");
                        }

                        if (var2.length == 5) {
                            if (var2[3].equalsIgnoreCase("color")) {
                                return a(var2, a.a(true, false));
                            }

                            if (var2[3].equalsIgnoreCase("friendlyfire") || var2[3].equalsIgnoreCase("seeFriendlyInvisibles")) {
                                return a(var2, "true", "false");
                            }
                        }
                    }
                } else if (var2.length == 3) {
                    return a(var2, this.d().f());
                }
            }
        }

        return null;
    }

    protected List a(boolean var1) {
        Collection var2 = this.d().c();
        ArrayList var3 = Lists.newArrayList();

        for (bbh var5 : var2) {
            if (!var1 || !var5.c().b()) {
                var3.add(var5.b());
            }
        }

        return var3;
    }

    @Override
    public boolean b(String[] var1, int var2) {
        if (var1[0].equalsIgnoreCase("players")) {
            return var2 == 2;
        } else {
            return !var1[0].equalsIgnoreCase("teams") ? false : var2 == 2 || var2 == 3;
        }
    }
}

