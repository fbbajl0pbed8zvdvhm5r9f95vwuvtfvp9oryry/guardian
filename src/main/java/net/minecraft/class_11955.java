package net.minecraft;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.StructureBoxRendering;

@Environment(EnvType.CLIENT)
public class class_11955 extends class_11954 {
    public boolean field_62678;
    public StructureBoxRendering.RenderMode field_62679;
    public StructureBoxRendering.StructureBox field_62680;
    @Nullable
    public class_11955.class_11956[] field_62681;
    @Nullable
    public boolean[] field_62682;

    @Environment(EnvType.CLIENT)
    public enum class_11956 {
        AIR,
        BARRIER,
        LIGHT,
        STRUCUTRE_VOID;
    }
}

