package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

@Environment(EnvType.CLIENT)
public enum StreamUnavailableScreen__Reason {
    f_5414682(new TranslatableText("stream.unavailable.no_fbo")),
    f_2140003(new TranslatableText("stream.unavailable.library_arch_mismatch")),
    f_6540847(new TranslatableText("stream.unavailable.library_failure"), new TranslatableText("stream.unavailable.report_to_mojang")),
    f_7299411(new TranslatableText("stream.unavailable.not_supported.windows")),
    f_0370280(new TranslatableText("stream.unavailable.not_supported.mac"), new TranslatableText("stream.unavailable.not_supported.mac.okay")),
    f_6086609(new TranslatableText("stream.unavailable.not_supported.other")),
    f_2113590(new TranslatableText("stream.unavailable.account_not_migrated"), new TranslatableText("stream.unavailable.account_not_migrated.okay")),
    f_4495265(new TranslatableText("stream.unavailable.account_not_bound"), new TranslatableText("stream.unavailable.account_not_bound.okay")),
    f_1204650(new TranslatableText("stream.unavailable.failed_auth"), new TranslatableText("stream.unavailable.failed_auth.okay")),
    f_2419351(new TranslatableText("stream.unavailable.failed_auth_error")),
    f_7573801(new TranslatableText("stream.unavailable.initialization_failure"), new TranslatableText("stream.unavailable.report_to_mojang")),
    f_6456564(new TranslatableText("stream.unavailable.unknown"), new TranslatableText("stream.unavailable.report_to_mojang"));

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

