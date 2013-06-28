package net.minecraft.server.command;

import net.minecraft.command.CommandSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.ChatMessage;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class Console implements CommandSource {
    public static final Console INSTANCE = new Console();
    private StringBuffer text = new StringBuffer();

    public void destroy() {
        this.text.setLength(0);
    }

    public String getTextAsString() {
        return this.text.toString();
    }

    @Override
    public String getUsername() {
        return "Rcon";
    }

    @Override
    public void method_5505(ChatMessage var1) {
        this.text.append(var1.toString());
    }

    @Override
    public boolean canUseCommand(int var1, String var2) {
        return true;
    }

    @Override
    public BlockPos getPosition() {
        return new BlockPos(0, 0, 0);
    }

    @Override
    public World getWorld() {
        return MinecraftServer.getServer().getWorld();
    }
}

