package net.minecraft.client.twitch;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1925;
import net.minecraft.client.class_1926;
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
public class Twitch implements IChatCallbacks {
    private static final Logger LOGGER = LogManager.getLogger();
    protected class_1926 field_8278 = null;
    protected String username = "";
    protected String field_8280 = "";
    protected String clientId = "";
    protected String field_8282 = "";
    protected Chat chat = null;
    protected boolean field_8284 = false;
    protected boolean field_8285 = false;
    protected class_1925 field_8286 = class_1925.UNINITIALIZED;
    protected AuthToken authToken = new AuthToken();
    protected List field_8288 = new ArrayList();
    protected LinkedList field_8289 = new LinkedList();
    protected int field_8290 = 128;
    protected boolean field_8291 = false;
    protected boolean field_8292 = false;

    @Override
    public void chatStatusCallback(ErrorCode var1) {
        if (!ErrorCode.succeeded(var1)) {
            this.field_8286 = class_1925.DISCONNECTED;
        }
    }

    @Override
    public void chatChannelMembershipCallback(ChatEvent var1, ChatChannelInfo var2) {
        switch (var1) {
            case TTV_CHAT_JOINED_CHANNEL:
                this.field_8286 = class_1925.CONNECTED;
                this.method_7214();
                break;
            case TTV_CHAT_LEFT_CHANNEL:
                this.field_8286 = class_1925.DISCONNECTED;
        }
    }

    @Override
    public void chatChannelUserChangeCallback(ChatUserList var1, ChatUserList var2, ChatUserList var3) {
        for (int var4 = 0; var4 < var2.userList.length; var4++) {
            int var5 = this.field_8288.indexOf(var2.userList[var4]);
            if (var5 >= 0) {
                this.field_8288.remove(var5);
            }
        }

        for (int var7 = 0; var7 < var3.userList.length; var7++) {
            int var9 = this.field_8288.indexOf(var3.userList[var7]);
            if (var9 >= 0) {
                this.field_8288.remove(var9);
            }

            this.field_8288.add(var3.userList[var7]);
        }

        for (int var8 = 0; var8 < var1.userList.length; var8++) {
            this.field_8288.add(var1.userList[var8]);
        }

        try {
            if (this.field_8278 != null) {
                this.field_8278.method_7220(var1.userList, var2.userList, var3.userList);
            }
        } catch (Exception var6) {
            this.logError(var6.toString());
        }
    }

    @Override
    public void chatQueryChannelUsersCallback(ChatUserList var1) {
    }

    @Override
    public void chatChannelMessageCallback(ChatMessageList var1) {
        for (int var2 = 0; var2 < var1.messageList.length; var2++) {
            this.field_8289.addLast(var1.messageList[var2]);
        }

        try {
            if (this.field_8278 != null) {
                this.field_8278.method_7219(var1.messageList);
            }
        } catch (Exception var3) {
            this.logError(var3.toString());
        }

        while (this.field_8289.size() > this.field_8290) {
            this.field_8289.removeFirst();
        }
    }

    @Override
    public void chatClearCallback(String var1) {
        this.method_7213();
    }

    @Override
    public void emoticonDataDownloadCallback(ErrorCode var1) {
        if (ErrorCode.succeeded(var1)) {
            this.method_7217();
        }
    }

    @Override
    public void chatChannelTokenizedMessageCallback(ChatTokenizedMessage[] var1) {
    }

    public void method_7200(class_1926 var1) {
        this.field_8278 = var1;
    }

    public boolean method_7203() {
        return this.field_8286 == class_1925.CONNECTED;
    }

    public void setAuthToken(AuthToken var1) {
        this.authToken = var1;
    }

    public void setClientId(String var1) {
        this.clientId = var1;
    }

    public void setUsername(String var1) {
        this.username = var1;
    }

    public class_1925 method_7209() {
        return this.field_8286;
    }

    public Twitch() {
        this.chat = new Chat(new StandardChatAPI());
    }

