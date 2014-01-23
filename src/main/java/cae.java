import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.apache.logging.log4j.core.helpers.Strings;
import org.lwjgl.opengl.GL11;
import tv.twitch.AuthToken;
import tv.twitch.ErrorCode;
import tv.twitch.broadcast.EncodingCpuUsage;
import tv.twitch.broadcast.FrameBuffer;
import tv.twitch.broadcast.GameInfo;
import tv.twitch.broadcast.IngestList;
import tv.twitch.broadcast.IngestServer;
import tv.twitch.broadcast.StreamInfo;
import tv.twitch.broadcast.VideoParams;
import tv.twitch.chat.ChatMessage;
import tv.twitch.chat.ChatUserInfo;
import tv.twitch.chat.ChatUserMode;
import tv.twitch.chat.ChatUserSubscription;

@Environment(EnvType.CLIENT)
public class cae implements bzt, bzx, caa, cac {
    private static final Logger b = LogManager.getLogger();
    public static final Marker a = MarkerManager.getMarker("STREAM");
    private final bzq c;
    private final bzu d;
    private final bby e;
    private final fv f = new gc("Twitch");
    private final Map g = Maps.newHashMap();
    private bpv h;
    private boolean i;
    private int j = 30;
    private long k = 0L;
    private boolean l = false;
    private boolean m;
    private boolean n;
    private boolean o;
    private cad p = cad.a;
    private static boolean q;

    public cae(bby var1, String var2) {
        this.e = var1;
        this.c = new bzq();
        this.d = new bzu();
        this.c.a(this);
        this.d.a(this);
        this.c.a("nmt37qblda36pvonovdkbopzfzw3wlq");
        this.d.a("nmt37qblda36pvonovdkbopzfzw3wlq");
        this.f.b().a(a.f);
        if (Strings.isNotEmpty(var2) && cbj.n) {
            caf var3 = new caf(this, "Twitch authenticator", var2);
            var3.setDaemon(true);
            var3.start();
        }
    }

    @Override
    public void i() {
        b.debug(a, "Shutdown streaming");
        this.c.B();
        this.d.m();
    }

    @Override
    public void j() {
        int var1 = this.e.u.R;
        bzw var2 = this.d.j();
        if (var1 == 2) {
            if (var2 == bzw.d) {
                b.debug(a, "Disconnecting from twitch chat per user options");
                this.d.l();
            }
        } else if (var1 == 1) {
            if ((var2 == bzw.e || var2 == bzw.a) && this.c.q()) {
                b.debug(a, "Connecting to twitch chat per user options");
                this.I();
            }
        } else if (var1 == 0) {
            if ((var2 == bzw.e || var2 == bzw.a) && this.n()) {
                b.debug(a, "Connecting to twitch chat as user is streaming");
                this.I();
            } else if (var2 == bzw.d && !this.n()) {
                b.debug(a, "Disconnecting from twitch chat as user is no longer streaming");
                this.d.l();
            }
        }

        this.c.H();
        this.d.n();
    }

    protected void I() {
        bzw var1 = this.d.j();
        String var2 = this.c.l().name;
        if (var1 == bzw.a) {
            this.d.f(var2);
            this.d.c = var2;
        } else if (var1 == bzw.e) {
            this.d.d(var2);
        } else {
            b.warn("Invalid twitch chat state {}", new Object[]{var1});
        }
    }

