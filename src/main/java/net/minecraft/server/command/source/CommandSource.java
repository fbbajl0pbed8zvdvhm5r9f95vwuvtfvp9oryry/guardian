package net.minecraft.server.command.source;

import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3i;

public interface CommandSource {
    String getCommandSourceName();

    void sendMessage(Text text);

    boolean canUseCommand(int i, String string);

    Vec3i getCommandSourceBlockPos();
}

