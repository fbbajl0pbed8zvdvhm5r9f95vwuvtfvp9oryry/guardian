package net.minecraft.server.command;

import net.minecraft.command.CommandSource;
import net.minecraft.util.Language;
import net.minecraft.util.math.BlockPos;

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
    public void method_3331(String var1) {
        this.text.append(var1);
    }

    @Override
    public boolean canUseCommand(int var1, String var2) {
        return true;
    }

    @Override
    public String translate(String var1, Object... var2) {
        return Language.getInstance().translate(var1, var2);
    }

    @Override
    public BlockPos getPosition() {
        return new BlockPos(0, 0, 0);
    }
}

