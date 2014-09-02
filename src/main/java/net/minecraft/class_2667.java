package net.minecraft;

import java.util.Random;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TraderOfferList;

class class_2667 implements class_2668 {
    public ItemStack field_12120;
    public class_2669 field_12121;

    public class_2667(Item var1, class_2669 var2) {
        this.field_12120 = new ItemStack(var1);
        this.field_12121 = var2;
    }

    public class_2667(ItemStack var1, class_2669 var2) {
        this.field_12120 = var1;
        this.field_12121 = var2;
    }

    @Override
    public void method_11230(TraderOfferList var1, Random var2) {
        int var3 = 1;
        if (this.field_12121 != null) {
            var3 = this.field_12121.method_11231(var2);
        }

        ItemStack var4;
        ItemStack var5;
        if (var3 < 0) {
            var4 = new ItemStack(Items.EMERALD, 1, 0);
            var5 = new ItemStack(this.field_12120.getItem(), -var3, this.field_12120.getData());
        } else {
            var4 = new ItemStack(Items.EMERALD, var3, 0);
            var5 = new ItemStack(this.field_12120.getItem(), 1, this.field_12120.getData());
        }

        var1.add(new TradeOffer(var4, var5));
    }
}

