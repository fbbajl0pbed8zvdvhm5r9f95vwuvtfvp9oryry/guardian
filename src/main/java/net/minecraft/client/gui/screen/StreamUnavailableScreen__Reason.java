package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

@Environment(EnvType.CLIENT)
public enum StreamUnavailableScreen__Reason {
    NOT_ONLINE(new TranslatableText("stream.unavailable.notOnline")),
    UNKNOWN(new TranslatableText("stream.unavailable.unknown")),
    UNSUPPORTED_MAC(new TranslatableText("stream.unavailable.notSupported.mac"), new TranslatableText("stream.unavailable.notSupported.mac.okay")),
    UNSUPPORTED_OS(new TranslatableText("stream.unavailable.notSupported.other")),
    INITIALIZATION_FAILURE(new TranslatableText("stream.unavailable.initializationFailure")),
    NOT_LOGGED_IN(new TranslatableText("stream.unavailable.notLoggedIn"), new TranslatableText("stream.unavailable.notLoggedIn.okay")),
    NO_FBO(new TranslatableText("stream.unavailable.noFbo")),
    ARCH_MISMATCH(new TranslatableText("stream.unavailable.archMismatch"));

    private final Text title;
    private final Text description;

    StreamUnavailableScreen__Reason(Text var3) {
        this(var3, null);
    }

    StreamUnavailableScreen__Reason(Text var3, Text var4) {
        this.title = var3;
        this.description = var4;
    }

    public Text getTitle() {
        return this.title;
    }

    public Text getDescription() {
        return this.description;
    }
}

