package net.minecraft.server.command;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.command.CommandSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.SERVER)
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
    public String getTranslationKey() {
        return "Rcon";
    }

    @Override
    public Text getName() {
        return new LiteralText(this.getTranslationKey());
    }

    @Override
    public void sendMessage(Text var1) {
        this.text.append(var1.asUnformattedString());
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

