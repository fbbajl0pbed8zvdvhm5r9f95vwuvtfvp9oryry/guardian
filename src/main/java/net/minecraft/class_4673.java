package net.minecraft;

import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.Entity;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

class class_4673 implements CommandSource {
    class_4673(SignBlockEntity var1) {
        this.field_9858 = var1;
    }

    @Override
    public String getTranslationKey() {
        return "Sign";
    }

    @Override
    public Text getName() {
        return new LiteralText(this.getTranslationKey());
    }

    @Override
    public void sendMessage(Text var1) {
    }

    @Override
    public boolean canUseCommand(int var1, String var2) {
        return true;
    }

    @Override
    public BlockPos getBlockPos() {
        return this.field_9858.pos;
    }

    @Override
    public Vec3d getPos() {
        return new Vec3d(this.field_9858.pos.getX() + 0.5, this.field_9858.pos.getY() + 0.5, this.field_9858.pos.getZ() + 0.5);
    }

    @Override
    public World getWorld() {
        return this.field_9858.world;
    }

    @Override
    public Entity getEntity() {
        return null;
    }

    @Override
    public boolean sendCommandFeedback() {
        return false;
    }

    @Override
    public void method_10786(class_2599 var1, int var2) {
    }
}

