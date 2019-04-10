package net.minecraft.unmapped;

import com.mojang.datafixers.DSL.TypeReference;
import net.minecraft.datafixer.TypeReferences;

public enum C_2536913 {
    f_2376948(TypeReferences.LEVEL),
    f_3822165(TypeReferences.PLAYER),
    f_4049489(TypeReferences.CHUNK),
    f_5130678(TypeReferences.HOTBAR),
    f_9257267(TypeReferences.OPTIONS),
    f_9621534(TypeReferences.STRUCTURE),
    f_2783063(TypeReferences.STATS),
    f_9462061(TypeReferences.SAVED_DATA),
    f_1988964(TypeReferences.ADVANCEMENTS),
    f_2011378(TypeReferences.f_7412863);

    private final TypeReference f_2078042;

    C_2536913(TypeReference typeReference) {
        this.f_2078042 = typeReference;
    }

    public TypeReference m_2097804() {
        return this.f_2078042;
    }
}

