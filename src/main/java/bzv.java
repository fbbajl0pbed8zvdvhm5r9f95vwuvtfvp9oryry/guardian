import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import tv.twitch.chat.ChatEvent;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class bzv {
    static {
        try {
            b[bzw.a.ordinal()] = 1;
        } catch (NoSuchFieldError var7) {
        }

        try {
            b[bzw.b.ordinal()] = 2;
        } catch (NoSuchFieldError var6) {
        }

        try {
            b[bzw.c.ordinal()] = 3;
        } catch (NoSuchFieldError var5) {
        }

        try {
            b[bzw.d.ordinal()] = 4;
        } catch (NoSuchFieldError var4) {
        }

        try {
            b[bzw.e.ordinal()] = 5;
        } catch (NoSuchFieldError var3) {
        }

        a = new int[ChatEvent.values().length];

        try {
            a[ChatEvent.TTV_CHAT_JOINED_CHANNEL.ordinal()] = 1;
        } catch (NoSuchFieldError var2) {
        }

        try {
            a[ChatEvent.TTV_CHAT_LEFT_CHANNEL.ordinal()] = 2;
        } catch (NoSuchFieldError var1) {
        }
    }
}

