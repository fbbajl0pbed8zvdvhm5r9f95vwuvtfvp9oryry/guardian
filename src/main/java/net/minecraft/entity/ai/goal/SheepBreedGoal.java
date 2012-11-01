package net.minecraft.entity.ai.goal;

import net.minecraft.crafting.CraftingManager;
import net.minecraft.entity.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.mob.passive.animal.SheepEntity;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class SheepBreedGoal extends AnimalBreedGoal {
    private final CraftingInventory inventory = new CraftingInventory(new SheepBreedGoal__8171201(this), 2, 1);

    public SheepBreedGoal(AnimalEntity var1, float var2) {
        super(var1, var2);
        this.inventory.setItem(0, new ItemStack(Item.DYE, 1, 0));
        this.inventory.setItem(1, new ItemStack(Item.DYE, 1, 0));
    }

    @Override
    protected void afterChildMade(AnimalEntity var1, AnimalEntity var2, AnimalEntity var3) {
        super.afterChildMade(var1, var2, var3);
        if (var1 instanceof SheepEntity && var2 instanceof SheepEntity && var3 instanceof SheepEntity) {
            int var4 = this.getColorForOffspring(var1, var2);
            ((SheepEntity)var3).setColor(15 - var4);
        }
    }

    private int getColorForOffspring(AnimalEntity var1, AnimalEntity var2) {
        int var3 = this.getColorMetadata(var1);
        int var4 = this.getColorMetadata(var2);
        this.inventory.getItem(0).setDamage(var3);
        this.inventory.getItem(1).setDamage(var4);
        ItemStack var5 = CraftingManager.getInstance().getResult(this.inventory, ((SheepEntity)var1).world);
        int var6;
        if (var5 != null && var5.getItem().id == Item.DYE.id) {
            var6 = var5.getMetadata();
        } else {
            var6 = this.world.random.nextFloat() > 0.5F ? var3 : var4;
        }

        return var6;
    }

    private int getColorMetadata(AnimalEntity var1) {
        return 15 - ((SheepEntity)var1).getColor();
    }
}

