package net.minecraft.resource.pack;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public enum PackCompatibility {
    TOO_OLD("old"),
    TOO_NEW("new"),
    COMPATIBLE("compatible");

    private final Text description;
    private final Text confirmation;

    PackCompatibility(String string) {
        this.description = new TranslatableText("resourcePack.incompatible." + string);
        this.confirmation = new TranslatableText("resourcePack.incompatible.confirm." + string);
    }

    public boolean isCompatible() {
        return this == COMPATIBLE;
    }

    public static PackCompatibility of(int i) {
        if (i < SharedConstants.m_66841122().getPackVersion()) {
            return TOO_OLD;
        } else {
            return i > SharedConstants.m_66841122().getPackVersion() ? TOO_NEW : COMPATIBLE;
        }
    }

    @Environment(EnvType.CLIENT)
    public Text getDescription() {
        return this.description;
    }

    @Environment(EnvType.CLIENT)
    public Text getConfirmation() {
        return this.confirmation;
    }
}

