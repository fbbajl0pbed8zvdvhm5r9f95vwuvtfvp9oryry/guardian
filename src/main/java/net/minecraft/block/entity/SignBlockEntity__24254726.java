package net.minecraft.block.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.command.source.CommandResults__Type;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

class SignBlockEntity__24254726 implements CommandSource {
    SignBlockEntity__24254726(SignBlockEntity var1, PlayerEntity var2) {
        this.f_72237281 = var1;
        this.f_84207635 = var2;
    }

    @Override
    public String getName() {
        return this.f_84207635.getName();
    }

    @Override
    public Text getDisplayName() {
        return this.f_84207635.getDisplayName();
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
        return this.f_72237281.pos;
    }

    @Override
    public Vec3d getCommandSourcePos() {
        return new Vec3d(this.f_72237281.pos.getX() + 0.5, this.f_72237281.pos.getY() + 0.5, this.f_72237281.pos.getZ() + 0.5);
    }

    @Override
    public World getCommandSourceWorld() {
        return this.f_84207635.getCommandSourceWorld();
    }

    @Override
    public Entity asEntity() {
        return this.f_84207635;
    }

    @Override
    public boolean sendCommandSuccessToOps() {
        return false;
    }

    @Override
    public void addResult(CommandResults__Type var1, int var2) {
        SignBlockEntity.m_09542759(this.f_72237281).add(this, var1, var2);
    }
}

