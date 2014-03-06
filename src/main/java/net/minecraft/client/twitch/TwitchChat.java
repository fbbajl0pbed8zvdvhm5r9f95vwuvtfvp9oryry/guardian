package net.minecraft.client.twitch;

import java.util.HashMap;
import java.util.HashSet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import tv.twitch.AuthToken;
import tv.twitch.Core;
import tv.twitch.ErrorCode;
import tv.twitch.StandardCoreAPI;
import tv.twitch.chat.Chat;
import tv.twitch.chat.ChatEmoticonData;
import tv.twitch.chat.ChatTokenizationOption;
import tv.twitch.chat.IChatAPIListener;
import tv.twitch.chat.StandardChatAPI;

@Environment(EnvType.CLIENT)
public class TwitchChat {
    private static final Logger LOGGER = LogManager.getLogger();
    protected TwitchChat__Listener listener = null;
    protected String userName = "";
    protected String f_47002711 = "";
    protected String f_80427138 = "";
    protected Core core = null;
    protected Chat chat = null;
    protected TwitchChat__State state = TwitchChat__State.UNINITIALIZED;
    protected AuthToken authToken = new AuthToken();
    protected HashMap channelListeners = new HashMap();
    protected int f_36636833 = 128;
    protected TwitchChat__Tokenization f_39074795 = TwitchChat__Tokenization.NONE;
    protected TwitchChat__Tokenization tokenization = TwitchChat__Tokenization.NONE;
    protected ChatEmoticonData emoticonData = null;
    protected int f_93526027 = 500;
    protected int f_75330054 = 2000;
    protected IChatAPIListener apiListener = new TwitchChat__90578183(this);

