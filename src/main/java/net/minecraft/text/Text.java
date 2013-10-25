package net.minecraft.text;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface Text extends Iterable {
    Text setStyle(Style style);

    Style getStyle();

    Text append(String text);

    Text append(Text text);

    String computeValue();

    String asUnformattedString();

    @Environment(EnvType.CLIENT)
    String asFormattedString();

    List getSiblings();

    Text copy();
}

