package net.minecraft.client.twitch;

import com.google.common.collect.Lists;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import tv.twitch.AuthToken;
import tv.twitch.Core;
import tv.twitch.ErrorCode;
import tv.twitch.StandardCoreAPI;
import tv.twitch.chat.Chat;
import tv.twitch.chat.ChatBadgeData;
import tv.twitch.chat.ChatChannelInfo;
import tv.twitch.chat.ChatEmoticonData;
import tv.twitch.chat.ChatEvent;
import tv.twitch.chat.ChatRawMessage;
import tv.twitch.chat.ChatTokenizationOption;
import tv.twitch.chat.ChatTokenizedMessage;
import tv.twitch.chat.ChatUserInfo;
import tv.twitch.chat.IChatAPIListener;
import tv.twitch.chat.IChatChannelListener;
import tv.twitch.chat.StandardChatAPI;

@Environment(EnvType.CLIENT)
public class TwitchChat {
    private static final Logger LOGGER = LogManager.getLogger();
    protected TwitchChat.Listener listener = null;
    protected String userName = "";
    protected String f_47002711 = "";
    protected String f_80427138 = "";
    protected Core core = null;
    protected Chat chat = null;
    protected TwitchChat.State state = TwitchChat.State.UNINITIALIZED;
    protected AuthToken authToken = new AuthToken();
    protected HashMap<String, TwitchChat.ChannelListener> channelListeners = new HashMap<>();
    protected int f_36636833 = 128;
    protected TwitchChat.Tokenization f_39074795 = TwitchChat.Tokenization.NONE;
    protected TwitchChat.Tokenization tokenization = TwitchChat.Tokenization.NONE;
    protected ChatEmoticonData emoticonData = null;
    protected int f_93526027 = 500;
    protected int f_75330054 = 2000;
    protected IChatAPIListener apiListener = new IChatAPIListener() {
        @Override
        public void chatInitializationCallback(ErrorCode errorCode) {
            if (ErrorCode.succeeded(errorCode)) {
                TwitchChat.this.chat.setMessageFlushInterval(TwitchChat.this.f_93526027);
                TwitchChat.this.chat.setUserChangeEventInterval(TwitchChat.this.f_75330054);
                TwitchChat.this.downloadEmoticonData();
                TwitchChat.this.setState(TwitchChat.State.INITIALIZED);
            } else {
                TwitchChat.this.setState(TwitchChat.State.UNINITIALIZED);
            }

            try {
                if (TwitchChat.this.listener != null) {
                    TwitchChat.this.listener.chatInitializationCallback(errorCode);
                }
            } catch (Exception exception) {
                TwitchChat.this.error(exception.toString());
            }
        }

        @Override
        public void chatShutdownCallback(ErrorCode errorCode) {
            if (ErrorCode.succeeded(errorCode)) {
                ErrorCode errorCode2 = TwitchChat.this.core.shutdown();
                if (ErrorCode.failed(errorCode2)) {
                    String string = ErrorCode.getString(errorCode2);
                    TwitchChat.this.error(String.format("Error shutting down the Twitch sdk: %s", string));
                }

                TwitchChat.this.setState(TwitchChat.State.UNINITIALIZED);
            } else {
                TwitchChat.this.setState(TwitchChat.State.INITIALIZED);
                TwitchChat.this.error(String.format("Error shutting down Twith chat: %s", errorCode));
            }

            try {
                if (TwitchChat.this.listener != null) {
                    TwitchChat.this.listener.chatShutdownCallback(errorCode);
                }
            } catch (Exception exception) {
                TwitchChat.this.error(exception.toString());
            }
        }

        @Override
        public void chatEmoticonDataDownloadCallback(ErrorCode errorCode) {
            if (ErrorCode.succeeded(errorCode)) {
                TwitchChat.this.prepareEmoticonData();
            }
        }
    };

    public void setListener(TwitchChat.Listener listener) {
        this.listener = listener;
    }

    public void setAuthToken(AuthToken authToken) {
        this.authToken = authToken;
    }

    public void m_10249476(String string) {
        this.f_47002711 = string;
    }

    public void setUserName(String string) {
        this.userName = string;
    }

    public TwitchChat.State getState() {
        return this.state;
    }

    public boolean isChannelConnected(String string) {
        if (!this.channelListeners.containsKey(string)) {
            return false;
        }

        TwitchChat.ChannelListener channelListener = this.channelListeners.get(string);
        return channelListener.getState() == TwitchChat.ChannelState.CONNECTED;
    }

