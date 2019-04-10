package net.minecraft.unmapped;

import com.mojang.datafixers.DSL.TypeReference;
import net.minecraft.datafixer.TypeReferences;

public enum C_49339849 {
    LEVEL(TypeReferences.LEVEL),
    PLAYER(TypeReferences.PLAYER),
    CHUNK(TypeReferences.CHUNK),
    HOTBAR(TypeReferences.HOTBAR),
    OPTIONS(TypeReferences.OPTIONS),
    STRUCTURE(TypeReferences.STRUCTURE),
    STATS(TypeReferences.STATS),
    SAVED_DATA(TypeReferences.SAVED_DATA),
    ADVANCEMENTS(TypeReferences.ADVANCEMENTS),
    POI_CHUNK(TypeReferences.f_41458580);

    private final TypeReference f_37337866;

    C_49339849(TypeReference typeReference) {
        this.f_37337866 = typeReference;
    }

    public TypeReference m_80683953() {
        return this.f_37337866;
    }
}

