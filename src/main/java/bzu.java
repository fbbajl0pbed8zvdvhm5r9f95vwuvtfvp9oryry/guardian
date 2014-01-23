import com.google.common.collect.Lists;
import java.util.LinkedList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import tv.twitch.AuthToken;
import tv.twitch.ErrorCode;
import tv.twitch.chat.Chat;
import tv.twitch.chat.ChatChannelInfo;
import tv.twitch.chat.ChatEvent;
import tv.twitch.chat.ChatMessageList;
import tv.twitch.chat.ChatTokenizedMessage;
import tv.twitch.chat.ChatUserList;
import tv.twitch.chat.IChatCallbacks;
import tv.twitch.chat.StandardChatAPI;

@Environment(EnvType.CLIENT)
public class bzu implements IChatCallbacks {
    private static final Logger p = LogManager.getLogger();
    protected bzx a = null;
    protected String b = "";
    protected String c = "";
    protected String d = "";
    protected String e = "";
    protected Chat f = null;
    protected boolean g = false;
    protected boolean h = false;
    protected bzw i = bzw.a;
    protected AuthToken j = new AuthToken();
    protected List k = Lists.newArrayList();
    protected LinkedList l = new LinkedList();
    protected int m = 128;
    protected boolean n = false;
    protected boolean o = false;

    @Override
    public void chatStatusCallback(ErrorCode var1) {
        if (!ErrorCode.succeeded(var1)) {
            this.i = bzw.e;
        }
    }

    @Override
    public void chatChannelMembershipCallback(ChatEvent var1, ChatChannelInfo var2) {
        switch (var1) {
            case TTV_CHAT_JOINED_CHANNEL:
                this.i = bzw.d;
                this.p();
                break;
            case TTV_CHAT_LEFT_CHANNEL:
                this.i = bzw.e;
        }
    }

    @Override
    public void chatChannelUserChangeCallback(ChatUserList var1, ChatUserList var2, ChatUserList var3) {
        for (int var4 = 0; var4 < var2.userList.length; var4++) {
            int var5 = this.k.indexOf(var2.userList[var4]);
            if (var5 >= 0) {
                this.k.remove(var5);
            }
        }

        for (int var7 = 0; var7 < var3.userList.length; var7++) {
            int var9 = this.k.indexOf(var3.userList[var7]);
            if (var9 >= 0) {
                this.k.remove(var9);
            }

            this.k.add(var3.userList[var7]);
        }

        for (int var8 = 0; var8 < var1.userList.length; var8++) {
            this.k.add(var1.userList[var8]);
        }

        try {
            if (this.a != null) {
                this.a.a(var1.userList, var2.userList, var3.userList);
            }
        } catch (Exception var6) {
            this.h(var6.toString());
        }
    }

    @Override
    public void chatQueryChannelUsersCallback(ChatUserList var1) {
    }

    @Override
    public void chatChannelMessageCallback(ChatMessageList var1) {
        for (int var2 = 0; var2 < var1.messageList.length; var2++) {
            this.l.addLast(var1.messageList[var2]);
        }

        try {
            if (this.a != null) {
                this.a.a(var1.messageList);
            }
        } catch (Exception var3) {
            this.h(var3.toString());
        }

        while (this.l.size() > this.m) {
            this.l.removeFirst();
        }
    }

    @Override
    public void chatClearCallback(String var1) {
        this.o();
    }

    @Override
    public void emoticonDataDownloadCallback(ErrorCode var1) {
        if (ErrorCode.succeeded(var1)) {
            this.s();
        }
    }

    @Override
    public void chatChannelTokenizedMessageCallback(ChatTokenizedMessage[] var1) {
    }

    public void a(bzx var1) {
        this.a = var1;
    }

    public boolean c() {
        return this.i == bzw.d;
    }

    public void a(AuthToken var1) {
        this.j = var1;
    }

    public void a(String var1) {
        this.d = var1;
    }

    public void c(String var1) {
        this.b = var1;
    }

    public bzw j() {
        return this.i;
    }

    public bzu() {
        this.f = new Chat(new StandardChatAPI());
    }

    public boolean d(String var1) {
        this.l();
        this.h = false;
        this.c = var1;
        return this.f(var1);
    }

    public boolean l() {
        if (this.i == bzw.d || this.i == bzw.c) {
            ErrorCode var1 = this.f.disconnect();
            if (ErrorCode.failed(var1)) {
                String var2 = ErrorCode.getString(var1);
                this.h(String.format("Error disconnecting: %s", var2));
                return false;
            }

            this.q();
        } else if (this.i == bzw.e) {
            this.q();
        }

        return this.m();
    }

    protected boolean f(String var1) {
        if (this.g) {
            return false;
        } else {
            ErrorCode var2 = this.f.initialize(var1, false);
            if (ErrorCode.failed(var2)) {
                String var3 = ErrorCode.getString(var2);
                this.h(String.format("Error initializing chat: %s", var3));
                this.q();
                return false;
            } else {
                this.g = true;
                this.f.setChatCallbacks(this);
                this.i = bzw.b;
                return true;
            }
        }
    }

    protected boolean m() {
        if (this.g) {
            ErrorCode var1 = this.f.shutdown();
            if (ErrorCode.failed(var1)) {
                String var2 = ErrorCode.getString(var1);
                this.h(String.format("Error shutting down chat: %s", var2));
                return false;
            }
        }

        this.i = bzw.a;
        this.g = false;
        this.t();
        this.f.setChatCallbacks(null);
        return true;
    }

    public void n() {
        if (this.g) {
            ErrorCode var1 = this.f.flushEvents();
            if (ErrorCode.failed(var1)) {
                String var2 = ErrorCode.getString(var1);
                this.h(String.format("Error flushing chat events: %s", var2));
            }

            switch (this.i) {
                case a:
                case c:
                case d:
                default:
                    break;
                case b:
                    if (this.h) {
                        var1 = this.f.connectAnonymous();
                    } else {
                        var1 = this.f.connect(this.c, this.j.data);
                    }

                    if (ErrorCode.failed(var1)) {
                        String var4 = ErrorCode.getString(var1);
                        this.h(String.format("Error connecting: %s", var4));
                        this.m();
                        this.q();
                    } else {
                        this.i = bzw.c;
                        this.r();
                    }
                    break;
                case e:
                    this.l();
            }
        }
    }

    public boolean g(String var1) {
        if (this.i != bzw.d) {
            return false;
        } else {
            ErrorCode var2 = this.f.sendMessage(var1);
            if (ErrorCode.failed(var2)) {
                String var3 = ErrorCode.getString(var2);
                this.h(String.format("Error sending chat message: %s", var3));
                return false;
            } else {
                return true;
            }
        }
    }

    public void o() {
        this.l.clear();

        try {
            if (this.a != null) {
                this.a.f();
            }
        } catch (Exception var2) {
            this.h(var2.toString());
        }
    }

    protected void p() {
        try {
            if (this.a != null) {
                this.a.d();
            }
        } catch (Exception var2) {
            this.h(var2.toString());
        }
    }

    protected void q() {
        try {
            if (this.a != null) {
                this.a.e();
            }
        } catch (Exception var2) {
            this.h(var2.toString());
        }
    }

    protected void r() {
    }

    protected void s() {
    }

    protected void t() {
    }

    protected void h(String var1) {
        p.error(cae.a, "[Chat controller] {}", var1);
    }
}

