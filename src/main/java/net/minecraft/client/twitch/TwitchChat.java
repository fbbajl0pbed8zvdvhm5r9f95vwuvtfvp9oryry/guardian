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
    protected String f_03450325 = "";
    protected String f_47002711 = "";
    protected String f_80427138 = "";
    protected Chat chat = null;
    protected boolean f_63630880 = false;
    protected boolean f_31117490 = false;
    protected TwitchChat__ChannelState f_95251979 = TwitchChat__ChannelState.UNINITIALIZED;
    protected AuthToken authToken = new AuthToken();
    protected List f_58118708 = Lists.newArrayList();
    protected LinkedList f_15095875 = new LinkedList();
    protected int f_36636833 = 128;
    protected boolean f_65589093 = false;
    protected boolean f_02040591 = false;

    @Override
    public void chatStatusCallback(ErrorCode var1) {
        if (!ErrorCode.succeeded(var1)) {
            this.f_95251979 = TwitchChat__ChannelState.DISCONNECTED;
        }
    }

    @Override
    public void chatChannelMembershipCallback(ChatEvent var1, ChatChannelInfo var2) {
        switch (var1) {
            case TTV_CHAT_JOINED_CHANNEL:
                this.f_95251979 = TwitchChat__ChannelState.CONNECTED;
                this.m_74616882();
                break;
            case TTV_CHAT_LEFT_CHANNEL:
                this.f_95251979 = TwitchChat__ChannelState.DISCONNECTED;
        }
    }

    @Override
    public void chatChannelUserChangeCallback(ChatUserList var1, ChatUserList var2, ChatUserList var3) {
        for (int var4 = 0; var4 < var2.userList.length; var4++) {
            int var5 = this.f_58118708.indexOf(var2.userList[var4]);
            if (var5 >= 0) {
                this.f_58118708.remove(var5);
            }
        }

        for (int var7 = 0; var7 < var3.userList.length; var7++) {
            int var9 = this.f_58118708.indexOf(var3.userList[var7]);
            if (var9 >= 0) {
                this.f_58118708.remove(var9);
            }

            this.f_58118708.add(var3.userList[var7]);
        }

        for (int var8 = 0; var8 < var1.userList.length; var8++) {
            this.f_58118708.add(var1.userList[var8]);
        }

        try {
            if (this.listener != null) {
                this.listener.m_89307965(var1.userList, var2.userList, var3.userList);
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
            this.f_15095875.addLast(var1.messageList[var2]);
        }

        try {
            if (this.listener != null) {
                this.listener.m_33464417(var1.messageList);
            }
        } catch (Exception var3) {
            this.error(var3.toString());
        }

        while (this.f_15095875.size() > this.f_36636833) {
            this.f_15095875.removeFirst();
        }
    }

    @Override
    public void chatClearCallback(String var1) {
        this.m_05750785();
    }

    @Override
    public void emoticonDataDownloadCallback(ErrorCode var1) {
        if (ErrorCode.succeeded(var1)) {
            this.m_79475836();
        }
    }

    @Override
    public void chatChannelTokenizedMessageCallback(ChatTokenizedMessage[] var1) {
    }

    public void setListener(TwitchChat__Listener var1) {
        this.listener = var1;
    }

    public boolean m_88062634() {
        return this.f_95251979 == TwitchChat__ChannelState.CONNECTED;
    }

    public void setAuthToken(AuthToken var1) {
        this.authToken = var1;
    }

    public void m_10249476(String var1) {
        this.f_47002711 = var1;
    }

    public void setUserName(String var1) {
        this.userName = var1;
    }

    public TwitchChat__ChannelState getChannelState() {
        return this.f_95251979;
    }

    public TwitchChat() {
        this.chat = new Chat(new StandardChatAPI());
    }

    public boolean connectChannel(String var1) {
        this.m_09179912();
        this.f_31117490 = false;
        this.f_03450325 = var1;
        return this.m_44011575(var1);
    }

    public boolean m_09179912() {
        if (this.f_95251979 == TwitchChat__ChannelState.CONNECTED || this.f_95251979 == TwitchChat__ChannelState.CONNECTING) {
            ErrorCode var1 = this.chat.disconnect();
            if (ErrorCode.failed(var1)) {
                String var2 = ErrorCode.getString(var1);
                this.error(String.format("Error disconnecting: %s", var2));
                return false;
            }

            this.m_18701802();
        } else if (this.f_95251979 == TwitchChat__ChannelState.DISCONNECTED) {
            this.m_18701802();
        }

        return this.m_11176461();
    }

    protected boolean m_44011575(String var1) {
        if (this.f_63630880) {
            return false;
        } else {
            ErrorCode var2 = this.chat.initialize(var1, false);
            if (ErrorCode.failed(var2)) {
                String var3 = ErrorCode.getString(var2);
                this.error(String.format("Error initializing chat: %s", var3));
                this.m_18701802();
                return false;
            } else {
                this.f_63630880 = true;
                this.chat.setChatCallbacks(this);
                this.f_95251979 = TwitchChat__ChannelState.INITIALIZED;
                return true;
            }
        }
    }

    protected boolean m_11176461() {
        if (this.f_63630880) {
            ErrorCode var1 = this.chat.shutdown();
            if (ErrorCode.failed(var1)) {
                String var2 = ErrorCode.getString(var1);
                this.error(String.format("Error shutting down chat: %s", var2));
                return false;
            }
        }

        this.f_95251979 = TwitchChat__ChannelState.UNINITIALIZED;
        this.f_63630880 = false;
        this.m_36028021();
        this.chat.setChatCallbacks(null);
        return true;
    }

    public void update() {
        if (this.f_63630880) {
            ErrorCode var1 = this.chat.flushEvents();
            if (ErrorCode.failed(var1)) {
                String var2 = ErrorCode.getString(var1);
                this.error(String.format("Error flushing chat events: %s", var2));
            }

            switch (this.f_95251979) {
                case UNINITIALIZED:
                case CONNECTING:
                case CONNECTED:
                default:
                    break;
                case INITIALIZED:
                    if (this.f_31117490) {
                        var1 = this.chat.connectAnonymous();
                    } else {
                        var1 = this.chat.connect(this.f_03450325, this.authToken.data);
                    }

                    if (ErrorCode.failed(var1)) {
                        String var4 = ErrorCode.getString(var1);
                        this.error(String.format("Error connecting: %s", var4));
                        this.m_11176461();
                        this.m_18701802();
                    } else {
                        this.f_95251979 = TwitchChat__ChannelState.CONNECTING;
                        this.m_02021532();
                    }
                    break;
                case DISCONNECTED:
                    this.m_09179912();
            }
        }
    }

    public boolean m_74959813(String var1) {
        if (this.f_95251979 != TwitchChat__ChannelState.CONNECTED) {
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

    public void m_05750785() {
        this.f_15095875.clear();

        try {
            if (this.listener != null) {
                this.listener.m_26597290();
            }
        } catch (Exception var2) {
            this.error(var2.toString());
        }
    }

    protected void m_74616882() {
        try {
            if (this.listener != null) {
                this.listener.m_65661045();
            }
        } catch (Exception var2) {
            this.error(var2.toString());
        }
    }

    protected void m_18701802() {
        try {
            if (this.listener != null) {
                this.listener.m_94130900();
            }
        } catch (Exception var2) {
            this.error(var2.toString());
        }
    }

    protected void m_02021532() {
    }

    protected void m_79475836() {
    }

    protected void m_36028021() {
    }

    protected void error(String var1) {
        LOGGER.error(Twitch.MARKER, "[Chat controller] {}", var1);
    }
}

