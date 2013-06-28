package net.minecraft.client.resource.language;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class LanguageDefinition implements Comparable {
    private final String code;
    private final String name;
    private final String region;
    private final boolean rightToLeft;

    public LanguageDefinition(String var1, String var2, String var3, boolean var4) {
        this.code = var1;
        this.name = var2;
        this.region = var3;
        this.rightToLeft = var4;
    }

    public String getCode() {
        return this.code;
    }

    public boolean isRightToLeft() {
        return this.rightToLeft;
    }

    @Override
    public String toString() {
        return String.format("%s (%s)", this.region, this.name);
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        } else {
            return !(var1 instanceof LanguageDefinition) ? false : this.code.equals(((LanguageDefinition)var1).code);
        }
    }

    @Override
    public int hashCode() {
        return this.code.hashCode();
    }

    public int compareTo(LanguageDefinition var1) {
        return this.code.compareTo(var1.code);
    }
}