    public TwitchChat.ChannelState getChannelState(String string) {
        if (!this.channelListeners.containsKey(string)) {
            return TwitchChat.ChannelState.DISCONNECTED;
        }

        TwitchChat.ChannelListener channelListener = this.channelListeners.get(string);
        return channelListener.getState();
    }

    public TwitchChat() {
        this.core = Core.getInstance();
        if (this.core == null) {
            this.core = new Core(new StandardCoreAPI());
        }

        this.chat = new Chat(new StandardChatAPI());
    }

    public boolean m_11239587() {
        if (this.state != TwitchChat.State.UNINITIALIZED) {
            return false;
        }

        this.setState(TwitchChat.State.INITIALIZING);
        ErrorCode errorCode = this.core.initialize(this.f_47002711, null);
        if (ErrorCode.failed(errorCode)) {
            this.setState(TwitchChat.State.UNINITIALIZED);
            String string = ErrorCode.getString(errorCode);
            this.error(String.format("Error initializing Twitch sdk: %s", string));
            return false;
        }

        this.tokenization = this.f_39074795;
        HashSet<ChatTokenizationOption> hashSet = new HashSet<>();
        switch (this.f_39074795) {
            case NONE:
                hashSet.add(ChatTokenizationOption.TTV_CHAT_TOKENIZATION_OPTION_NONE);
                break;
            case URL:
                hashSet.add(ChatTokenizationOption.TTV_CHAT_TOKENIZATION_OPTION_EMOTICON_URLS);
                break;
            case TEXTURE_ATLAS:
                hashSet.add(ChatTokenizationOption.TTV_CHAT_TOKENIZATION_OPTION_EMOTICON_TEXTURES);
        }

        errorCode = this.chat.initialize(hashSet, this.apiListener);
        if (ErrorCode.failed(errorCode)) {
            this.core.shutdown();
            this.setState(TwitchChat.State.UNINITIALIZED);
            String string2 = ErrorCode.getString(errorCode);
            this.error(String.format("Error initializing Twitch chat: %s", string2));
            return false;
        } else {
            this.setState(TwitchChat.State.INITIALIZED);
            return true;
        }
    }

    public boolean connectChannel(String string) {
        return this.connectChannel(string, false);
    }

    protected boolean connectChannel(String string, boolean bl) {
        if (this.state != TwitchChat.State.INITIALIZED) {
            return false;
        }

        if (this.channelListeners.containsKey(string)) {
            this.error("Already in channel: " + string);
            return false;
        }

        if (string != null && !string.equals("")) {
            TwitchChat.ChannelListener channelListener = new TwitchChat.ChannelListener(string);
            this.channelListeners.put(string, channelListener);
            boolean bl2 = channelListener.connect(bl);
            if (!bl2) {
                this.channelListeners.remove(string);
            }

            return bl2;
        } else {
            return false;
        }
    }

    public boolean disconnectChannel(String string) {
        if (this.state != TwitchChat.State.INITIALIZED) {
            return false;
        } else if (!this.channelListeners.containsKey(string)) {
            this.error("Not in channel: " + string);
            return false;
        } else {
            TwitchChat.ChannelListener channelListener = this.channelListeners.get(string);
            return channelListener.disconnect();
        }
    }

    public boolean m_11176461() {
        if (this.state != TwitchChat.State.INITIALIZED) {
            return false;
        } else {
            ErrorCode errorCode = this.chat.shutdown();
            if (ErrorCode.failed(errorCode)) {
                String string = ErrorCode.getString(errorCode);
                this.error(String.format("Error shutting down chat: %s", string));
                return false;
            } else {
                this.clearEmoticonData();
                this.setState(TwitchChat.State.SHUTTING_DOWN);
                return true;
            }
        }
    }

    public void shutdown() {
        if (this.getState() != TwitchChat.State.UNINITIALIZED) {
            this.m_11176461();
            if (this.getState() == TwitchChat.State.SHUTTING_DOWN) {
                while (this.getState() != TwitchChat.State.UNINITIALIZED) {
                    try {
                        Thread.sleep(200L);
                        this.update();
                    } catch (InterruptedException var2) {
                    }
                }
            }
        }
    }

    public void update() {
        if (this.state != TwitchChat.State.UNINITIALIZED) {
            ErrorCode errorCode = this.chat.flushEvents();
            if (ErrorCode.failed(errorCode)) {
                String string = ErrorCode.getString(errorCode);
                this.error(String.format("Error flushing chat events: %s", string));
            }
        }
    }

