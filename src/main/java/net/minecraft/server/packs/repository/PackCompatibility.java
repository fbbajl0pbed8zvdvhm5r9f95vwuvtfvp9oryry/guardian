package net.minecraft.server.packs.repository;

import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;

public enum PackCompatibility {
    TOO_OLD("old"),
    TOO_NEW("new"),
    COMPATIBLE("compatible");

    private final Component description;
    private final Component confirmation;

    PackCompatibility(String type) {
        this.description = new TranslatableComponent("pack.incompatible." + type).withStyle(ChatFormatting.GRAY);
        this.confirmation = new TranslatableComponent("pack.incompatible.confirm." + type);
    }

    public boolean isCompatible() {
        return this == COMPATIBLE;
    }

    public static PackCompatibility forFormat(int version, PackType type) {
        int i = type.getVersion(SharedConstants.getCurrentVersion());
        if (version < i) {
            return TOO_OLD;
        } else {
            return version > i ? TOO_NEW : COMPATIBLE;
        }
    }

    public static PackCompatibility forMetadata(PackMetadataSection packMetadataSection, PackType type) {
        return forFormat(packMetadataSection.getPackFormat(), type);
    }

    public Component getDescription() {
        return this.description;
    }

    public Component getConfirmation() {
        return this.confirmation;
    }
}

