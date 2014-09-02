package net.minecraft;

import java.util.Random;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TraderOfferList;

class class_2663 implements class_2668 {
    public Item field_12112;
    public class_2669 field_12113;

    public class_2663(Item var1, class_2669 var2) {
        this.field_12112 = var1;
        this.field_12113 = var2;
    }

    @Override
    public void method_11230(TraderOfferList var1, Random var2) {
        int var3 = 1;
        if (this.field_12113 != null) {
            var3 = this.field_12113.method_11231(var2);
        }

        var1.add(new TradeOffer(new ItemStack(this.field_12112, var3, 0), Items.EMERALD));
    }
}

