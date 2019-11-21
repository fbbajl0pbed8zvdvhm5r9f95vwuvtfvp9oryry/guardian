package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.AnimationResourceMetadata;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public final class class_1058$class_4727 {
    private final Identifier field_21753;
    private final int field_21754;
    private final int field_21755;
    private final AnimationResourceMetadata field_21756;

    public class_1058$class_4727(Identifier identifier, int i, int j, AnimationResourceMetadata animationResourceMetadata) {
        this.field_21753 = identifier;
        this.field_21754 = i;
        this.field_21755 = j;
        this.field_21756 = animationResourceMetadata;
    }

    public Identifier method_24121() {
        return this.field_21753;
    }

    public int method_24123() {
        return this.field_21754;
    }

    public int method_24125() {
        return this.field_21755;
    }
}

