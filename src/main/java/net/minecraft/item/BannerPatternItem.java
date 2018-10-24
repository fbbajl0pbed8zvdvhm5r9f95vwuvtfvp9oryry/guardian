package net.minecraft.item;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.banner.BannerPattern;
import net.minecraft.text.Formatting;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.World;

public class BannerPatternItem extends Item {
    private final BannerPattern pattern;

    public BannerPatternItem(BannerPattern bannerPattern, Item.Properties properties) {
        super(properties);
        this.pattern = bannerPattern;
    }

    public BannerPattern getPattern() {
        return this.pattern;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, @Nullable World world, List<Text> list, TooltipFlag tooltipFlag) {
        list.add(this.getDescription().setFormatting(Formatting.GRAY));
    }

    @Environment(EnvType.CLIENT)
    public Text getDescription() {
        return new TranslatableText(this.getTranslationKey() + ".desc");
    }
}

