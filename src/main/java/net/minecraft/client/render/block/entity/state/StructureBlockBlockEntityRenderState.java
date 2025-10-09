package net.minecraft.client.render.block.entity.state;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.StructureBoxRendering;

@Environment(EnvType.CLIENT)
public class StructureBlockBlockEntityRenderState extends BlockEntityRenderState {
    public boolean visible;
    public StructureBoxRendering.RenderMode renderMode;
    public StructureBoxRendering.StructureBox structureBox;
    @Nullable
    public StructureBlockBlockEntityRenderState.InvisibleRenderType[] invisibleBlocks;
    @Nullable
    public boolean[] field_62682;

    @Environment(EnvType.CLIENT)
    public enum InvisibleRenderType {
        AIR,
        BARRIER,
        LIGHT,
        STRUCTURE_VOID;
    }
}

