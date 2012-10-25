package net.minecraft.command;

import net.minecraft.util.math.BlockPos;

public interface CommandSource {
    String getUsername();

    void method_3331(String string);

    boolean canUseCommand(int permissionLevel, String commandLiteral);

    String translate(String key, Object... objects);

    BlockPos getPosition();
}

