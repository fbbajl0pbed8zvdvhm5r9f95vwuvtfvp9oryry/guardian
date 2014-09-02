package net.minecraft.client.twitch;

import java.util.HashMap;
import java.util.HashSet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2543;
import net.minecraft.class_2544;
import net.minecraft.class_2545;
import net.minecraft.class_4861;
import net.minecraft.client.class_1925;
import net.minecraft.client.class_1926;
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
public class Twitch {
    private static final Logger LOGGER = LogManager.getLogger();
    protected class_1926 field_8278 = null;
    protected String username = "";
    protected String clientId = "";
    protected String field_8282 = "";
    protected Core core = null;
    protected Chat chat = null;
    protected class_1925 field_8286 = class_1925.UNINITIALIZED;
    protected AuthToken authToken = new AuthToken();
    protected HashMap chatListeners = new HashMap();
    protected int field_8290 = 128;
    protected class_2545 field_11352 = class_2545.NONE;
    protected class_2545 field_11353 = class_2545.NONE;
    protected ChatEmoticonData emoticonData = null;
    protected int messageFlushInterval = 500;
    protected int userChangeEventInterval = 2000;
    protected IChatAPIListener chatListener = new class_4861(this);

    public void method_7200(class_1926 var1) {
        this.field_8278 = var1;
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

    public boolean isChatListenerConnected(String var1) {
        if (!this.chatListeners.containsKey(var1)) {
            return false;
        }

        class_2544 var2 = (class_2544)this.chatListeners.get(var1);
        return var2.method_10446() == class_2543.CONNECTED;
    }

    public class_2543 method_10442(String var1) {
        if (!this.chatListeners.containsKey(var1)) {
            return class_2543.DISCONNECTED;
        }

        class_2544 var2 = (class_2544)this.chatListeners.get(var1);
        return var2.method_10446();
    }

    public Twitch() {
        this.core = Core.getInstance();
        if (this.core == null) {
            this.core = new Core(new StandardCoreAPI());
        }

        this.chat = new Chat(new StandardChatAPI());
    }

    public boolean method_10444() {
        if (this.field_8286 != class_1925.UNINITIALIZED) {
            return false;
        }

        this.method_10438(class_1925.INITIALIZING);
        ErrorCode var1 = this.core.initialize(this.clientId, null);
        if (ErrorCode.failed(var1)) {
            this.method_10438(class_1925.UNINITIALIZED);
            String var5 = ErrorCode.getString(var1);
            this.logError(String.format("Error initializing Twitch sdk: %s", var5));
            return false;
        }

        this.field_11353 = this.field_11352;
        HashSet var2 = new HashSet();
        switch (this.field_11352) {
            case NONE:
                var2.add(ChatTokenizationOption.TTV_CHAT_TOKENIZATION_OPTION_NONE);
                break;
            case URL:
                var2.add(ChatTokenizationOption.TTV_CHAT_TOKENIZATION_OPTION_EMOTICON_URLS);
                break;
            case TEXTURE_ATLAS:
                var2.add(ChatTokenizationOption.TTV_CHAT_TOKENIZATION_OPTION_EMOTICON_TEXTURES);
        }

        var1 = this.chat.initialize(var2, this.chatListener);
        if (ErrorCode.failed(var1)) {
            this.core.shutdown();
            this.method_10438(class_1925.UNINITIALIZED);
            String var3 = ErrorCode.getString(var1);
            this.logError(String.format("Error initializing Twitch chat: %s", var3));
            return false;
        } else {
            this.method_10438(class_1925.INITIALIZED);
            return true;
        }
    }

    public boolean method_7205(String var1) {
        return this.method_10440(var1, false);
    }

    protected boolean method_10440(String var1, boolean var2) {
        if (this.field_8286 != class_1925.INITIALIZED) {
            return false;
        }

        if (this.chatListeners.containsKey(var1)) {
            this.logError("Already in channel: " + var1);
            return false;
        }

        if (var1 != null && !var1.equals("")) {
            class_2544 var3 = new class_2544(this, var1);
            this.chatListeners.put(var1, var3);
            boolean var4 = var3.method_10449(var2);
            if (!var4) {
                this.chatListeners.remove(var1);
            }

            return var4;
        } else {
            return false;
        }
    }

    public boolean method_10443(String var1) {
        if (this.field_8286 != class_1925.INITIALIZED) {
            return false;
        } else if (!this.chatListeners.containsKey(var1)) {
            this.logError("Not in channel: " + var1);
            return false;
        } else {
            class_2544 var2 = (class_2544)this.chatListeners.get(var1);
            return var2.method_10453();
        }
    }

    public boolean stopChat() {
        if (this.field_8286 != class_1925.INITIALIZED) {
            return false;
        } else {
            ErrorCode var1 = this.chat.shutdown();
            if (ErrorCode.failed(var1)) {
                String var2 = ErrorCode.getString(var1);
                this.logError(String.format("Error shutting down chat: %s", var2));
                return false;
            } else {
                this.clearEmoticonData();
                this.method_10438(class_1925.SHUTTING_DOWN);
                return true;
            }
        }
    }

    public void stop() {
        if (this.method_7209() != class_1925.UNINITIALIZED) {
            this.stopChat();
            if (this.method_7209() == class_1925.SHUTTING_DOWN) {
                while (this.method_7209() != class_1925.UNINITIALIZED) {
                    try {
                        Thread.sleep(200L);
                        this.flushChatEvents();
                    } catch (InterruptedException var2) {
                    }
                }
            }
        }
    }

    public void flushChatEvents() {
        if (this.field_8286 != class_1925.UNINITIALIZED) {
            ErrorCode var1 = this.chat.flushEvents();
            if (ErrorCode.failed(var1)) {
                String var2 = ErrorCode.getString(var1);
                this.logError(String.format("Error flushing chat events: %s", var2));
            }
        }
    }

    public boolean sendChatMessage(String var1, String var2) {
        if (this.field_8286 != class_1925.INITIALIZED) {
            return false;
        } else if (!this.chatListeners.containsKey(var1)) {
            this.logError("Not in channel: " + var1);
            return false;
        } else {
            class_2544 var3 = (class_2544)this.chatListeners.get(var1);
            return var3.method_10450(var2);
        }
    }

    protected void method_10438(class_1925 var1) {
        if (var1 != this.field_8286) {
            this.field_8286 = var1;

            try {
                if (this.field_8278 != null) {
                    this.field_8278.method_10458(var1);
                }
            } catch (Exception var3) {
                this.logError(var3.toString());
            }
        }
    }

    protected void method_7216() {
        if (this.field_11353 != class_2545.NONE) {
            if (this.emoticonData == null) {
                ErrorCode var1 = this.chat.downloadEmoticonData();
                if (ErrorCode.failed(var1)) {
                    String var2 = ErrorCode.getString(var1);
                    this.logError(String.format("Error trying to download emoticon data: %s", var2));
                }
            }
        }
    }

    protected void method_7217() {
        if (this.emoticonData == null) {
            this.emoticonData = new ChatEmoticonData();
            ErrorCode var1 = this.chat.getEmoticonData(this.emoticonData);
            if (ErrorCode.succeeded(var1)) {
                try {
                    if (this.field_8278 != null) {
                        this.field_8278.method_10465();
                    }
                } catch (Exception var3) {
                    this.logError(var3.toString());
                }
            } else {
                this.logError("Error preparing emoticon data: " + ErrorCode.getString(var1));
            }
        }
    }

    protected void clearEmoticonData() {
        if (this.emoticonData != null) {
            ErrorCode var1 = this.chat.clearEmoticonData();
            if (ErrorCode.succeeded(var1)) {
                this.emoticonData = null;

                try {
                    if (this.field_8278 != null) {
                        this.field_8278.method_10468();
                    }
                } catch (Exception var3) {
                    this.logError(var3.toString());
                }
            } else {
                this.logError("Error clearing emoticon data: " + ErrorCode.getString(var1));
            }
        }
    }

    protected void logError(String var1) {
        LOGGER.error(TwitchAuth.streamMarker, "[Chat controller] {}", var1);
    }
}

