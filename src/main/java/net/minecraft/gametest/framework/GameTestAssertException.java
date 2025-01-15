package net.minecraft.gametest.framework;

import net.minecraft.network.chat.Component;

public class GameTestAssertException extends RuntimeException {
    protected final Component message;
    protected final int tick;

    public GameTestAssertException(Component component, int i) {
        super(component.getString());
        this.message = component;
        this.tick = i;
    }

    public Component getDescription() {
        return Component.translatable("test.error.tick", this.message, this.tick);
    }

    @Override
    public String getMessage() {
        return this.getDescription().getString();
    }
}

