package net.minecraft.command;

import net.minecraft.text.ChatMessage;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public interface CommandSource {
    String getUsername();

    void method_5505(ChatMessage chatMessage);

    boolean canUseCommand(int permissionLevel, String commandLiteral);

    BlockPos getPosition();

    World getWorld();
}

