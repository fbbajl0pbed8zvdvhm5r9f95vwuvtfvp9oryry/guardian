package net.minecraft.client.resources.language;

import com.mojang.bridge.game.Language;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class LanguageInfo implements Language, Comparable<LanguageInfo> {
    private final String code;
    private final String region;
    private final String name;
    private final boolean bidirectional;

    public LanguageInfo(String code, String region, String name, boolean bidirectional) {
        this.code = code;
        this.region = region;
        this.name = name;
        this.bidirectional = bidirectional;
    }

    @Override
    public String getCode() {
        return this.code;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public String getRegion() {
        return this.region;
    }

    public boolean isBidirectional() {
        return this.bidirectional;
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "%s (%s)", this.name, this.region);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        } else {
            return !(other instanceof LanguageInfo) ? false : this.code.equals(((LanguageInfo)other).code);
        }
    }

    @Override
    public int hashCode() {
        return this.code.hashCode();
    }

    public int compareTo(LanguageInfo languageInfo) {
        return this.code.compareTo(languageInfo.code);
    }
}

