package net.minecraft;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import net.minecraft.server.command.CommandOutput;
import net.minecraft.text.Text;
import net.minecraft.world.CommandBlockExecutor;
import net.minecraft.world.GameRules;

public class class_1918$class_11874 implements CommandOutput, AutoCloseable {
    private static final DateTimeFormatter field_62432 = DateTimeFormatter.ofPattern("HH:mm:ss", Locale.ROOT);
    private boolean field_62433;

    protected class_1918$class_11874(final CommandBlockExecutor commandBlockExecutor) {
        this.field_62431 = commandBlockExecutor;
    }

    @Override
    public boolean shouldReceiveFeedback() {
        return !this.field_62433 && this.field_62431.getWorld().getGameRules().getBoolean(GameRules.SEND_COMMAND_FEEDBACK);
    }

    @Override
    public boolean shouldTrackOutput() {
        return !this.field_62433;
    }

    @Override
    public boolean shouldBroadcastConsoleToOps() {
        return !this.field_62433 && this.field_62431.getWorld().getGameRules().getBoolean(GameRules.COMMAND_BLOCK_OUTPUT);
    }

    @Override
    public void sendMessage(Text message) {
        if (!this.field_62433) {
            this.field_62431.lastOutput = Text.literal("[" + field_62432.format(ZonedDateTime.now()) + "] ").append(message);
            this.field_62431.markDirty();
        }
    }

    @Override
    public void close() throws Exception {
        this.field_62433 = true;
    }
}

