package net.minecraft.server;

import net.minecraft.locale.Language;
import net.minecraft.server.command.source.CommandSource;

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
    public String getCommandSourceName() {
        return "Rcon";
    }

    @Override
    public void sendMessage(String var1) {
        this.text.append(var1);
    }

    @Override
    public boolean canUseCommand(String var1) {
        return true;
    }

    @Override
    public String sendMessage(String var1, Object... var2) {
        return Language.getInstance().translate(var1, var2);
    }
}

