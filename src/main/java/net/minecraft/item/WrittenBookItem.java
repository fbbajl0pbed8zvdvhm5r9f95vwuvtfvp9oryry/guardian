package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1983;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.slot.Slot;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.stat.Stats;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.ChatSerializer;
import net.minecraft.util.ChatUtil;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

public class WrittenBookItem extends Item {
    public WrittenBookItem() {
        this.setMaxCount(1);
    }

    public static boolean isValid(NbtCompound var0) {
        if (!WritableBookItem.isValid(var0)) {
            return false;
        }

        if (!var0.contains("title", 8)) {
            return false;
        }

        String var1 = var0.getString("title");
        return var1 == null || var1.length() > 32 ? false : var0.contains("author", 8);
    }

    public static int getGeneration(ItemStack var0) {
        return var0.getNbt().getInt("generation");
    }

    @Override
    public String getDisplayName(ItemStack var1) {
        if (var1.hasNbt()) {
            NbtCompound var2 = var1.getNbt();
            String var3 = var2.getString("title");
            if (!ChatUtil.isEmpty(var3)) {
                return var3;
            }
        }

        return super.getDisplayName(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendTooltip(ItemStack var1, PlayerEntity var2, List var3, boolean var4) {
        if (var1.hasNbt()) {
            NbtCompound var5 = var1.getNbt();
            String var6 = var5.getString("author");
            if (!ChatUtil.isEmpty(var6)) {
                var3.add(Formatting.GRAY + CommonI18n.translate("book.byAuthor", var6));
            }

            var3.add(Formatting.GRAY + CommonI18n.translate("book.generation." + var5.getInt("generation")));
        }
    }

    @Override
    public ItemStack onStartUse(ItemStack var1, World var2, PlayerEntity var3) {
        if (!var2.isClient) {
            this.resolveContents(var1, var3);
        }

        var3.openBookEditScreen(var1);
        var3.incrementStat(Stats.USED[Item.getRawId(this)]);
        return var1;
    }

    private void resolveContents(ItemStack var1, PlayerEntity var2) {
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
                            var7 = class_1983.method_7479(var6);
                            var7 = ChatSerializer.process(var2, var7, var2);
                        } catch (Exception var9) {
                            var7 = new LiteralText(var6);
                        }

                        var4.set(var5, new NbtString(class_1983.method_7476(var7)));
                    }

                    var3.put("pages", var4);
                    if (var2 instanceof ServerPlayerEntity && var2.getMainHandStack() == var1) {
                        Slot var10 = var2.openScreenHandler.getSlot(var2.inventory, var2.inventory.selectedSlot);
                        ((ServerPlayerEntity)var2).networkHandler.sendPacket(new ScreenHandlerSlotUpdateS2CPacket(0, var10.id, var1));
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

