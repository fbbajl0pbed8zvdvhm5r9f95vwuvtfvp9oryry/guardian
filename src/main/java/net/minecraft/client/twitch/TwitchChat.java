package net.minecraft.client.twitch;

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
public class TwitchChat implements IChatCallbacks {
    private static final Logger LOGGER = LogManager.getLogger();
    protected TwitchChat__Listener listener = null;
    protected String userName = "";
    protected String f_1390588 = "";
    protected String f_1978774 = "";
    protected String f_6107685 = "";
    protected Chat chat = null;
    protected boolean f_0082588 = false;
    protected boolean f_8125812 = false;
    protected TwitchChat__ChannelState f_8186354 = TwitchChat__ChannelState.f_2779556;
    protected AuthToken authToken = new AuthToken();
    protected List f_5250160 = Lists.newArrayList();
    protected LinkedList f_4740035 = new LinkedList();
    protected int f_9201714 = 128;
    protected boolean f_4535017 = false;
    protected boolean f_5187920 = false;

    @Override
    public void chatStatusCallback(ErrorCode var1) {
        if (!ErrorCode.succeeded(var1)) {
            this.f_8186354 = TwitchChat__ChannelState.DISCONNECTED;
        }
    }

    @Override
    public void chatChannelMembershipCallback(ChatEvent var1, ChatChannelInfo var2) {
        switch (var1) {
            case TTV_CHAT_JOINED_CHANNEL:
                this.f_8186354 = TwitchChat__ChannelState.CONNECTED;
                this.m_9636830();
                break;
            case TTV_CHAT_LEFT_CHANNEL:
                this.f_8186354 = TwitchChat__ChannelState.DISCONNECTED;
        }
    }

    @Override
    public void chatChannelUserChangeCallback(ChatUserList var1, ChatUserList var2, ChatUserList var3) {
        for (int var4 = 0; var4 < var2.userList.length; var4++) {
            int var5 = this.f_5250160.indexOf(var2.userList[var4]);
            if (var5 >= 0) {
                this.f_5250160.remove(var5);
            }
        }

        for (int var7 = 0; var7 < var3.userList.length; var7++) {
            int var9 = this.f_5250160.indexOf(var3.userList[var7]);
            if (var9 >= 0) {
                this.f_5250160.remove(var9);
            }

            this.f_5250160.add(var3.userList[var7]);
        }

        for (int var8 = 0; var8 < var1.userList.length; var8++) {
            this.f_5250160.add(var1.userList[var8]);
        }

        try {
            if (this.listener != null) {
                this.listener.m_3369385(var1.userList, var2.userList, var3.userList);
            }
        } catch (Exception var6) {
            this.error(var6.toString());
        }
    }

    @Override
    public void chatQueryChannelUsersCallback(ChatUserList var1) {
    }

    @Override
    public void chatChannelMessageCallback(ChatMessageList var1) {
        for (int var2 = 0; var2 < var1.messageList.length; var2++) {
            this.f_4740035.addLast(var1.messageList[var2]);
        }

        try {
            if (this.listener != null) {
                this.listener.m_4514519(var1.messageList);
            }
        } catch (Exception var3) {
            this.error(var3.toString());
        }

        while (this.f_4740035.size() > this.f_9201714) {
            this.f_4740035.removeFirst();
        }
    }

    @Override
    public void chatClearCallback(String var1) {
        this.m_6366538();
    }

    @Override
    public void emoticonDataDownloadCallback(ErrorCode var1) {
        if (ErrorCode.succeeded(var1)) {
            this.m_4173772();
        }
    }

    @Override
    public void chatChannelTokenizedMessageCallback(ChatTokenizedMessage[] var1) {
    }

    public void setListener(TwitchChat__Listener var1) {
        this.listener = var1;
    }

    public boolean m_6205318() {
        return this.f_8186354 == TwitchChat__ChannelState.CONNECTED;
    }

    public void setAuthToken(AuthToken var1) {
        this.authToken = var1;
    }

    public void m_5028497(String var1) {
        this.f_1978774 = var1;
    }

    public void setUserName(String var1) {
        this.userName = var1;
    }

    public TwitchChat__ChannelState getChannelState() {
        return this.f_8186354;
    }

