package net.minecraft.client.multiplayer.chat.report;

import java.util.Locale;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public enum ReportReason {
    HATE_SPEECH(5, "hate_speech"),
    TERRORISM_OR_VIOLENT_EXTREMISM(16, "terrorism_or_violent_extremism"),
    CHILD_SEXUAL_EXPLOITATION_OR_ABUSE(17, "child_sexual_exploitation_or_abuse"),
    IMMINENT_HARM(18, "imminent_harm"),
    NON_CONSENSUAL_INTIMATE_IMAGERY(19, "non_consensual_intimate_imagery"),
    HARASSMENT_OR_BULLYING(21, "harassment_or_bullying"),
    PROFANITY(22, "profanity"),
    DEFAMATION_IMPERSONATION_FALSE_INFORMATION(27, "defamation_impersonation_false_information"),
    SELF_HARM_OR_SUICIDE(31, "self_harm_or_suicide"),
    NUDITY_OR_PORNOGRAPHY(32, "nudity_or_pornography"),
    EXTREME_VIOLENCE_OR_GORE(34, "extreme_violence_or_gore"),
    ALCOHOL_TOBACCO_DRUGS(39, "alcohol_tobacco_drugs");

    private final int id;
    private final String backendName;
    private final Component title;
    private final Component description;

    private ReportReason(int i, String string) {
        this.id = i;
        this.backendName = string.toUpperCase(Locale.ROOT);
        String string2 = "gui.abuseReport.reason." + string;
        this.title = Component.translatable(string2);
        this.description = Component.translatable(string2 + ".description");
    }

    public String backendName() {
        return this.backendName;
    }

    public Component title() {
        return this.title;
    }

    public Component description() {
        return this.description;
    }

    @Nullable
    public static Component getTranslationById(int i) {
        ReportReason[] var1 = values();
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            ReportReason reportReason = var1[var3];
            if (reportReason.id == i) {
                return reportReason.title;
            }
        }

        return null;
    }
}

