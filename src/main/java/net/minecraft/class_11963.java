package net.minecraft;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.DecoratedPotBlockEntity;
import net.minecraft.block.entity.Sherds;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class class_11963 extends class_11954 {
    public float field_62713;
    @Nullable
    public DecoratedPotBlockEntity.WobbleType field_62714;
    public float field_62715;
    public Sherds field_62716 = Sherds.DEFAULT;
    public Direction field_62717 = Direction.NORTH;
}

