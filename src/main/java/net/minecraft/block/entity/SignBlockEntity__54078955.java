package net.minecraft.block.entity;

import net.minecraft.entity.Entity;
import net.minecraft.server.command.source.CommandResults__Type;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

class SignBlockEntity__54078955 implements CommandSource {
    SignBlockEntity__54078955(SignBlockEntity var1) {
        this.f_08873447 = var1;
    }

    @Override
    public String getName() {
        return "Sign";
    }

    @Override
    public Text getDisplayName() {
        return new LiteralText(this.getName());
    }

    @Override
    public void sendMessage(Text var1) {
    }

    @Override
    public boolean canUseCommand(int var1, String var2) {
        return true;
    }

    @Override
    public BlockPos getCommandSourceBlockPos() {
        return this.f_08873447.pos;
    }

    @Override
    public Vec3d getCommandSourcePos() {
        return new Vec3d(this.f_08873447.pos.getX() + 0.5, this.f_08873447.pos.getY() + 0.5, this.f_08873447.pos.getZ() + 0.5);
    }

    @Override
    public World getCommandSourceWorld() {
        return this.f_08873447.world;
    }

    @Override
    public Entity asEntity() {
        return null;
    }

    @Override
    public boolean sendCommandSuccessToOps() {
        return false;
    }

    @Override
    public void addResult(CommandResults__Type var1, int var2) {
    }
}

