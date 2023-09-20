package net.minecraft.network.protocol.common.custom;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.SectionPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record VillageSectionsDebugPayload(Set<SectionPos> villageChunks, Set<SectionPos> notVillageChunks) implements CustomPacketPayload {
    public static final ResourceLocation ID = new ResourceLocation("debug/village_sections");

    public VillageSectionsDebugPayload(FriendlyByteBuf buffer) {
        this(buffer.readCollection(HashSet::new, FriendlyByteBuf::readSectionPos), buffer.readCollection(HashSet::new, FriendlyByteBuf::readSectionPos));
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeCollection(this.villageChunks, FriendlyByteBuf::writeSectionPos);
        buffer.writeCollection(this.notVillageChunks, FriendlyByteBuf::writeSectionPos);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }
}