    @Override
    public void k() {
        if (this.c.m() && !this.c.p()) {
            long var1 = System.nanoTime();
            long var3 = 1000000000 / this.j;
            long var5 = var1 - this.k;
            boolean var7 = var5 >= var3;
            if (var7) {
                FrameBuffer var8 = this.c.N();
                bpv var9 = this.e.a();
                this.h.a(true);
                GL11.glMatrixMode(5889);
                GL11.glPushMatrix();
                GL11.glLoadIdentity();
                GL11.glOrtho(0.0, this.h.c, this.h.d, 0.0, 1000.0, 3000.0);
                GL11.glMatrixMode(5888);
                GL11.glPushMatrix();
                GL11.glLoadIdentity();
                GL11.glTranslatef(0.0F, 0.0F, -2000.0F);
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                GL11.glViewport(0, 0, this.h.c, this.h.d);
                GL11.glEnable(3553);
                GL11.glDisable(3008);
                GL11.glDisable(3042);
                float var10 = this.h.c;
                float var11 = this.h.d;
                float var12 = (float)var9.c / var9.a;
                float var13 = (float)var9.d / var9.b;
                var9.c();
                GL11.glTexParameterf(3553, 10241, 9729.0F);
                GL11.glTexParameterf(3553, 10240, 9729.0F);
                bpw var14 = bpw.a;
                var14.b();
                var14.a(0.0, var11, 0.0, 0.0, var13);
                var14.a(var10, var11, 0.0, var12, var13);
                var14.a(var10, 0.0, 0.0, var12, 0.0);
                var14.a(0.0, 0.0, 0.0, 0.0, 0.0);
                var14.a();
                var9.d();
                GL11.glPopMatrix();
                GL11.glMatrixMode(5889);
                GL11.glPopMatrix();
                GL11.glMatrixMode(5888);
                this.c.a(var8);
                this.h.e();
                this.c.b(var8);
                this.k = var1;
            }
        }
    }

    @Override
    public boolean l() {
        return this.c.q();
    }

    @Override
    public boolean m() {
        return this.c.n();
    }

    @Override
    public boolean n() {
        return this.c.m();
    }

    @Override
    public void a(bzp var1, long var2) {
        if (this.n() && this.i) {
            long var4 = this.c.x();
            if (!this.c.a(var1.c(), var4 + var2, var1.a(), var1.b())) {
                b.warn(a, "Couldn't send stream metadata action at {}: {}", var4 + var2, var1);
            } else {
                b.debug(a, "Sent stream metadata action at {}: {}", var4 + var2, var1);
            }
        }
    }

    @Override
    public void a(bzp var1, long var2, long var4) {
        if (this.n() && this.i) {
            long var6 = this.c.x();
            String var8 = var1.a();
            String var9 = var1.b();
            long var10 = this.c.b(var1.c(), var6 + var2, var8, var9);
            if (var10 < 0L) {
                b.warn(a, "Could not send stream metadata sequence from {} to {}: {}", var6 + var2, var6 + var4, var1);
            } else if (this.c.a(var1.c(), var6 + var4, var10, var8, var9)) {
                b.debug(a, "Sent stream metadata sequence from {} to {}: {}", var6 + var2, var6 + var4, var1);
            } else {
                b.warn(a, "Half-sent stream metadata sequence from {} to {}: {}", var6 + var2, var6 + var4, var1);
            }
        }
    }

    @Override
    public boolean o() {
        return this.c.p();
    }

    @Override
    public void p() {
        if (this.c.D()) {
            b.debug(a, "Requested commercial from Twitch");
        } else {
            b.warn(a, "Could not request commercial from Twitch");
        }
    }

    @Override
    public void q() {
        this.c.F();
        this.n = true;
        this.s();
    }

    @Override
    public void r() {
        this.c.G();
        this.n = false;
        this.s();
    }

    @Override
    public void s() {
        if (this.n()) {
            float var1 = this.e.u.L;
            boolean var2 = this.n || var1 <= 0.0F;
            this.c.b(var2 ? 0.0F : var1);
            this.c.a(this.G() ? 0.0F : this.e.u.K);
        }
    }

    @Override
    public void t() {
        bcr var1 = this.e.u;
        VideoParams var2 = this.c.a(b(var1.M), a(var1.N), c(var1.J), (float)this.e.d / this.e.e);
        switch (var1.O) {
            case 0:
                var2.encodingCpuUsage = EncodingCpuUsage.TTV_ECU_LOW;
                break;
            case 1:
                var2.encodingCpuUsage = EncodingCpuUsage.TTV_ECU_MEDIUM;
                break;
            case 2:
                var2.encodingCpuUsage = EncodingCpuUsage.TTV_ECU_HIGH;
        }

        if (this.h == null) {
            this.h = new bpv(var2.outputWidth, var2.outputHeight, false);
        } else {
            this.h.a(var2.outputWidth, var2.outputHeight);
        }

        if (var1.Q != null && var1.Q.length() > 0) {
            for (IngestServer var6 : this.v()) {
                if (var6.serverUrl.equals(var1.Q)) {
                    this.c.a(var6);
                    break;
                }
            }
        }

        this.j = var2.targetFps;
        this.i = var1.P;
        this.c.a(var2);
        b.info(a, "Streaming at {}/{} at {} kbps to {}", var2.outputWidth, var2.outputHeight, var2.maxKbps, this.c.s().serverUrl);
        this.c.a(null, "Minecraft", null);
    }

