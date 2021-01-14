package net.minecraft.world;

public enum InteractionResult {
    SUCCESS,
    CONSUME,
    PASS,
    FAIL;

    public boolean consumesAction() {
        return this == SUCCESS || this == CONSUME;
    }

    public boolean shouldSwing() {
        return this == SUCCESS;
    }

    public static InteractionResult sidedSuccess(boolean isClientSide) {
        return isClientSide ? SUCCESS : CONSUME;
    }
}

