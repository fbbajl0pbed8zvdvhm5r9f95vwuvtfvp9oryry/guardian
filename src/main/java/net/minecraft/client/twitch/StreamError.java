package net.minecraft.client.twitch;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

@Environment(EnvType.CLIENT)
public enum StreamError {
    NOT_ONLINE(new TranslatableText("stream.unavailable.notOnline")),
    UNKNOWN(new TranslatableText("stream.unavailable.unknown")),
    UNSUPPORTED_MAC(new TranslatableText("stream.unavailable.notSupported.mac"), new TranslatableText("stream.unavailable.notSupported.mac.okay")),
    UNSUPPORTED_OS(new TranslatableText("stream.unavailable.notSupported.other")),
    INITIALIZATION_FAILURE(new TranslatableText("stream.unavailable.initializationFailure")),
    NOT_LOGGED_IN(new TranslatableText("stream.unavailable.notLoggedIn"), new TranslatableText("stream.unavailable.notLoggedIn.okay")),
    NO_FBO(new TranslatableText("stream.unavailable.noFbo")),
    ARCH_MISMATCH(new TranslatableText("stream.unavailable.archMismatch"));

    private final Text field_7892;
    private final Text field_7893;

    StreamError(Text var3) {
        this(var3, null);
    }

    StreamError(Text var3, Text var4) {
        this.field_7892 = var3;
        this.field_7893 = var4;
    }

    public Text method_6831() {
        return this.field_7892;
    }

    public Text method_6832() {
        return this.field_7893;
    }
}

