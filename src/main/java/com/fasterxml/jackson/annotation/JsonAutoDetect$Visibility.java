package com.fasterxml.jackson.annotation;

import java.lang.reflect.Member;
import java.lang.reflect.Modifier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum JsonAutoDetect$Visibility {
    ANY,
    NON_PRIVATE,
    PROTECTED_AND_PUBLIC,
    PUBLIC_ONLY,
    NONE,
    DEFAULT;

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public boolean isVisible(Member var1) {
        switch (this) {
            case ANY:
                return true;
            case NONE:
                return false;
            case NON_PRIVATE:
                return !Modifier.isPrivate(var1.getModifiers());
            case PROTECTED_AND_PUBLIC:
                if (Modifier.isProtected(var1.getModifiers())) {
                    return true;
                }
            case PUBLIC_ONLY:
                return Modifier.isPublic(var1.getModifiers());
            default:
                return false;
        }
    }
}