    public boolean m_24166999(String string, String string2) {
        if (this.state != TwitchChat.State.INITIALIZED) {
            return false;
        } else if (!this.channelListeners.containsKey(string)) {
            this.error("Not in channel: " + string);
            return false;
        } else {
            TwitchChat.ChannelListener channelListener = this.channelListeners.get(string);
            return channelListener.sendMessage(string2);
        }
    }

    protected void setState(TwitchChat.State state) {
        if (state != this.state) {
            this.state = state;

            try {
                if (this.listener != null) {
                    this.listener.chatStateChanged(state);
                }
            } catch (Exception exception) {
                this.error(exception.toString());
            }
        }
    }

    protected void downloadEmoticonData() {
        if (this.tokenization != TwitchChat.Tokenization.NONE) {
            if (this.emoticonData == null) {
                ErrorCode errorCode = this.chat.downloadEmoticonData();
                if (ErrorCode.failed(errorCode)) {
                    String string = ErrorCode.getString(errorCode);
                    this.error(String.format("Error trying to download emoticon data: %s", string));
                }
            }
        }
    }

    protected void prepareEmoticonData() {
        if (this.emoticonData == null) {
            this.emoticonData = new ChatEmoticonData();
            ErrorCode errorCode = this.chat.getEmoticonData(this.emoticonData);
            if (ErrorCode.succeeded(errorCode)) {
                try {
                    if (this.listener != null) {
                        this.listener.prepareChatEmoticonDataCallback();
                    }
                } catch (Exception exception) {
                    this.error(exception.toString());
                }
            } else {
                this.error("Error preparing emoticon data: " + ErrorCode.getString(errorCode));
            }
        }
    }

    protected void clearEmoticonData() {
        if (this.emoticonData != null) {
            ErrorCode errorCode = this.chat.clearEmoticonData();
            if (ErrorCode.succeeded(errorCode)) {
                this.emoticonData = null;

                try {
                    if (this.listener != null) {
                        this.listener.m_38405326();
                    }
                } catch (Exception exception) {
                    this.error(exception.toString());
                }
            } else {
                this.error("Error clearing emoticon data: " + ErrorCode.getString(errorCode));
            }
        }
    }

    protected void error(String string) {
        LOGGER.error(Twitch.MARKER, "[Chat controller] {}", string);
    }

    @Environment(EnvType.CLIENT)
    public class ChannelListener implements IChatChannelListener {
        protected String channel = null;
        protected boolean f_80797563 = false;
        protected TwitchChat.ChannelState channelState = TwitchChat.ChannelState.CREATED;
        protected List<ChatUserInfo> f_56073723 = Lists.newArrayList();
        protected LinkedList<ChatRawMessage> rawMessages = new LinkedList<>();
        protected LinkedList<ChatTokenizedMessage> tokenizedMessages = new LinkedList<>();
        protected ChatBadgeData badgeData = null;

        public ChannelListener(String string) {
            this.channel = string;
        }

        public TwitchChat.ChannelState getState() {
            return this.channelState;
        }

        public boolean connect(boolean bl) {
            this.f_80797563 = bl;
            ErrorCode errorCode = ErrorCode.TTV_EC_SUCCESS;
            if (bl) {
                errorCode = TwitchChat.this.chat.connectAnonymous(this.channel, this);
            } else {
                errorCode = TwitchChat.this.chat.connect(this.channel, TwitchChat.this.userName, TwitchChat.this.authToken.data, this);
            }

            if (ErrorCode.failed(errorCode)) {
                String string = ErrorCode.getString(errorCode);
                TwitchChat.this.error(String.format("Error connecting: %s", string));
                this.leftChannelCallback(this.channel);
                return false;
            } else {
                this.setChannelState(TwitchChat.ChannelState.CONNECTING);
                this.downloadBadgeData();
                return true;
            }
        }

        public boolean disconnect() {
            switch (this.channelState) {
                case CONNECTED:
                case CONNECTING:
                    ErrorCode errorCode = TwitchChat.this.chat.disconnect(this.channel);
                    if (ErrorCode.failed(errorCode)) {
                        String string = ErrorCode.getString(errorCode);
                        TwitchChat.this.error(String.format("Error disconnecting: %s", string));
                        return false;
                    }

                    this.setChannelState(TwitchChat.ChannelState.DISCONNECTING);
                    return true;
                case CREATED:
                case DISCONNECTED:
                case DISCONNECTING:
                default:
                    return false;
            }
        }

        protected void setChannelState(TwitchChat.ChannelState channelState) {
            if (channelState != this.channelState) {
                this.channelState = channelState;
            }
        }

