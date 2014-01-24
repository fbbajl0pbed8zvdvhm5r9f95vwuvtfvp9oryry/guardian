package net.minecraft.text;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface Text extends Iterable {
    Text setStyle(Style style);

    Style getStyle();

    Text append(String string);

    Text append(Text text);

    String getContent();

    String getString();

    @Environment(EnvType.CLIENT)
    String getFormattedString();

    List getSiblings();

    Text copy();
}

