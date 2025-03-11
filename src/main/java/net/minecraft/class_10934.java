package net.minecraft;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record class_10934(
    boolean missing,
    double serverEntityX,
    double serverEntityY,
    double serverEntityZ,
    double deltaMovementX,
    double deltaMovementY,
    double deltaMovementZ,
    float eyeHeight,
    @Nullable class_10933 hitboxes
) {
    public class_10934(boolean bl) {
        this(bl, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0F, null);
    }
}

