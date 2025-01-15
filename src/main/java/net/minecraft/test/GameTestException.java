package net.minecraft.test;

import net.minecraft.text.Text;

public class GameTestException extends RuntimeException {
    protected final Text message;
    protected final int tick;

    public GameTestException(Text message, int tick) {
        super(message.getString());
        this.message = message;
        this.tick = tick;
    }

    public Text getText() {
        return Text.translatable("test.error.tick", this.message, this.tick);
    }

    @Override
    public String getMessage() {
        return this.getText().getString();
    }
}

