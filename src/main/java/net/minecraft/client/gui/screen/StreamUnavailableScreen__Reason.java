package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

@Environment(EnvType.CLIENT)
public enum StreamUnavailableScreen__Reason {
    f_2887376(new TranslatableText("stream.unavailable.notOnline")),
    f_6456564(new TranslatableText("stream.unavailable.unknown")),
    f_0370280(new TranslatableText("stream.unavailable.notSupported.mac"), new TranslatableText("stream.unavailable.notSupported.mac.okay")),
    f_6086609(new TranslatableText("stream.unavailable.notSupported.other")),
    f_7573801(new TranslatableText("stream.unavailable.initializationFailure")),
    f_8079596(new TranslatableText("stream.unavailable.notLoggedIn"), new TranslatableText("stream.unavailable.notLoggedIn.okay")),
    f_5414682(new TranslatableText("stream.unavailable.noFbo")),
    f_2140003(new TranslatableText("stream.unavailable.archMismatch"));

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

