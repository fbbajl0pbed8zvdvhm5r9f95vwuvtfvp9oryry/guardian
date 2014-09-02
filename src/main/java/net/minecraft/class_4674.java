package net.minecraft;

import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

class class_4674 implements CommandSource {
    class_4674(SignBlockEntity var1, PlayerEntity var2) {
        this.field_9860 = var1;
        this.field_9859 = var2;
    }

    @Override
    public String getTranslationKey() {
        return this.field_9859.getTranslationKey();
    }

    @Override
    public Text getName() {
        return this.field_9859.getName();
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
        return this.field_9860.pos;
    }

    @Override
    public Vec3d getPos() {
        return new Vec3d(this.field_9860.pos.getX() + 0.5, this.field_9860.pos.getY() + 0.5, this.field_9860.pos.getZ() + 0.5);
    }

    @Override
    public World getWorld() {
        return this.field_9859.getWorld();
    }

    @Override
    public Entity getEntity() {
        return this.field_9859;
    }

    @Override
    public boolean sendCommandFeedback() {
        return false;
    }

    @Override
    public void method_10786(class_2599 var1, int var2) {
        SignBlockEntity.method_8994(this.field_9860).method_10792(this, var1, var2);
    }
}

