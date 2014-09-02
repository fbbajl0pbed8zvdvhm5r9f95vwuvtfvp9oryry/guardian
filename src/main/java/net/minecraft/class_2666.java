package net.minecraft;

import java.util.Random;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TraderOfferList;

class class_2666 implements class_2668 {
    public ItemStack field_12116;
    public class_2669 field_12117;
    public ItemStack field_12118;
    public class_2669 field_12119;

    public class_2666(Item var1, class_2669 var2, Item var3, class_2669 var4) {
        this.field_12116 = new ItemStack(var1);
        this.field_12117 = var2;
        this.field_12118 = new ItemStack(var3);
        this.field_12119 = var4;
    }

    @Override
    public void method_11230(TraderOfferList var1, Random var2) {
        int var3 = 1;
        if (this.field_12117 != null) {
            var3 = this.field_12117.method_11231(var2);
        }

        int var4 = 1;
        if (this.field_12119 != null) {
            var4 = this.field_12119.method_11231(var2);
        }

        var1.add(
            new TradeOffer(
                new ItemStack(this.field_12116.getItem(), var3, this.field_12116.getData()),
                new ItemStack(Items.EMERALD),
                new ItemStack(this.field_12118.getItem(), var4, this.field_12118.getData())
            )
        );
    }
}

