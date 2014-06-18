package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.network.packet.s2c.play.InventoryMenuSlotContentS2CPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.StringUtils;
import net.minecraft.text.Text;
import net.minecraft.text.TextUtils;
import net.minecraft.text.Text__Serializer;
import net.minecraft.world.World;

public class WrittenBookItem extends Item {
    public WrittenBookItem() {
        this.setMaxStackSize(1);
    }

    public static boolean isValid(NbtCompound var0) {
        if (!BookAndQuillItem.isValid(var0)) {
            return false;
        }

        if (!var0.contains("title", 8)) {
            return false;
        }

        String var1 = var0.getString("title");
        return var1 == null || var1.length() > 16 ? false : var0.contains("author", 8);
    }

    public static int getGeneration(ItemStack var0) {
        return var0.getNbt().getInt("generation");
    }

    @Override
    public String getName(ItemStack var1) {
        if (var1.hasNbt()) {
            NbtCompound var2 = var1.getNbt();
            String var3 = var2.getString("title");
            if (!StringUtils.isStringEmpty(var3)) {
                return var3;
            }
        }

        return super.getName(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack var1, PlayerEntity var2, List var3, boolean var4) {
        if (var1.hasNbt()) {
            NbtCompound var5 = var1.getNbt();
            String var6 = var5.getString("author");
            if (!StringUtils.isStringEmpty(var6)) {
                var3.add(Formatting.GRAY + I18n.translate("book.byAuthor", var6));
            }

            var3.add(Formatting.GRAY + I18n.translate("book.generation." + var5.getInt("generation")));
        }
    }

    @Override
    public ItemStack startUsing(ItemStack var1, World var2, PlayerEntity var3) {
        if (!var2.isClient) {
            this.resolvePages(var1, var3);
        }

        var3.openEditBookScreen(var1);
        var3.incrementStat(Stats.ITEMS_USED[Item.getId(this)]);
        return var1;
    }

    private void resolvePages(ItemStack var1, PlayerEntity var2) {
        if (var1 != null && var1.getNbt() != null) {
            NbtCompound var3 = var1.getNbt();
            if (!var3.getBoolean("resolved")) {
                var3.putBoolean("resolved", true);
                if (isValid(var3)) {
                    NbtList var4 = var3.getList("pages", 8);

                    for (int var5 = 0; var5 < var4.size(); var5++) {
                        String var6 = var4.getString(var5);

                        Text var7;
                        try {
                            var7 = Text__Serializer.fromJson(var6);
                            var7 = TextUtils.updateForEntity(var2, var7, var2);
                        } catch (Exception var9) {
                            var7 = new LiteralText(var6);
                        }

                        var4.setElement(var5, new NbtString(Text__Serializer.toJson(var7)));
                    }

                    var3.put("pages", var4);
                    if (var2 instanceof ServerPlayerEntity && var2.getItemInHand() == var1) {
                        InventorySlot var10 = var2.menu.getSlot(var2.inventory, var2.inventory.selectedSlot);
                        ((ServerPlayerEntity)var2).networkHandler.sendPacket(new InventoryMenuSlotContentS2CPacket(0, var10.index, var1));
                    }
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasEnchantmentGlint(ItemStack var1) {
        return true;
    }
}

