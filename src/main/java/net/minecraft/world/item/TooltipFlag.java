package net.minecraft.world.item;

public interface TooltipFlag {
    boolean isAdvanced();

    enum Default implements TooltipFlag {
        NORMAL(false),
        ADVANCED(true);

        private final boolean advanced;

        Default(boolean bl) {
            this.advanced = bl;
        }

        @Override
        public boolean isAdvanced() {
            return this.advanced;
        }
    }
}

