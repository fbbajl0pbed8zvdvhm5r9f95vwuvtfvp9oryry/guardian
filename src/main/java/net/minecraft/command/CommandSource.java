package net.minecraft.command;

public interface CommandSource {
    String getUsername();

    void method_3331(String string);

    boolean method_3333(String string);

    String translate(String key, Object... objects);
}

