package net.minecraft.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.SignUpdateS2CPacket;

public class SignBlockEntity extends BlockEntity {
    public String[] lines = new String[]{"", "", "", ""};
    public int currentRow = -1;
    private boolean editable = true;
    private PlayerEntity player;

    @Override
    public void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putString("Text1", this.lines[0]);
        var1.putString("Text2", this.lines[1]);
        var1.putString("Text3", this.lines[2]);
        var1.putString("Text4", this.lines[3]);
    }

    @Override
    public void readNbt(NbtCompound var1) {
        this.editable = false;
        super.readNbt(var1);

        for (int var2 = 0; var2 < 4; var2++) {
            this.lines[var2] = var1.getString("Text" + (var2 + 1));
            if (this.lines[var2].length() > 15) {
                this.lines[var2] = this.lines[var2].substring(0, 15);
            }
        }
    }

    @Override
    public Packet createUpdatePacket() {
        String[] var1 = new String[4];
        System.arraycopy(this.lines, 0, var1, 0, 4);
        return new SignUpdateS2CPacket(this.x, this.y, this.z, var1);
    }

    public boolean isEditable() {
        return this.editable;
    }

    @Environment(EnvType.CLIENT)
    public void setEditable(boolean var1) {
        this.editable = var1;
        if (!var1) {
            this.player = null;
        }
    }

    public void setPlayer(PlayerEntity var1) {
        this.player = var1;
    }

    public PlayerEntity getPlayer() {
        return this.player;
    }
}

