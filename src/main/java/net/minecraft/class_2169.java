package net.minecraft;

import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class class_2169 implements NamedScreenHandlerFactory {
    private final World field_9246;
    private final BlockPos field_9247;

    public class_2169(World var1, BlockPos var2) {
        this.field_9246 = var1;
        this.field_9247 = var2;
    }

    @Override
    public String getTranslationKey() {
        return "anvil";
    }

    @Override
    public boolean hasCustomName() {
        return false;
    }

    @Override
    public Text getName() {
        return new TranslatableText(Blocks.ANVIL.getTranslationKey() + ".name");
    }

    @Override
    public ScreenHandler createScreenHandler(PlayerInventory var1, PlayerEntity var2) {
        return new AnvilScreenHandler(var1, this.field_9246, this.field_9247, var2);
    }

    @Override
    public String getId() {
        return "minecraft:anvil";
    }
}