    @Override
    public void u() {
        if (this.c.E()) {
            b.info(a, "Stopped streaming to Twitch");
        } else {
            b.warn(a, "Could not stop streaming to Twitch");
        }
    }

    @Override
    public void a(ErrorCode var1, AuthToken var2) {
    }

    @Override
    public void a(ErrorCode var1) {
        if (ErrorCode.succeeded(var1)) {
            b.debug(a, "Login attempt successful");
            this.m = true;
        } else {
            b.warn(a, "Login attempt unsuccessful: {} (error code {})", ErrorCode.getString(var1), var1.getValue());
            this.m = false;
        }
    }

    @Override
    public void a(ErrorCode var1, GameInfo[] var2) {
    }

    @Override
    public void a(bzs var1) {
        b.debug(a, "Broadcast state changed to {}", var1);
        if (var1 == bzs.b) {
            this.c.a(bzs.d);
        }
    }

    @Override
    public void a() {
        b.info(a, "Logged out of twitch");
    }

    @Override
    public void a(StreamInfo var1) {
        b.debug(a, "Stream info updated; {} viewers on stream ID {}", var1.viewers, var1.streamId);
    }

    @Override
    public void a(IngestList var1) {
    }

    @Override
    public void b(ErrorCode var1) {
        b.warn(a, "Issue submitting frame: {} (Error code {})", ErrorCode.getString(var1), var1.getValue());
        this.e.r.b().a(new gc("Issue streaming frame: " + var1 + " (" + ErrorCode.getString(var1) + ")"), 2);
    }

    @Override
    public void b() {
        this.s();
        b.info(a, "Broadcast to Twitch has started");
    }

    @Override
    public void c() {
        b.info(a, "Broadcast to Twitch has stopped");
    }

    @Override
    public void c(ErrorCode var1) {
        if (var1 == ErrorCode.TTV_EC_SOUNDFLOWER_NOT_INSTALLED) {
            gd var2 = new gd("stream.unavailable.soundflower.chat.link");
            var2.b().a(new ft(fu.a, "https://help.mojang.com/customer/portal/articles/1374877-configuring-soundflower-for-streaming-on-apple-computers"));
            var2.b().d(true);
            gd var3 = new gd("stream.unavailable.soundflower.chat", var2);
            var3.b().a(a.e);
            this.e.r.b().a(var3);
        } else {
            gd var4 = new gd("stream.unavailable.unknown.chat", ErrorCode.getString(var1));
            var4.b().a(a.e);
            this.e.r.b().a(var4);
        }
    }

    @Override
    public void a(bzy var1, cab var2) {
        b.debug(a, "Ingest test state changed to {}", var2);
        if (var2 == cab.f) {
            this.l = true;
        }
    }

    public static int a(float var0) {
        return py.d(10.0F + var0 * 50.0F);
    }

    public static int b(float var0) {
        return py.d(230.0F + var0 * 3270.0F);
    }

    public static float c(float var0) {
        return 0.1F + var0 * 0.1F;
    }

    @Override
    public IngestServer[] v() {
        return this.c.t().getServers();
    }

    @Override
    public void x() {
        bzy var1 = this.c.J();
        if (var1 != null) {
            var1.a(this);
        }
    }

    @Override
    public bzy y() {
        return this.c.w();
    }

    @Override
    public boolean z() {
        return this.c.o();
    }

    @Override
    public int A() {
        return this.n() ? this.c.j().viewers : 0;
    }