    public boolean method_7205(String var1) {
        this.method_7210();
        this.field_8285 = false;
        this.field_8280 = var1;
        return this.method_7206(var1);
    }

    public boolean method_7210() {
        if (this.field_8286 == class_1925.CONNECTED || this.field_8286 == class_1925.CONNECTING) {
            ErrorCode var1 = this.chat.disconnect();
            if (ErrorCode.failed(var1)) {
                String var2 = ErrorCode.getString(var1);
                this.logError(String.format("Error disconnecting: %s", var2));
                return false;
            }

            this.method_7215();
        } else if (this.field_8286 == class_1925.DISCONNECTED) {
            this.method_7215();
        }

        return this.stopChat();
    }

    protected boolean method_7206(String var1) {
        if (this.field_8284) {
            return false;
        } else {
            ErrorCode var2 = this.chat.initialize(var1, false);
            if (ErrorCode.failed(var2)) {
                String var3 = ErrorCode.getString(var2);
                this.logError(String.format("Error initializing chat: %s", var3));
                this.method_7215();
                return false;
            } else {
                this.field_8284 = true;
                this.chat.setChatCallbacks(this);
                this.field_8286 = class_1925.INITIALIZED;
                return true;
            }
        }
    }

    protected boolean stopChat() {
        if (this.field_8284) {
            ErrorCode var1 = this.chat.shutdown();
            if (ErrorCode.failed(var1)) {
                String var2 = ErrorCode.getString(var1);
                this.logError(String.format("Error shutting down chat: %s", var2));
                return false;
            }
        }

        this.field_8286 = class_1925.UNINITIALIZED;
        this.field_8284 = false;
        this.clearEmoticonData();
        this.chat.setChatCallbacks(null);
        return true;
    }

    public void flushChatEvents() {
        if (this.field_8284) {
            ErrorCode var1 = this.chat.flushEvents();
            if (ErrorCode.failed(var1)) {
                String var2 = ErrorCode.getString(var1);
                this.logError(String.format("Error flushing chat events: %s", var2));
            }

            switch (this.field_8286) {
                case UNINITIALIZED:
                case CONNECTING:
                case CONNECTED:
                default:
                    break;
                case INITIALIZED:
                    if (this.field_8285) {
                        var1 = this.chat.connectAnonymous();
                    } else {
                        var1 = this.chat.connect(this.field_8280, this.authToken.data);
                    }

                    if (ErrorCode.failed(var1)) {
                        String var4 = ErrorCode.getString(var1);
                        this.logError(String.format("Error connecting: %s", var4));
                        this.stopChat();
                        this.method_7215();
                    } else {
                        this.field_8286 = class_1925.CONNECTING;
                        this.method_7216();
                    }
                    break;
                case DISCONNECTED:
                    this.method_7210();
            }
        }
    }

    public boolean method_7207(String var1) {
        if (this.field_8286 != class_1925.CONNECTED) {
            return false;
        } else {
            ErrorCode var2 = this.chat.sendMessage(var1);
            if (ErrorCode.failed(var2)) {
                String var3 = ErrorCode.getString(var2);
                this.logError(String.format("Error sending chat message: %s", var3));
                return false;
            } else {
                return true;
            }
        }
    }

    public void method_7213() {
        this.field_8289.clear();

        try {
            if (this.field_8278 != null) {
                this.field_8278.method_7223();
            }
        } catch (Exception var2) {
            this.logError(var2.toString());
        }
    }

    protected void method_7214() {
        try {
            if (this.field_8278 != null) {
                this.field_8278.method_7221();
            }
        } catch (Exception var2) {
            this.logError(var2.toString());
        }
    }

    protected void method_7215() {
        try {
            if (this.field_8278 != null) {
                this.field_8278.method_7222();
            }
        } catch (Exception var2) {
            this.logError(var2.toString());
        }
    }

    protected void method_7216() {
    }

    protected void method_7217() {
    }

    protected void clearEmoticonData() {
    }

    protected void logError(String var1) {
        LOGGER.error(TwitchAuth.streamMarker, "[Chat controller] {}", var1);
    }
}