        public void clearChat(String string) {
            if (TwitchChat.this.tokenization == TwitchChat.Tokenization.NONE) {
                this.rawMessages.clear();
                this.tokenizedMessages.clear();
            } else {
                if (this.rawMessages.size() > 0) {
                    ListIterator<ChatRawMessage> listIterator = this.rawMessages.listIterator();

                    while (listIterator.hasNext()) {
                        ChatRawMessage chatRawMessage = listIterator.next();
                        if (chatRawMessage.userName.equals(string)) {
                            listIterator.remove();
                        }
                    }
                }

                if (this.tokenizedMessages.size() > 0) {
                    ListIterator<ChatTokenizedMessage> listIterator2 = this.tokenizedMessages.listIterator();

                    while (listIterator2.hasNext()) {
                        ChatTokenizedMessage chatTokenizedMessage = listIterator2.next();
                        if (chatTokenizedMessage.displayName.equals(string)) {
                            listIterator2.remove();
                        }
                    }
                }
            }

            try {
                if (TwitchChat.this.listener != null) {
                    TwitchChat.this.listener.chatCleared(this.channel, string);
                }
            } catch (Exception exception) {
                TwitchChat.this.error(exception.toString());
            }
        }

        public boolean sendMessage(String string) {
            if (this.channelState != TwitchChat.ChannelState.CONNECTED) {
                return false;
            } else {
                ErrorCode errorCode = TwitchChat.this.chat.sendMessage(this.channel, string);
                if (ErrorCode.failed(errorCode)) {
                    String string2 = ErrorCode.getString(errorCode);
                    TwitchChat.this.error(String.format("Error sending chat message: %s", string2));
                    return false;
                } else {
                    return true;
                }
            }
        }

        protected void downloadBadgeData() {
            if (TwitchChat.this.tokenization != TwitchChat.Tokenization.NONE) {
                if (this.badgeData == null) {
                    ErrorCode errorCode = TwitchChat.this.chat.downloadBadgeData(this.channel);
                    if (ErrorCode.failed(errorCode)) {
                        String string = ErrorCode.getString(errorCode);
                        TwitchChat.this.error(String.format("Error trying to download badge data: %s", string));
                    }
                }
            }
        }

        protected void prepareBadgeData() {
            if (this.badgeData == null) {
                this.badgeData = new ChatBadgeData();
                ErrorCode errorCode = TwitchChat.this.chat.getBadgeData(this.channel, this.badgeData);
                if (ErrorCode.succeeded(errorCode)) {
                    try {
                        if (TwitchChat.this.listener != null) {
                            TwitchChat.this.listener.m_08632131(this.channel);
                        }
                    } catch (Exception exception) {
                        TwitchChat.this.error(exception.toString());
                    }
                } else {
                    TwitchChat.this.error("Error preparing badge data: " + ErrorCode.getString(errorCode));
                }
            }
        }

        protected void clearBadgeData() {
            if (this.badgeData != null) {
                ErrorCode errorCode = TwitchChat.this.chat.clearBadgeData(this.channel);
                if (ErrorCode.succeeded(errorCode)) {
                    this.badgeData = null;

                    try {
                        if (TwitchChat.this.listener != null) {
                            TwitchChat.this.listener.m_08272028(this.channel);
                        }
                    } catch (Exception exception) {
                        TwitchChat.this.error(exception.toString());
                    }
                } else {
                    TwitchChat.this.error("Error releasing badge data: " + ErrorCode.getString(errorCode));
                }
            }
        }

        protected void joinedChannelCallback(String string) {
            try {
                if (TwitchChat.this.listener != null) {
                    TwitchChat.this.listener.joinedChannel(string);
                }
            } catch (Exception exception) {
                TwitchChat.this.error(exception.toString());
            }
        }

        protected void leftChannelCallback(String string) {
            try {
                if (TwitchChat.this.listener != null) {
                    TwitchChat.this.listener.leftChannel(string);
                }
            } catch (Exception exception) {
                TwitchChat.this.error(exception.toString());
            }
        }

        private void leftChannelCallback() {
            if (this.channelState != TwitchChat.ChannelState.DISCONNECTED) {
                this.setChannelState(TwitchChat.ChannelState.DISCONNECTED);
                this.leftChannelCallback(this.channel);
                this.clearBadgeData();
            }
        }

        @Override
        public void chatStatusCallback(String string, ErrorCode errorCode) {
            if (!ErrorCode.succeeded(errorCode)) {
                TwitchChat.this.channelListeners.remove(string);
                this.leftChannelCallback();
            }
        }

