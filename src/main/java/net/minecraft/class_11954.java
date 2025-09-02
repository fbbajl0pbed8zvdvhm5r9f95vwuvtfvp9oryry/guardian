package net.minecraft;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.BlockPos;

@Environment(EnvType.CLIENT)
public class class_11954 {
    public BlockPos field_62673 = BlockPos.ORIGIN;
    public BlockState field_62674 = Blocks.AIR.getDefaultState();
    public BlockEntityType<?> field_62675 = BlockEntityType.TEST_BLOCK;
    public int field_62676;
    @Nullable
    public ModelCommandRenderer.CrumblingOverlayCommand field_62677;

    public static void method_74399(BlockEntity blockEntity, class_11954 lvt1, @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand) {
        lvt1.field_62673 = blockEntity.getPos();
        lvt1.field_62674 = blockEntity.getCachedState();
        lvt1.field_62675 = blockEntity.getType();
        lvt1.field_62676 = blockEntity.getWorld() != null ? WorldRenderer.getLightmapCoordinates(blockEntity.getWorld(), blockEntity.getPos()) : 15728880;
        lvt1.field_62677 = crumblingOverlayCommand;
    }

    public void method_74400(CrashReportSection crashReportSection) {
        crashReportSection.add("BlockEntityRenderState", this.getClass().getCanonicalName());
        crashReportSection.add("Position", this.field_62673);
        crashReportSection.add("Block state", this.field_62674::toString);
    }
}

