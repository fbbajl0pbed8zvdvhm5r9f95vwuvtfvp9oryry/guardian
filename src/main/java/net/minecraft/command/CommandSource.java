package net.minecraft.command;

import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public interface CommandSource {
    String getTranslationKey();

    Text getName();

    void sendMessage(Text text);

    boolean canUseCommand(int permissionLevel, String commandLiteral);

    BlockPos getPosition();

    World getWorld();
}

