package net.minecraft.item;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.world.InteractionHand;

public class DyeItem extends Item {
    private static final Map<DyeColor, DyeItem> COLORS = Maps.newEnumMap(DyeColor.class);
    private final DyeColor color;

    public DyeItem(DyeColor dyeColor, Item.Properties properties) {
        super(properties);
        this.color = dyeColor;
        COLORS.put(dyeColor, this);
    }

    @Override
    public boolean interact(ItemStack itemStack, PlayerEntity playerEntity, LivingEntity livingEntity, InteractionHand interactionHand) {
        if (livingEntity instanceof SheepEntity) {
            SheepEntity sheepEntity = (SheepEntity)livingEntity;
            if (sheepEntity.isAlive() && !sheepEntity.isSheared() && sheepEntity.getColor() != this.color) {
                sheepEntity.setColor(this.color);
                itemStack.decrease(1);
            }

            return true;
        } else {
            return false;
        }
    }

    public DyeColor getColor() {
        return this.color;
    }

    public static DyeItem byColor(DyeColor dyeColor) {
        return COLORS.get(dyeColor);
    }
}