        @Override
        public void chatChannelMembershipCallback(String string, ChatEvent chatEvent, ChatChannelInfo chatChannelInfo) {
            switch (chatEvent) {
                case TTV_CHAT_JOINED_CHANNEL:
                    this.setChannelState(TwitchChat.ChannelState.CONNECTED);
                    this.joinedChannelCallback(string);
                    break;
                case TTV_CHAT_LEFT_CHANNEL:
                    this.leftChannelCallback();
            }
        }

        @Override
        public void chatChannelUserChangeCallback(String string, ChatUserInfo[] chatUserInfos, ChatUserInfo[] chatUserInfos2, ChatUserInfo[] chatUserInfos3) {
            for (int i = 0; i < chatUserInfos2.length; i++) {
                int j = this.f_56073723.indexOf(chatUserInfos2[i]);
                if (j >= 0) {
                    this.f_56073723.remove(j);
                }
            }

            for (int k = 0; k < chatUserInfos3.length; k++) {
                int l = this.f_56073723.indexOf(chatUserInfos3[k]);
                if (l >= 0) {
                    this.f_56073723.remove(l);
                }

                this.f_56073723.add(chatUserInfos3[k]);
            }

            for (int m = 0; m < chatUserInfos.length; m++) {
                this.f_56073723.add(chatUserInfos[m]);
            }

            try {
                if (TwitchChat.this.listener != null) {
                    TwitchChat.this.listener.chatChannelUserChangeCallback(this.channel, chatUserInfos, chatUserInfos2, chatUserInfos3);
                }
            } catch (Exception exception) {
                TwitchChat.this.error(exception.toString());
            }
        }

        @Override
        public void chatChannelRawMessageCallback(String string, ChatRawMessage[] chatRawMessages) {
            for (int i = 0; i < chatRawMessages.length; i++) {
                this.rawMessages.addLast(chatRawMessages[i]);
            }

            try {
                if (TwitchChat.this.listener != null) {
                    TwitchChat.this.listener.m_12574327(this.channel, chatRawMessages);
                }
            } catch (Exception exception) {
                TwitchChat.this.error(exception.toString());
            }

            while (this.rawMessages.size() > TwitchChat.this.f_36636833) {
                this.rawMessages.removeFirst();
            }
        }

        @Override
        public void chatChannelTokenizedMessageCallback(String string, ChatTokenizedMessage[] chatTokenizedMessages) {
            for (int i = 0; i < chatTokenizedMessages.length; i++) {
                this.tokenizedMessages.addLast(chatTokenizedMessages[i]);
            }

            try {
                if (TwitchChat.this.listener != null) {
                    TwitchChat.this.listener.m_36439368(this.channel, chatTokenizedMessages);
                }
            } catch (Exception exception) {
                TwitchChat.this.error(exception.toString());
            }

            while (this.tokenizedMessages.size() > TwitchChat.this.f_36636833) {
                this.tokenizedMessages.removeFirst();
            }
        }

        @Override
        public void chatClearCallback(String string, String string2) {
            this.clearChat(string2);
        }

        @Override
        public void chatBadgeDataDownloadCallback(String string, ErrorCode errorCode) {
            if (ErrorCode.succeeded(errorCode)) {
                this.prepareBadgeData();
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public enum ChannelState {
        CREATED,
        CONNECTING,
        CONNECTED,
        DISCONNECTING,
        DISCONNECTED;
    }

    @Environment(EnvType.CLIENT)
    public interface Listener {
        void chatInitializationCallback(ErrorCode errorCode);

        void chatShutdownCallback(ErrorCode errorCode);

        void prepareChatEmoticonDataCallback();

        void m_38405326();

        void chatStateChanged(TwitchChat.State state);

        void m_36439368(String string, ChatTokenizedMessage[] chatTokenizedMessages);

        void m_12574327(String string, ChatRawMessage[] chatRawMessages);

        void chatChannelUserChangeCallback(String string, ChatUserInfo[] chatUserInfos, ChatUserInfo[] chatUserInfos2, ChatUserInfo[] chatUserInfos3);

        void joinedChannel(String string);

        void leftChannel(String string);

        void chatCleared(String string, String string2);

        void m_08632131(String string);

        void m_08272028(String string);
    }

    @Environment(EnvType.CLIENT)
    public enum State {
        UNINITIALIZED,
        INITIALIZING,
        INITIALIZED,
        SHUTTING_DOWN;
    }

    @Environment(EnvType.CLIENT)
    public enum Tokenization {
        NONE,
        URL,
        TEXTURE_ATLAS;
    }
}

