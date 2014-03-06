package net.minecraft.client.twitch;

import com.google.common.collect.Lists;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import tv.twitch.ErrorCode;
import tv.twitch.chat.ChatBadgeData;
import tv.twitch.chat.ChatChannelInfo;
import tv.twitch.chat.ChatEvent;
import tv.twitch.chat.ChatRawMessage;
import tv.twitch.chat.ChatTokenizedMessage;
import tv.twitch.chat.ChatUserInfo;
import tv.twitch.chat.IChatChannelListener;

@Environment(EnvType.CLIENT)
public class TwitchChat__ChannelListener implements IChatChannelListener {
    protected String channel;
    protected boolean f_80797563;
    protected TwitchChat__ChannelState channelState;
    protected List f_56073723;
    protected LinkedList rawMessages;
    protected LinkedList tokenizedMessages;
    protected ChatBadgeData badgeData;

    public TwitchChat__ChannelListener(TwitchChat var1, String var2) {
        this.f_68615519 = var1;
        this.channel = null;
        this.f_80797563 = false;
        this.channelState = TwitchChat__ChannelState.CREATED;
        this.f_56073723 = Lists.newArrayList();
        this.rawMessages = new LinkedList();
        this.tokenizedMessages = new LinkedList();
        this.badgeData = null;
        this.channel = var2;
    }

    public TwitchChat__ChannelState getState() {
        return this.channelState;
    }

