package net.minecraft.client.command;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface CommandSuggestionsConsumer {
    void accept(String... strings);
}

