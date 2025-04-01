package net.minecraft.world.entity.pets;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class PetCreeper extends AbstractPet {
    public PetCreeper(EntityType<? extends PetCreeper> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return false;
    }
}

