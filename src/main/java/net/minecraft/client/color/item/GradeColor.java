package net.minecraft.client.color.item;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.MobTrophyBlock;

@Environment(EnvType.CLIENT)
public record GradeColor() implements ItemTintSource {
    public static final MapCodec<GradeColor> MAP_CODEC = MapCodec.unit(new GradeColor());

    @Override
    public int calculate(ItemStack itemStack, @Nullable ClientLevel clientLevel, @Nullable LivingEntity livingEntity) {
        BlockItemStateProperties blockItemStateProperties = itemStack.get(DataComponents.BLOCK_STATE);
        if (blockItemStateProperties != null) {
            MobTrophyBlock.Grade grade = blockItemStateProperties.get(MobTrophyBlock.GRADE);
            if (grade != null) {
                return ARGB.opaque(grade.color());
            }
        }

        return ARGB.opaque(MobTrophyBlock.Grade.GRASS.color());
    }

    @Override
    public MapCodec<GradeColor> type() {
        return MAP_CODEC;
    }
}

