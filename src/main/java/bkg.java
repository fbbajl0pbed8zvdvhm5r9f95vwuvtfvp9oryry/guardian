import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import tv.twitch.chat.ChatUserInfo;
import tv.twitch.chat.ChatUserMode;
import tv.twitch.chat.ChatUserSubscription;

@Environment(EnvType.CLIENT)
public class bkg extends bfc {
    private static final a a = a.c;
    private static final a f = a.m;
    private static final a g = a.f;
    private final ChatUserInfo h;
    private final fv i;
    private final List r = Lists.newArrayList();
    private final cac s;
    private int t;

    public bkg(cac var1, ChatUserInfo var2) {
        this.s = var1;
        this.h = var2;
        this.i = new gc(var2.displayName);
        this.r.addAll(a(var2.modes, var2.subscriptions, var1));
    }

    public static List a(Set var0, Set var1, cac var2) {
        String var3 = var2 == null ? null : var2.C();
        boolean var4 = var2 != null && var2.B();
        ArrayList var5 = Lists.newArrayList();

        for (ChatUserMode var7 : var0) {
            fv var8 = a(var7, var3, var4);
            if (var8 != null) {
                gc var9 = new gc("- ");
                var9.a(var8);
                var5.add(var9);
            }
        }

        for (ChatUserSubscription var11 : var1) {
            fv var12 = a(var11, var3, var4);
            if (var12 != null) {
                gc var13 = new gc("- ");
                var13.a(var12);
                var5.add(var13);
            }
        }

        return var5;
    }

    public static fv a(ChatUserSubscription var0, String var1, boolean var2) {
        gd var3 = null;
        if (var0 == ChatUserSubscription.TTV_CHAT_USERSUB_SUBSCRIBER) {
            if (var1 == null) {
                var3 = new gd("stream.user.subscription.subscriber");
            } else if (var2) {
                var3 = new gd("stream.user.subscription.subscriber.self");
            } else {
                var3 = new gd("stream.user.subscription.subscriber.other", var1);
            }

            var3.b().a(a);
        } else if (var0 == ChatUserSubscription.TTV_CHAT_USERSUB_TURBO) {
            var3 = new gd("stream.user.subscription.turbo");
            var3.b().a(g);
        }

        return var3;
    }

    public static fv a(ChatUserMode var0, String var1, boolean var2) {
        gd var3 = null;
        if (var0 == ChatUserMode.TTV_CHAT_USERMODE_ADMINSTRATOR) {
            var3 = new gd("stream.user.mode.administrator");
            var3.b().a(g);
        } else if (var0 == ChatUserMode.TTV_CHAT_USERMODE_BANNED) {
            if (var1 == null) {
                var3 = new gd("stream.user.mode.banned");
            } else if (var2) {
                var3 = new gd("stream.user.mode.banned.self");
            } else {
                var3 = new gd("stream.user.mode.banned.other", var1);
            }

            var3.b().a(f);
        } else if (var0 == ChatUserMode.TTV_CHAT_USERMODE_BROADCASTER) {
            if (var1 == null) {
                var3 = new gd("stream.user.mode.broadcaster");
            } else if (var2) {
                var3 = new gd("stream.user.mode.broadcaster.self");
            } else {
                var3 = new gd("stream.user.mode.broadcaster.other");
            }

            var3.b().a(a);
        } else if (var0 == ChatUserMode.TTV_CHAT_USERMODE_MODERATOR) {
            if (var1 == null) {
                var3 = new gd("stream.user.mode.moderator");
            } else if (var2) {
                var3 = new gd("stream.user.mode.moderator.self");
            } else {
                var3 = new gd("stream.user.mode.moderator.other", var1);
            }

            var3.b().a(a);
        } else if (var0 == ChatUserMode.TTV_CHAT_USERMODE_STAFF) {
            var3 = new gd("stream.user.mode.staff");
            var3.b().a(g);
        }

        return var3;
    }

    @Override
    public void t_() {
        int var1 = this.l / 3;
        int var2 = var1 - 130;
        this.n.add(new bdj(1, var1 * 0 + var2 / 2, this.m - 70, 130, 20, bxe.a("stream.userinfo.timeout")));
        this.n.add(new bdj(0, var1 * 1 + var2 / 2, this.m - 70, 130, 20, bxe.a("stream.userinfo.ban")));
        this.n.add(new bdj(2, var1 * 2 + var2 / 2, this.m - 70, 130, 20, bxe.a("stream.userinfo.mod")));
        this.n.add(new bdj(5, var1 * 0 + var2 / 2, this.m - 45, 130, 20, bxe.a("gui.cancel")));
        this.n.add(new bdj(3, var1 * 1 + var2 / 2, this.m - 45, 130, 20, bxe.a("stream.userinfo.unban")));
        this.n.add(new bdj(4, var1 * 2 + var2 / 2, this.m - 45, 130, 20, bxe.a("stream.userinfo.unmod")));
        int var3 = 0;

        for (fv var5 : this.r) {
            var3 = Math.max(var3, this.q.a(var5.d()));
        }

        this.t = this.l / 2 - var3 / 2;
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k == 0) {
                this.s.b("/ban " + this.h.displayName);
            } else if (var1.k == 3) {
                this.s.b("/unban " + this.h.displayName);
            } else if (var1.k == 2) {
                this.s.b("/mod " + this.h.displayName);
            } else if (var1.k == 4) {
                this.s.b("/unmod " + this.h.displayName);
            } else if (var1.k == 1) {
                this.s.b("/timeout " + this.h.displayName);
            }

            this.k.a((bfc)null);
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.a(this.q, this.i.c(), this.l / 2, 70, 16777215);
        int var4 = 80;

        for (fv var6 : this.r) {
            this.b(this.q, var6.d(), this.t, var4, 16777215);
            var4 += this.q.a;
        }

        super.a(var1, var2, var3);
    }
}