    public boolean connect(boolean var1) {
        this.f_80797563 = var1;
        ErrorCode var2 = ErrorCode.TTV_EC_SUCCESS;
        if (var1) {
            var2 = this.f_68615519.chat.connectAnonymous(this.channel, this);
        } else {
            var2 = this.f_68615519.chat.connect(this.channel, this.f_68615519.userName, this.f_68615519.authToken.data, this);
        }

        if (ErrorCode.failed(var2)) {
            String var3 = ErrorCode.getString(var2);
            this.f_68615519.error(String.format("Error connecting: %s", var3));
            this.leftChannelCallback(this.channel);
            return false;
        } else {
            this.setChannelState(TwitchChat__ChannelState.CONNECTING);
            this.downloadBadgeData();
            return true;
        }
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public boolean disconnect() {
        switch (this.channelState) {
            case CONNECTED:
            case CONNECTING:
                ErrorCode var1 = this.f_68615519.chat.disconnect(this.channel);
                if (ErrorCode.failed(var1)) {
                    String var2 = ErrorCode.getString(var1);
                    this.f_68615519.error(String.format("Error disconnecting: %s", var2));
                    return false;
                }

                this.setChannelState(TwitchChat__ChannelState.DISCONNECTING);
                return true;
            case CREATED:
            case DISCONNECTED:
            case DISCONNECTING:
            default:
                return false;
        }
    }

    protected void setChannelState(TwitchChat__ChannelState var1) {
        if (var1 != this.channelState) {
            this.channelState = var1;
        }
    }

    public void clearChat(String var1) {
        if (this.f_68615519.tokenization == TwitchChat__Tokenization.NONE) {
            this.rawMessages.clear();
            this.tokenizedMessages.clear();
        } else {
            if (this.rawMessages.size() > 0) {
                ListIterator var2 = this.rawMessages.listIterator();

                while (var2.hasNext()) {
                    ChatRawMessage var3 = (ChatRawMessage)var2.next();
                    if (var3.userName.equals(var1)) {
                        var2.remove();
                    }
                }
            }

            if (this.tokenizedMessages.size() > 0) {
                ListIterator var5 = this.tokenizedMessages.listIterator();

                while (var5.hasNext()) {
                    ChatTokenizedMessage var6 = (ChatTokenizedMessage)var5.next();
                    if (var6.displayName.equals(var1)) {
                        var5.remove();
                    }
                }
            }
        }

        try {
            if (this.f_68615519.listener != null) {
                this.f_68615519.listener.chatCleared(this.channel, var1);
            }
        } catch (Exception var4) {
            this.f_68615519.error(var4.toString());
        }
    }

    public boolean sendMessage(String var1) {
        if (this.channelState != TwitchChat__ChannelState.CONNECTED) {
            return false;
        } else {
            ErrorCode var2 = this.f_68615519.chat.sendMessage(this.channel, var1);
            if (ErrorCode.failed(var2)) {
                String var3 = ErrorCode.getString(var2);
                this.f_68615519.error(String.format("Error sending chat message: %s", var3));
                return false;
            } else {
                return true;
            }
        }
    }

    protected void downloadBadgeData() {
        if (this.f_68615519.tokenization != TwitchChat__Tokenization.NONE) {
            if (this.badgeData == null) {
                ErrorCode var1 = this.f_68615519.chat.downloadBadgeData(this.channel);
                if (ErrorCode.failed(var1)) {
                    String var2 = ErrorCode.getString(var1);
                    this.f_68615519.error(String.format("Error trying to download badge data: %s", var2));
                }
            }
        }
    }

    protected void prepareBadgeData() {
        if (this.badgeData == null) {
            this.badgeData = new ChatBadgeData();
            ErrorCode var1 = this.f_68615519.chat.getBadgeData(this.channel, this.badgeData);
            if (ErrorCode.succeeded(var1)) {
                try {
                    if (this.f_68615519.listener != null) {
                        this.f_68615519.listener.m_08632131(this.channel);
                    }
                } catch (Exception var3) {
                    this.f_68615519.error(var3.toString());
                }
            } else {
                this.f_68615519.error("Error preparing badge data: " + ErrorCode.getString(var1));
            }
        }
    }

    protected void clearBadgeData() {
        if (this.badgeData != null) {
            ErrorCode var1 = this.f_68615519.chat.clearBadgeData(this.channel);
            if (ErrorCode.succeeded(var1)) {
                this.badgeData = null;

                try {
                    if (this.f_68615519.listener != null) {
                        this.f_68615519.listener.m_08272028(this.channel);
                    }
                } catch (Exception var3) {
                    this.f_68615519.error(var3.toString());
                }
            } else {
                this.f_68615519.error("Error releasing badge data: " + ErrorCode.getString(var1));
            }
        }
    }

    protected void joinedChannelCallback(String var1) {
        try {
            if (this.f_68615519.listener != null) {
                this.f_68615519.listener.joinedChannel(var1);
            }
        } catch (Exception var3) {
            this.f_68615519.error(var3.toString());
        }
    }

    protected void leftChannelCallback(String var1) {
        try {
            if (this.f_68615519.listener != null) {
                this.f_68615519.listener.leftChannel(var1);
            }
        } catch (Exception var3) {
            this.f_68615519.error(var3.toString());
        }
    }

    private void leftChannelCallback() {
        if (this.channelState != TwitchChat__ChannelState.DISCONNECTED) {
            this.setChannelState(TwitchChat__ChannelState.DISCONNECTED);
            this.leftChannelCallback(this.channel);
            this.clearBadgeData();
        }
    }

    @Override
    public void chatStatusCallback(String var1, ErrorCode var2) {
        if (!ErrorCode.succeeded(var2)) {
            this.f_68615519.channelListeners.remove(var1);
            this.leftChannelCallback();
        }
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public void chatChannelMembershipCallback(String var1, ChatEvent var2, ChatChannelInfo var3) {
        switch (var2) {
            case TTV_CHAT_JOINED_CHANNEL:
                this.setChannelState(TwitchChat__ChannelState.CONNECTED);
                this.joinedChannelCallback(var1);
                break;
            case TTV_CHAT_LEFT_CHANNEL:
                this.leftChannelCallback();
        }
    }

    @Override
    public void chatChannelUserChangeCallback(String var1, ChatUserInfo[] var2, ChatUserInfo[] var3, ChatUserInfo[] var4) {
        for (int var5 = 0; var5 < var3.length; var5++) {
            int var6 = this.f_56073723.indexOf(var3[var5]);
            if (var6 >= 0) {
                this.f_56073723.remove(var6);
            }
        }

        for (int var8 = 0; var8 < var4.length; var8++) {
            int var10 = this.f_56073723.indexOf(var4[var8]);
            if (var10 >= 0) {
                this.f_56073723.remove(var10);
            }

            this.f_56073723.add(var4[var8]);
        }

        for (int var9 = 0; var9 < var2.length; var9++) {
            this.f_56073723.add(var2[var9]);
        }

        try {
            if (this.f_68615519.listener != null) {
                this.f_68615519.listener.chatChannelUserChangeCallback(this.channel, var2, var3, var4);
            }
        } catch (Exception var7) {
            this.f_68615519.error(var7.toString());
        }
    }

    @Override
    public void chatChannelRawMessageCallback(String var1, ChatRawMessage[] var2) {
        for (int var3 = 0; var3 < var2.length; var3++) {
            this.rawMessages.addLast(var2[var3]);
        }

        try {
            if (this.f_68615519.listener != null) {
                this.f_68615519.listener.m_12574327(this.channel, var2);
            }
        } catch (Exception var4) {
            this.f_68615519.error(var4.toString());
        }

        while (this.rawMessages.size() > this.f_68615519.f_36636833) {
            this.rawMessages.removeFirst();
        }
    }

    @Override
    public void chatChannelTokenizedMessageCallback(String var1, ChatTokenizedMessage[] var2) {
        for (int var3 = 0; var3 < var2.length; var3++) {
            this.tokenizedMessages.addLast(var2[var3]);
        }

        try {
            if (this.f_68615519.listener != null) {
                this.f_68615519.listener.m_36439368(this.channel, var2);
            }
        } catch (Exception var4) {
            this.f_68615519.error(var4.toString());
        }

        while (this.tokenizedMessages.size() > this.f_68615519.f_36636833) {
            this.tokenizedMessages.removeFirst();
        }
    }

    @Override
    public void chatClearCallback(String var1, String var2) {
        this.clearChat(var2);
    }

    @Override
    public void chatBadgeDataDownloadCallback(String var1, ErrorCode var2) {
        if (ErrorCode.succeeded(var2)) {
            this.prepareBadgeData();
        }
    }
}

