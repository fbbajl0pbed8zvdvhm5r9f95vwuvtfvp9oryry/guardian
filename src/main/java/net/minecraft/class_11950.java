package net.minecraft;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_11950 extends class_11954 {
    public float field_62665;
    public float field_62666;
    public List<class_11950.class_11951> field_62667 = new ArrayList<>();

    @Environment(EnvType.CLIENT)
    public record class_11951(int color, int height) {
    }
}

