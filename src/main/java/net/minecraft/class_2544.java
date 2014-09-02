package net.minecraft;

import com.google.common.collect.Lists;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.twitch.Twitch;
import tv.twitch.ErrorCode;
import tv.twitch.chat.ChatBadgeData;
import tv.twitch.chat.ChatChannelInfo;
import tv.twitch.chat.ChatEvent;
import tv.twitch.chat.ChatRawMessage;
import tv.twitch.chat.ChatTokenizedMessage;
import tv.twitch.chat.ChatUserInfo;
import tv.twitch.chat.IChatChannelListener;

@Environment(EnvType.CLIENT)
public class class_2544 implements IChatChannelListener {
    protected String field_11368;
    protected boolean field_11369;
    protected class_2543 field_11370;
    protected List field_11371;
    protected LinkedList field_11372;
    protected LinkedList field_11373;
    protected ChatBadgeData field_11374;

    public class_2544(Twitch var1, String var2) {
        this.field_11375 = var1;
        this.field_11368 = null;
        this.field_11369 = false;
        this.field_11370 = class_2543.CREATED;
        this.field_11371 = Lists.newArrayList();
        this.field_11372 = new LinkedList();
        this.field_11373 = new LinkedList();
        this.field_11374 = null;
        this.field_11368 = var2;
    }

    public class_2543 method_10446() {
        return this.field_11370;
    }

