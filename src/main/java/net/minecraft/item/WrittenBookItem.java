package net.minecraft.item;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.slot.InventorySlot;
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
import net.minecraft.text.TranslatableText;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class WrittenBookItem extends Item {
    public WrittenBookItem(Item.Properties properties) {
        super(properties);
    }

    public static boolean isValid(@Nullable NbtCompound nbtCompound) {
        if (!BookAndQuillItem.isValid(nbtCompound)) {
            return false;
        }

        if (!nbtCompound.contains("title", 8)) {
            return false;
        }

        String string = nbtCompound.getString("title");
        return string.length() > 32 ? false : nbtCompound.contains("author", 8);
    }

    public static int getGeneration(ItemStack itemStack) {
        return itemStack.getNbt().getInt("generation");
    }

    @Override
    public Text getName(ItemStack itemStack) {
        if (itemStack.hasNbt()) {
            NbtCompound nbtCompound = itemStack.getNbt();
            String string = nbtCompound.getString("title");
            if (!StringUtils.isStringEmpty(string)) {
                return new LiteralText(string);
            }
        }

        return super.getName(itemStack);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, @Nullable World world, List<Text> list, TooltipFlag tooltipFlag) {
        if (itemStack.hasNbt()) {
            NbtCompound nbtCompound = itemStack.getNbt();
            String string = nbtCompound.getString("author");
            if (!StringUtils.isStringEmpty(string)) {
                Text text = new TranslatableText("book.byAuthor", string);
                text.getStyle().setColor(Formatting.GRAY);
                list.add(text);
            }

            Text text2 = new TranslatableText("book.generation." + nbtCompound.getInt("generation"));
            text2.getStyle().setColor(Formatting.GRAY);
            list.add(text2);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (!world.isClient) {
            this.resolvePages(itemStack, playerEntity);
        }

        playerEntity.openEditBookScreen(itemStack, interactionHand);
        playerEntity.incrementStat(Stats.USED.get(this));
        return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
    }

    private void resolvePages(ItemStack itemStack, PlayerEntity playerEntity) {
        NbtCompound nbtCompound = itemStack.getNbt();
        if (nbtCompound != null && !nbtCompound.getBoolean("resolved")) {
            nbtCompound.putBoolean("resolved", true);
            if (isValid(nbtCompound)) {
                NbtList nbtList = nbtCompound.getList("pages", 8);

                for (int i = 0; i < nbtList.size(); i++) {
                    String string = nbtList.getString(i);

                    Text text2;
                    try {
                        text2 = Text.Serializer.fromJsonLenient(string);
                        text2 = TextUtils.updateForEntity(playerEntity.createCommandSourceStack(), text2, playerEntity);
                    } catch (Exception exception) {
                        text2 = new LiteralText(string);
                    }

                    nbtList.setElement(i, new NbtString(Text.Serializer.toJson(text2)));
                }

                nbtCompound.put("pages", nbtList);
                if (playerEntity instanceof ServerPlayerEntity && playerEntity.getItemInMainHand() == itemStack) {
                    InventorySlot inventorySlot = playerEntity.menu.getSlot(playerEntity.inventory, playerEntity.inventory.selectedSlot);
                    ((ServerPlayerEntity)playerEntity).networkHandler.sendPacket(new InventoryMenuSlotContentS2CPacket(0, inventorySlot.index, itemStack));
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasEnchantmentGlint(ItemStack itemStack) {
        return true;
    }
}

