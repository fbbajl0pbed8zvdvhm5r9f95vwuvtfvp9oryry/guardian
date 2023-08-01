package net.minecraft.network.protocol.common.custom;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.SectionPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record VillageSectionsDebugPayload(Set<SectionPos> villageChunks, Set<SectionPos> notVillageChunks) implements CustomPacketPayload {
    public static final ResourceLocation ID = new ResourceLocation("debug/village_sections");

    public VillageSectionsDebugPayload(FriendlyByteBuf friendlyByteBuf) {
        this((Set)friendlyByteBuf.readCollection(HashSet::new, FriendlyByteBuf::readSectionPos), (Set)friendlyByteBuf.readCollection(HashSet::new, FriendlyByteBuf::readSectionPos));
    }

    public VillageSectionsDebugPayload(Set<SectionPos> set, Set<SectionPos> set2) {
        this.villageChunks = set;
        this.notVillageChunks = set2;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeCollection(this.villageChunks, FriendlyByteBuf::writeSectionPos);
        friendlyByteBuf.writeCollection(this.notVillageChunks, FriendlyByteBuf::writeSectionPos);
    }

    public ResourceLocation id() {
        return ID;
    }

    public Set<SectionPos> villageChunks() {
        return this.villageChunks;
    }

    public Set<SectionPos> notVillageChunks() {
        return this.notVillageChunks;
    }
}