    public void setListener(TwitchChat__Listener var1) {
        this.listener = var1;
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

    public TwitchChat__State getState() {
        return this.state;
    }

    public boolean isChannelConnected(String var1) {
        if (!this.channelListeners.containsKey(var1)) {
            return false;
        }

        TwitchChat__ChannelListener var2 = (TwitchChat__ChannelListener)this.channelListeners.get(var1);
        return var2.getState() == TwitchChat__ChannelState.CONNECTED;
    }

    public TwitchChat__ChannelState getChannelState(String var1) {
        if (!this.channelListeners.containsKey(var1)) {
            return TwitchChat__ChannelState.DISCONNECTED;
        }

        TwitchChat__ChannelListener var2 = (TwitchChat__ChannelListener)this.channelListeners.get(var1);
        return var2.getState();
    }

    public TwitchChat() {
        this.core = Core.getInstance();
        if (this.core == null) {
            this.core = new Core(new StandardCoreAPI());
        }

        this.chat = new Chat(new StandardChatAPI());
    }

    public boolean m_11239587() {
        if (this.state != TwitchChat__State.UNINITIALIZED) {
            return false;
        }

        this.setState(TwitchChat__State.INITIALIZING);
        ErrorCode var1 = this.core.initialize(this.f_47002711, null);
        if (ErrorCode.failed(var1)) {
            this.setState(TwitchChat__State.UNINITIALIZED);
            String var5 = ErrorCode.getString(var1);
            this.error(String.format("Error initializing Twitch sdk: %s", var5));
            return false;
        }

        this.tokenization = this.f_39074795;
        HashSet var2 = new HashSet();
        switch (this.f_39074795) {
            case NONE:
                var2.add(ChatTokenizationOption.TTV_CHAT_TOKENIZATION_OPTION_NONE);
                break;
            case URL:
                var2.add(ChatTokenizationOption.TTV_CHAT_TOKENIZATION_OPTION_EMOTICON_URLS);
                break;
            case TEXTURE_ATLAS:
                var2.add(ChatTokenizationOption.TTV_CHAT_TOKENIZATION_OPTION_EMOTICON_TEXTURES);
        }

        var1 = this.chat.initialize(var2, this.apiListener);
        if (ErrorCode.failed(var1)) {
            this.core.shutdown();
            this.setState(TwitchChat__State.UNINITIALIZED);
            String var3 = ErrorCode.getString(var1);
            this.error(String.format("Error initializing Twitch chat: %s", var3));
            return false;
        } else {
            this.setState(TwitchChat__State.INITIALIZED);
            return true;
        }
    }

    public boolean connectChannel(String var1) {
        return this.connectChannel(var1, false);
    }

    protected boolean connectChannel(String var1, boolean var2) {
        if (this.state != TwitchChat__State.INITIALIZED) {
            return false;
        }

        if (this.channelListeners.containsKey(var1)) {
            this.error("Already in channel: " + var1);
            return false;
        }

        if (var1 != null && !var1.equals("")) {
            TwitchChat__ChannelListener var3 = new TwitchChat__ChannelListener(this, var1);
            this.channelListeners.put(var1, var3);
            boolean var4 = var3.connect(var2);
            if (!var4) {
                this.channelListeners.remove(var1);
            }

            return var4;
        } else {
            return false;
        }
    }

    public boolean disconnectChannel(String var1) {
        if (this.state != TwitchChat__State.INITIALIZED) {
            return false;
        } else if (!this.channelListeners.containsKey(var1)) {
            this.error("Not in channel: " + var1);
            return false;
        } else {
            TwitchChat__ChannelListener var2 = (TwitchChat__ChannelListener)this.channelListeners.get(var1);
            return var2.disconnect();
        }
    }

    public boolean m_11176461() {
        if (this.state != TwitchChat__State.INITIALIZED) {
            return false;
        } else {
            ErrorCode var1 = this.chat.shutdown();
            if (ErrorCode.failed(var1)) {
                String var2 = ErrorCode.getString(var1);
                this.error(String.format("Error shutting down chat: %s", var2));
                return false;
            } else {
                this.clearEmoticonData();
                this.setState(TwitchChat__State.SHUTTING_DOWN);
                return true;
            }
        }
    }

    public void shutdown() {
        if (this.getState() != TwitchChat__State.UNINITIALIZED) {
            this.m_11176461();
            if (this.getState() == TwitchChat__State.SHUTTING_DOWN) {
                while (this.getState() != TwitchChat__State.UNINITIALIZED) {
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
        if (this.state != TwitchChat__State.UNINITIALIZED) {
            ErrorCode var1 = this.chat.flushEvents();
            if (ErrorCode.failed(var1)) {
                String var2 = ErrorCode.getString(var1);
                this.error(String.format("Error flushing chat events: %s", var2));
            }
        }
    }

    public boolean m_24166999(String var1, String var2) {
        if (this.state != TwitchChat__State.INITIALIZED) {
            return false;
        } else if (!this.channelListeners.containsKey(var1)) {
            this.error("Not in channel: " + var1);
            return false;
        } else {
            TwitchChat__ChannelListener var3 = (TwitchChat__ChannelListener)this.channelListeners.get(var1);
            return var3.sendMessage(var2);
        }
    }

    protected void setState(TwitchChat__State var1) {
        if (var1 != this.state) {
            this.state = var1;

            try {
                if (this.listener != null) {
                    this.listener.chatStateChanged(var1);
                }
            } catch (Exception var3) {
                this.error(var3.toString());
            }
        }
    }

    protected void downloadEmoticonData() {
        if (this.tokenization != TwitchChat__Tokenization.NONE) {
            if (this.emoticonData == null) {
                ErrorCode var1 = this.chat.downloadEmoticonData();
                if (ErrorCode.failed(var1)) {
                    String var2 = ErrorCode.getString(var1);
                    this.error(String.format("Error trying to download emoticon data: %s", var2));
                }
            }
        }
    }

    protected void prepareEmoticonData() {
        if (this.emoticonData == null) {
            this.emoticonData = new ChatEmoticonData();
            ErrorCode var1 = this.chat.getEmoticonData(this.emoticonData);
            if (ErrorCode.succeeded(var1)) {
                try {
                    if (this.listener != null) {
                        this.listener.prepareChatEmoticonDataCallback();
                    }
                } catch (Exception var3) {
                    this.error(var3.toString());
                }
            } else {
                this.error("Error preparing emoticon data: " + ErrorCode.getString(var1));
            }
        }
    }

    protected void clearEmoticonData() {
        if (this.emoticonData != null) {
            ErrorCode var1 = this.chat.clearEmoticonData();
            if (ErrorCode.succeeded(var1)) {
                this.emoticonData = null;

                try {
                    if (this.listener != null) {
                        this.listener.m_38405326();
                    }
                } catch (Exception var3) {
                    this.error(var3.toString());
                }
            } else {
                this.error("Error clearing emoticon data: " + ErrorCode.getString(var1));
            }
        }
    }

    protected void error(String var1) {
        LOGGER.error(Twitch.MARKER, "[Chat controller] {}", var1);
    }
}

