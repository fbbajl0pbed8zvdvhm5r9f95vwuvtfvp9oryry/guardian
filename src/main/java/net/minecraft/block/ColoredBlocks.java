package net.minecraft.block;

import net.minecraft.item.DyeColor;

public class ColoredBlocks {
    public static Block wool(DyeColor dyeColor) {
        switch (dyeColor) {
            case WHITE:
            default:
                return Blocks.WHITE_WOOL;
            case ORANGE:
                return Blocks.ORANGE_WOOL;
            case MAGENTA:
                return Blocks.MAGENTA_WOOL;
            case LIGHT_BLUE:
                return Blocks.LIGHT_BLUE_WOOL;
            case YELLOW:
                return Blocks.YELLOW_WOOL;
            case LIME:
                return Blocks.LIME_WOOL;
            case PINK:
                return Blocks.PINK_WOOL;
            case GRAY:
                return Blocks.GRAY_WOOL;
            case SILVER:
                return Blocks.LIGHT_GRAY_WOOL;
            case CYAN:
                return Blocks.CYAN_WOOL;
            case PURPLE:
                return Blocks.PURPLE_WOOL;
            case BLUE:
                return Blocks.BLUE_WOOL;
            case BROWN:
                return Blocks.BROWN_WOOL;
            case GREEN:
                return Blocks.GREEN_WOOL;
            case RED:
                return Blocks.RED_WOOL;
            case BLACK:
                return Blocks.BLACK_WOOL;
        }
    }

    public static Block concrete(DyeColor dyeColor) {
        switch (dyeColor) {
            case WHITE:
            default:
                return Blocks.WHITE_CONCRETE;
            case ORANGE:
                return Blocks.ORANGE_CONCRETE;
            case MAGENTA:
                return Blocks.MAGENTA_CONCRETE;
            case LIGHT_BLUE:
                return Blocks.LIGHT_BLUE_CONCRETE;
            case YELLOW:
                return Blocks.YELLOW_CONCRETE;
            case LIME:
                return Blocks.LIME_CONCRETE;
            case PINK:
                return Blocks.PINK_CONCRETE;
            case GRAY:
                return Blocks.GRAY_CONCRETE;
            case SILVER:
                return Blocks.LIGHT_GRAY_CONCRETE;
            case CYAN:
                return Blocks.CYAN_CONCRETE;
            case PURPLE:
                return Blocks.PURPLE_CONCRETE;
            case BLUE:
                return Blocks.BLUE_CONCRETE;
            case BROWN:
                return Blocks.BROWN_CONCRETE;
            case GREEN:
                return Blocks.GREEN_CONCRETE;
            case RED:
                return Blocks.RED_CONCRETE;
            case BLACK:
                return Blocks.BLACK_CONCRETE;
        }
    }
}

