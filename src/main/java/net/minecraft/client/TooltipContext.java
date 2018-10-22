package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface TooltipContext {
    boolean isAdvanced();

    @Environment(EnvType.CLIENT)
    enum TooltipType implements TooltipContext {
        NORMAL(false),
        ADVANCED(true);

        private final boolean advanced;

        TooltipType(boolean bl) {
            this.advanced = bl;
        }

        @Override
        public boolean isAdvanced() {
            return this.advanced;
        }
    }
}

