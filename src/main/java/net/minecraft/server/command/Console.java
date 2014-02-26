package net.minecraft.server.command;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.command.CommandSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class Console implements CommandSource {
    public static final Console INSTANCE = new Console();
    private StringBuffer text = new StringBuffer();

    @Environment(EnvType.SERVER)
    public void destroy() {
        this.text.setLength(0);
    }

    @Override
    public Text getName() {
        return new LiteralText(this.getTranslationKey());
    }

    @Environment(EnvType.SERVER)
    public String getTextAsString() {
        return this.text.toString();
    }

    @Override
    public String getTranslationKey() {
        return "Rcon";
    }

    @Override
    public boolean canUseCommand(int var1, String var2) {
        return true;
    }

    @Override
    public void sendMessage(Text var1) {
        this.text.append(var1.asUnformattedString());
    }

    @Override
    public World getWorld() {
        return MinecraftServer.getServer().getWorld();
    }

    @Override
    public BlockPos getPosition() {
        return new BlockPos(0, 0, 0);
    }
}

