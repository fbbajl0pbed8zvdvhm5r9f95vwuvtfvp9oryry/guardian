package net.minecraft.world.level.block.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;

public class JigsawBlockEntity extends BlockEntity {
    private ResourceLocation attachementType;
    private ResourceLocation targetPool;
    private String finalState;

    public JigsawBlockEntity(BlockEntityType<?> blockEntityType) {
        super(blockEntityType);
        this.attachementType = new ResourceLocation("empty");
        this.targetPool = new ResourceLocation("empty");
        this.finalState = "minecraft:air";
    }

    public JigsawBlockEntity() {
        this(BlockEntityType.JIGSAW);
    }

    @Environment(EnvType.CLIENT)
    public ResourceLocation getAttachementType() {
        return this.attachementType;
    }

    @Environment(EnvType.CLIENT)
    public ResourceLocation getTargetPool() {
        return this.targetPool;
    }

    @Environment(EnvType.CLIENT)
    public String getFinalState() {
        return this.finalState;
    }

    public void setAttachementType(ResourceLocation resourceLocation) {
        this.attachementType = resourceLocation;
    }

    public void setTargetPool(ResourceLocation resourceLocation) {
        this.targetPool = resourceLocation;
    }

    public void setFinalState(String string) {
        this.finalState = string;
    }

    public CompoundTag save(CompoundTag compoundTag) {
        super.save(compoundTag);
        compoundTag.putString("attachement_type", this.attachementType.toString());
        compoundTag.putString("target_pool", this.targetPool.toString());
        compoundTag.putString("final_state", this.finalState);
        return compoundTag;
    }

    public void load(CompoundTag compoundTag) {
        super.load(compoundTag);
        this.attachementType = new ResourceLocation(compoundTag.getString("attachement_type"));
        this.targetPool = new ResourceLocation(compoundTag.getString("target_pool"));
        this.finalState = compoundTag.getString("final_state");
    }

    @Nullable
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return new ClientboundBlockEntityDataPacket(this.worldPosition, 12, this.getUpdateTag());
    }

    public CompoundTag getUpdateTag() {
        return this.save(new CompoundTag());
    }
}

