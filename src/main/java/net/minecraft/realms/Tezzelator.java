package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.Tesselator;

@Environment(EnvType.CLIENT)
public class Tezzelator {
    public static Tesselator tesselator = Tesselator.getInstance();
    public static final Tezzelator INSTANCE = new Tezzelator();
}