    public boolean method_10449(boolean var1) {
        this.field_11369 = var1;
        ErrorCode var2 = ErrorCode.TTV_EC_SUCCESS;
        if (var1) {
            var2 = this.field_11375.chat.connectAnonymous(this.field_11368, this);
        } else {
            var2 = this.field_11375.chat.connect(this.field_11368, this.field_11375.username, this.field_11375.authToken.data, this);
        }

        if (ErrorCode.failed(var2)) {
            String var3 = ErrorCode.getString(var2);
            this.field_11375.logError(String.format("Error connecting: %s", var3));
            this.method_10452(this.field_11368);
            return false;
        } else {
            this.method_10447(class_2543.CONNECTING);
            this.method_10454();
            return true;
        }
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public boolean method_10453() {
        switch (this.field_11370) {
            case CONNECTED:
            case CONNECTING:
                ErrorCode var1 = this.field_11375.chat.disconnect(this.field_11368);
                if (ErrorCode.failed(var1)) {
                    String var2 = ErrorCode.getString(var1);
                    this.field_11375.logError(String.format("Error disconnecting: %s", var2));
                    return false;
                }

                this.method_10447(class_2543.DISCONNECTING);
                return true;
            case CREATED:
            case DISCONNECTED:
            case DISCONNECTING:
            default:
                return false;
        }
    }

    protected void method_10447(class_2543 var1) {
        if (var1 != this.field_11370) {
            this.field_11370 = var1;
        }
    }

    public void method_10448(String var1) {
        if (this.field_11375.field_11353 == class_2545.NONE) {
            this.field_11372.clear();
            this.field_11373.clear();
        } else {
            if (this.field_11372.size() > 0) {
                ListIterator var2 = this.field_11372.listIterator();

                while (var2.hasNext()) {
                    ChatRawMessage var3 = (ChatRawMessage)var2.next();
                    if (var3.userName.equals(var1)) {
                        var2.remove();
                    }
                }
            }

            if (this.field_11373.size() > 0) {
                ListIterator var5 = this.field_11373.listIterator();

                while (var5.hasNext()) {
                    ChatTokenizedMessage var6 = (ChatTokenizedMessage)var5.next();
                    if (var6.displayName.equals(var1)) {
                        var5.remove();
                    }
                }
            }
        }

        try {
            if (this.field_11375.field_8278 != null) {
                this.field_11375.field_8278.method_10460(this.field_11368, var1);
            }
        } catch (Exception var4) {
            this.field_11375.logError(var4.toString());
        }
    }

    public boolean method_10450(String var1) {
        if (this.field_11370 != class_2543.CONNECTED) {
            return false;
        } else {
            ErrorCode var2 = this.field_11375.chat.sendMessage(this.field_11368, var1);
            if (ErrorCode.failed(var2)) {
                String var3 = ErrorCode.getString(var2);
                this.field_11375.logError(String.format("Error sending chat message: %s", var3));
                return false;
            } else {
                return true;
            }
        }
    }

    protected void method_10454() {
        if (this.field_11375.field_11353 != class_2545.NONE) {
            if (this.field_11374 == null) {
                ErrorCode var1 = this.field_11375.chat.downloadBadgeData(this.field_11368);
                if (ErrorCode.failed(var1)) {
                    String var2 = ErrorCode.getString(var1);
                    this.field_11375.logError(String.format("Error trying to download badge data: %s", var2));
                }
            }
        }
    }

    protected void method_10455() {
        if (this.field_11374 == null) {
            this.field_11374 = new ChatBadgeData();
            ErrorCode var1 = this.field_11375.chat.getBadgeData(this.field_11368, this.field_11374);
            if (ErrorCode.succeeded(var1)) {
                try {
                    if (this.field_11375.field_8278 != null) {
                        this.field_11375.field_8278.method_10464(this.field_11368);
                    }
                } catch (Exception var3) {
                    this.field_11375.logError(var3.toString());
                }
            } else {
                this.field_11375.logError("Error preparing badge data: " + ErrorCode.getString(var1));
            }
        }
    }

    protected void method_10456() {
        if (this.field_11374 != null) {
            ErrorCode var1 = this.field_11375.chat.clearBadgeData(this.field_11368);
            if (ErrorCode.succeeded(var1)) {
                this.field_11374 = null;

                try {
                    if (this.field_11375.field_8278 != null) {
                        this.field_11375.field_8278.method_10466(this.field_11368);
                    }
                } catch (Exception var3) {
                    this.field_11375.logError(var3.toString());
                }
            } else {
                this.field_11375.logError("Error releasing badge data: " + ErrorCode.getString(var1));
            }
        }
    }

    protected void method_10451(String var1) {
        try {
            if (this.field_11375.field_8278 != null) {
                this.field_11375.field_8278.method_10459(var1);
            }
        } catch (Exception var3) {
            this.field_11375.logError(var3.toString());
        }
    }

    protected void method_10452(String var1) {
        try {
            if (this.field_11375.field_8278 != null) {
                this.field_11375.field_8278.method_10463(var1);
            }
        } catch (Exception var3) {
            this.field_11375.logError(var3.toString());
        }
    }

    private void method_10457() {
        if (this.field_11370 != class_2543.DISCONNECTED) {
            this.method_10447(class_2543.DISCONNECTED);
            this.method_10452(this.field_11368);
            this.method_10456();
        }
    }

    @Override
    public void chatStatusCallback(String var1, ErrorCode var2) {
        if (!ErrorCode.succeeded(var2)) {
            this.field_11375.chatListeners.remove(var1);
            this.method_10457();
        }
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public void chatChannelMembershipCallback(String var1, ChatEvent var2, ChatChannelInfo var3) {
        switch (var2) {
            case TTV_CHAT_JOINED_CHANNEL:
                this.method_10447(class_2543.CONNECTED);
                this.method_10451(var1);
                break;
            case TTV_CHAT_LEFT_CHANNEL:
                this.method_10457();
        }
    }

    @Override
    public void chatChannelUserChangeCallback(String var1, ChatUserInfo[] var2, ChatUserInfo[] var3, ChatUserInfo[] var4) {
        for (int var5 = 0; var5 < var3.length; var5++) {
            int var6 = this.field_11371.indexOf(var3[var5]);
            if (var6 >= 0) {
                this.field_11371.remove(var6);
            }
        }

        for (int var8 = 0; var8 < var4.length; var8++) {
            int var10 = this.field_11371.indexOf(var4[var8]);
            if (var10 >= 0) {
                this.field_11371.remove(var10);
            }

            this.field_11371.add(var4[var8]);
        }

        for (int var9 = 0; var9 < var2.length; var9++) {
            this.field_11371.add(var2[var9]);
        }

        try {
            if (this.field_11375.field_8278 != null) {
                this.field_11375.field_8278.method_7220(this.field_11368, var2, var3, var4);
            }
        } catch (Exception var7) {
            this.field_11375.logError(var7.toString());
        }
    }

    @Override
    public void chatChannelRawMessageCallback(String var1, ChatRawMessage[] var2) {
        for (int var3 = 0; var3 < var2.length; var3++) {
            this.field_11372.addLast(var2[var3]);
        }

        try {
            if (this.field_11375.field_8278 != null) {
                this.field_11375.field_8278.method_10461(this.field_11368, var2);
            }
        } catch (Exception var4) {
            this.field_11375.logError(var4.toString());
        }

        while (this.field_11372.size() > this.field_11375.field_8290) {
            this.field_11372.removeFirst();
        }
    }

    @Override
    public void chatChannelTokenizedMessageCallback(String var1, ChatTokenizedMessage[] var2) {
        for (int var3 = 0; var3 < var2.length; var3++) {
            this.field_11373.addLast(var2[var3]);
        }

        try {
            if (this.field_11375.field_8278 != null) {
                this.field_11375.field_8278.method_10462(this.field_11368, var2);
            }
        } catch (Exception var4) {
            this.field_11375.logError(var4.toString());
        }

        while (this.field_11373.size() > this.field_11375.field_8290) {
            this.field_11373.removeFirst();
        }
    }

    @Override
    public void chatClearCallback(String var1, String var2) {
        this.method_10448(var2);
    }

    @Override
    public void chatBadgeDataDownloadCallback(String var1, ErrorCode var2) {
        if (ErrorCode.succeeded(var2)) {
            this.method_10455();
        }
    }
}

