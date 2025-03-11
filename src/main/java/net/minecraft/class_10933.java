package net.minecraft;

import com.google.common.collect.ImmutableList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record class_10933(double viewX, double viewY, double viewZ, ImmutableList<class_10932> hitboxes) {
}