    public TwitchChat() {
        this.chat = new Chat(new StandardChatAPI());
    }

    public boolean connectChannel(String var1) {
        this.m_0340763();
        this.f_8125812 = false;
        this.f_1390588 = var1;
        return this.m_8915250(var1);
    }

    public boolean m_0340763() {
        if (this.f_8186354 == TwitchChat__ChannelState.CONNECTED || this.f_8186354 == TwitchChat__ChannelState.CONNECTING) {
            ErrorCode var1 = this.chat.disconnect();
            if (ErrorCode.failed(var1)) {
                String var2 = ErrorCode.getString(var1);
                this.error(String.format("Error disconnecting: %s", var2));
                return false;
            }

            this.m_3102626();
        } else if (this.f_8186354 == TwitchChat__ChannelState.DISCONNECTED) {
            this.m_3102626();
        }

        return this.m_7988517();
    }

    protected boolean m_8915250(String var1) {
        if (this.f_0082588) {
            return false;
        } else {
            ErrorCode var2 = this.chat.initialize(var1, false);
            if (ErrorCode.failed(var2)) {
                String var3 = ErrorCode.getString(var2);
                this.error(String.format("Error initializing chat: %s", var3));
                this.m_3102626();
                return false;
            } else {
                this.f_0082588 = true;
                this.chat.setChatCallbacks(this);
                this.f_8186354 = TwitchChat__ChannelState.f_2517828;
                return true;
            }
        }
    }

    protected boolean m_7988517() {
        if (this.f_0082588) {
            ErrorCode var1 = this.chat.shutdown();
            if (ErrorCode.failed(var1)) {
                String var2 = ErrorCode.getString(var1);
                this.error(String.format("Error shutting down chat: %s", var2));
                return false;
            }
        }

        this.f_8186354 = TwitchChat__ChannelState.f_2779556;
        this.f_0082588 = false;
        this.m_9573757();
        this.chat.setChatCallbacks(null);
        return true;
    }

    public void update() {
        if (this.f_0082588) {
            ErrorCode var1 = this.chat.flushEvents();
            if (ErrorCode.failed(var1)) {
                String var2 = ErrorCode.getString(var1);
                this.error(String.format("Error flushing chat events: %s", var2));
            }

            switch (this.f_8186354) {
                case f_2779556:
                case CONNECTING:
                case CONNECTED:
                default:
                    break;
                case f_2517828:
                    if (this.f_8125812) {
                        var1 = this.chat.connectAnonymous();
                    } else {
                        var1 = this.chat.connect(this.f_1390588, this.authToken.data);
                    }

                    if (ErrorCode.failed(var1)) {
                        String var4 = ErrorCode.getString(var1);
                        this.error(String.format("Error connecting: %s", var4));
                        this.m_7988517();
                        this.m_3102626();
                    } else {
                        this.f_8186354 = TwitchChat__ChannelState.CONNECTING;
                        this.m_8315139();
                    }
                    break;
                case DISCONNECTED:
                    this.m_0340763();
            }
        }
    }

    public boolean m_9568383(String var1) {
        if (this.f_8186354 != TwitchChat__ChannelState.CONNECTED) {
            return false;
        } else {
            ErrorCode var2 = this.chat.sendMessage(var1);
            if (ErrorCode.failed(var2)) {
                String var3 = ErrorCode.getString(var2);
                this.error(String.format("Error sending chat message: %s", var3));
                return false;
            } else {
                return true;
            }
        }
    }

    public void m_6366538() {
        this.f_4740035.clear();

        try {
            if (this.listener != null) {
                this.listener.m_6242895();
            }
        } catch (Exception var2) {
            this.error(var2.toString());
        }
    }

    protected void m_9636830() {
        try {
            if (this.listener != null) {
                this.listener.m_3048532();
            }
        } catch (Exception var2) {
            this.error(var2.toString());
        }
    }

    protected void m_3102626() {
        try {
            if (this.listener != null) {
                this.listener.m_6864119();
            }
        } catch (Exception var2) {
            this.error(var2.toString());
        }
    }

    protected void m_8315139() {
    }

    protected void m_4173772() {
    }

    protected void m_9573757() {
    }

    protected void error(String var1) {
        LOGGER.error(Twitch.MARKER, "[Chat controller] {}", var1);
    }
}