    @Override
    public void a(ChatMessage[] var1) {
        for (ChatMessage var5 : var1) {
            this.a(var5.userName, var5);
            if (this.a(var5.modes, var5.subscriptions, this.e.u.S)) {
                gc var6 = new gc(var5.userName);
                gd var7 = new gd("chat.stream." + (var5.action ? "emote" : "text"), this.f, var6, a.a(var5.message));
                if (var5.action) {
                    var7.b().b(true);
                }

                gc var8 = new gc("");
                var8.a(new gd("stream.userinfo.chatTooltip"));

                for (fv var10 : bkg.a(var5.modes, var5.subscriptions, null)) {
                    var8.a("\n");
                    var8.a(var10);
                }

                var6.b().a(new fx(fy.a, var8));
                var6.b().a(new ft(fu.d, var5.userName));
                this.e.r.b().a(var7);
            }
        }
    }

    private void a(String var1, ChatMessage var2) {
        ChatUserInfo var3 = (ChatUserInfo)this.g.get(var1);
        if (var3 == null) {
            var3 = new ChatUserInfo();
            var3.displayName = var1;
            this.g.put(var1, var3);
        }

        var3.subscriptions = var2.subscriptions;
        var3.modes = var2.modes;
        var3.emoticonSet = var2.emoticonSet;
        var3.nameColorARGB = var2.nameColorARGB;
    }

    private boolean a(Set var1, Set var2, int var3) {
        if (var1.contains(ChatUserMode.TTV_CHAT_USERMODE_BANNED)) {
            return false;
        } else if (var1.contains(ChatUserMode.TTV_CHAT_USERMODE_ADMINSTRATOR)) {
            return true;
        } else if (var1.contains(ChatUserMode.TTV_CHAT_USERMODE_MODERATOR)) {
            return true;
        } else if (var1.contains(ChatUserMode.TTV_CHAT_USERMODE_STAFF)) {
            return true;
        } else if (var3 == 0) {
            return true;
        } else {
            return var3 == 1 ? var2.contains(ChatUserSubscription.TTV_CHAT_USERSUB_SUBSCRIBER) : false;
        }
    }

    @Override
    public void a(ChatUserInfo[] var1, ChatUserInfo[] var2, ChatUserInfo[] var3) {
        for (ChatUserInfo var7 : var2) {
            this.g.remove(var7.displayName);
        }

        for (ChatUserInfo var14 : var3) {
            this.g.put(var14.displayName, var14);
        }

        for (ChatUserInfo var15 : var1) {
            this.g.put(var15.displayName, var15);
        }
    }

    @Override
    public void d() {
        b.debug(a, "Chat connected");
    }

    @Override
    public void e() {
        b.debug(a, "Chat disconnected");
        this.g.clear();
    }

    @Override
    public void f() {
    }

    @Override
    public boolean B() {
        return this.d.c() && this.d.c.equals(this.c.l().name);
    }

    @Override
    public String C() {
        return this.d.c;
    }

    @Override
    public ChatUserInfo a(String var1) {
        return (ChatUserInfo)this.g.get(var1);
    }

    @Override
    public void b(String var1) {
        this.d.g(var1);
    }

    @Override
    public boolean D() {
        return q && this.c.b();
    }

    @Override
    public ErrorCode E() {
        return !q ? ErrorCode.TTV_EC_OS_TOO_OLD : this.c.P();
    }

    @Override
    public boolean F() {
        return this.m;
    }

    @Override
    public void a(boolean var1) {
        this.o = var1;
        this.s();
    }

    @Override
    public boolean G() {
        boolean var1 = this.e.u.T == 1;
        return this.n || this.e.u.K <= 0.0F || var1 != this.o;
    }

    @Override
    public cad H() {
        return this.p;
    }

    static {
        try {
            if (s.a() == t.c) {
                System.loadLibrary("avutil-ttv-51");
                System.loadLibrary("swresample-ttv-0");
                System.loadLibrary("libmp3lame-ttv");
                if (System.getProperty("os.arch").contains("64")) {
                    System.loadLibrary("libmfxsw64");
                } else {
                    System.loadLibrary("libmfxsw32");
                }
            }

            q = true;
        } catch (Throwable var1) {
            q = false;
        }
    }
}

