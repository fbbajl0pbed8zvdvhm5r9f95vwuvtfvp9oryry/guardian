package net.minecraft.client.resource.language;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Language implements com.mojang.bridge.game.Language, Comparable<Language> {
    private final String code;
    private final String name;
    private final String region;
    private final boolean bidirectional;

    public Language(String string, String string2, String string3, boolean bl) {
        this.code = string;
        this.name = string2;
        this.region = string3;
        this.bidirectional = bl;
    }

    @Override
    public String getCode() {
        return this.code;
    }

    @Override
    public String getName() {
        return this.region;
    }

    @Override
    public String getRegion() {
        return this.name;
    }

    public boolean isBidirectional() {
        return this.bidirectional;
    }

    @Override
    public String toString() {
        return String.format("%s (%s)", this.region, this.name);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else {
            return !(object instanceof Language) ? false : this.code.equals(((Language)object).code);
        }
    }

    @Override
    public int hashCode() {
        return this.code.hashCode();
    }

    public int compareTo(Language language) {
        return this.code.compareTo(language.code);
    }
}

