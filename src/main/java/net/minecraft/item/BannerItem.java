package net.minecraft.item;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.banner.BannerPattern;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.text.Formatting;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_95557247;
import net.minecraft.world.World;
import org.apache.commons.lang3.Validate;

public class BannerItem extends WheatSeedsItem {
    public BannerItem(Block block, Block block2, Item.Properties properties) {
        super(block, block2, properties);
        Validate.isInstanceOf(C_95557247.class, block);
        Validate.isInstanceOf(C_95557247.class, block2);
    }

    @Environment(EnvType.CLIENT)
    public static void addHoverText(ItemStack itemStack, List<Text> list) {
        NbtCompound nbtCompound = itemStack.getNbt("BlockEntityTag");
        if (nbtCompound != null && nbtCompound.contains("Patterns")) {
            NbtList nbtList = nbtCompound.getList("Patterns", 10);

            for (int i = 0; i < nbtList.size() && i < 6; i++) {
                NbtCompound nbtCompound2 = nbtList.getCompound(i);
                DyeColor dyeColor = DyeColor.byId(nbtCompound2.getInt("Color"));
                BannerPattern bannerPattern = BannerPattern.byId(nbtCompound2.getString("Pattern"));
                if (bannerPattern != null) {
                    list.add(new TranslatableText("block.minecraft.banner." + bannerPattern.getName() + '.' + dyeColor.getKey()).setFormatting(Formatting.GRAY));
                }
            }
        }
    }

    public DyeColor getBaseColor() {
        return ((C_95557247)this.getBlock()).m_34214788();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, @Nullable World world, List<Text> list, TooltipFlag tooltipFlag) {
        addHoverText(itemStack, list);
    }
}

