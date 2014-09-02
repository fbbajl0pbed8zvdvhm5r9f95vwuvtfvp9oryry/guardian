package net.minecraft;

import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.CraftingScreenHandler;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class class_2179 implements NamedScreenHandlerFactory {
    private final World field_9347;
    private final BlockPos field_9348;

    public class_2179(World var1, BlockPos var2) {
        this.field_9347 = var1;
        this.field_9348 = var2;
    }

    @Override
    public String getTranslationKey() {
        return null;
    }

    @Override
    public boolean hasCustomName() {
        return false;
    }

    @Override
    public Text getName() {
        return new TranslatableText(Blocks.CRAFTING_TABLE.getTranslationKey() + ".name");
    }

    @Override
    public ScreenHandler createScreenHandler(PlayerInventory var1, PlayerEntity var2) {
        return new CraftingScreenHandler(var1, this.field_9347, this.field_9348);
    }

    @Override
    public String getId() {
        return "minecraft:crafting_table";
    }
}

