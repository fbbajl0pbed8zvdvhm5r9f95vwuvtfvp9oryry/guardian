package net.minecraft.block.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.resource.Identifier;

public class JigsawBlockEntity extends BlockEntity {
    private Identifier attachmentType = new Identifier("empty");
    private Identifier targetPool = new Identifier("empty");
    private String finalState = "minecraft:air";

    public JigsawBlockEntity(BlockEntityType<?> blockEntityType) {
        super(blockEntityType);
    }

    public JigsawBlockEntity() {
        this(BlockEntityType.JIGSAW);
    }

    @Environment(EnvType.CLIENT)
    public Identifier getAttachmentType() {
        return this.attachmentType;
    }

    @Environment(EnvType.CLIENT)
    public Identifier getTargetPool() {
        return this.targetPool;
    }

    @Environment(EnvType.CLIENT)
    public String getFinalState() {
        return this.finalState;
    }

    @Environment(EnvType.CLIENT)
    public void setAttachmentType(Identifier identifier) {
        this.attachmentType = identifier;
    }

    @Environment(EnvType.CLIENT)
    public void setTargetPool(Identifier identifier) {
        this.targetPool = identifier;
    }

    @Environment(EnvType.CLIENT)
    public void setFinalState(String string) {
        this.finalState = string;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        nbtCompound.putString("attachement_type", this.attachmentType.toString());
        nbtCompound.putString("target_pool", this.targetPool.toString());
        nbtCompound.putString("final_state", this.finalState);
        return nbtCompound;
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        this.attachmentType = new Identifier(nbtCompound.getString("attachement_type"));
        this.targetPool = new Identifier(nbtCompound.getString("target_pool"));
        this.finalState = nbtCompound.getString("final_state");
    }

    @Nullable
    @Override
    public BlockEntityUpdateS2CPacket createUpdatePacket() {
        return new BlockEntityUpdateS2CPacket(this.pos, 12, this.toNbt());
    }

    @Override
    public NbtCompound toNbt() {
        return this.writeNbt(new NbtCompound());
    }
}

