package net.minecraft.command;

import net.minecraft.class_2599;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public interface CommandSource {
    String getTranslationKey();

    Text getName();

    void sendMessage(Text text);

    boolean canUseCommand(int permissionLevel, String commandLiteral);

    BlockPos getBlockPos();

    Vec3d getPos();

    World getWorld();

    Entity getEntity();

    boolean sendCommandFeedback();

    void method_10786(class_2599 enum_, int i);
}

