import net.minecraft.server.MinecraftServer;

public class bw extends x implements u {
    public bw() {
        this.a(new ck());
        this.a(new bc());
        this.a(new bb());
        this.a(new av());
        this.a(new bh());
        this.a(new cl());
        this.a(new cm());
        this.a(new az());
        this.a(new cg());
        this.a(new be());
        this.a(new aw());
        this.a(new ay());
        this.a(new bp());
        this.a(new ax());
        this.a(new cb());
        this.a(new bf());
        this.a(new au());
        this.a(new bk());
        this.a(new ap());
        this.a(new ca());
        this.a(new by());
        this.a(new bd());
        this.a(new aq());
        this.a(new cj());
        this.a(new cc());
        this.a(new bq());
        this.a(new bv());
        this.a(new al());
        this.a(new cf());
        this.a(new bx());
        this.a(new ba());
        this.a(new ar());
        this.a(new ao());
        this.a(new ci());
        this.a(new bl());
        if (MinecraftServer.H().W()) {
            this.a(new bm());
            this.a(new at());
            this.a(new ce());
            this.a(new bs());
            this.a(new bt());
            this.a(new bu());
            this.a(new am());
            this.a(new bn());
            this.a(new an());
            this.a(new bi());
            this.a(new bo());
            this.a(new bg());
            this.a(new bj());
            this.a(new cn());
            this.a(new bz());
        } else {
            this.a(new br());
        }

        v.a(this);
    }

    @Override
    public void a(aa var1, int var2, String var3, Object... var4) {
        boolean var5 = true;
        MinecraftServer var6 = MinecraftServer.H();
        if (var1 instanceof agz && !var6.b[0].P().b("commandBlockOutput")) {
            var5 = false;
        }

        gd var7 = new gd("chat.type.admin", var1.b_(), new gd(var3, var4));
        var7.b().a(a.h);
        var7.b().b(true);
        if (var5) {
            for (np var9 : var6.ag().a) {
                if (var9 != var1 && var6.ag().d(var9.b_())) {
                    var9.a(var7);
                }
            }
        }

        if (var1 != var6 && var6.b[0].P().b("logAdminCommands")) {
            var6.a(var7);
        }

        if ((var2 & 1) != 1) {
            var1.a(new gd(var3, var4));
        }
    }
}

