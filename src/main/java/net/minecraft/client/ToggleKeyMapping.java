package net.minecraft.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.BooleanSupplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ToggleKeyMapping extends KeyMapping {
    private final BooleanSupplier needsToggle;

    public ToggleKeyMapping(String name, int i, String category, BooleanSupplier needsToggle) {
        super(name, InputConstants.Type.KEYSYM, i, category);
        this.needsToggle = needsToggle;
    }

    @Override
    public void setDown(boolean value) {
        if (this.needsToggle.getAsBoolean()) {
            if (value) {
                super.setDown(!this.isDown());
            }
        } else {
            super.setDown(value);
        }
    }
}

