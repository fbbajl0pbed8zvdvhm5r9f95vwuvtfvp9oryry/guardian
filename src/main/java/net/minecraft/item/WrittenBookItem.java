package net.minecraft.item;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.LecternBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.stat.Stats;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.StringUtils;
import net.minecraft.text.Text;
import net.minecraft.text.TextUtils;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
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

    public static int m_18108456(ItemStack itemStack) {
        NbtCompound nbtCompound = itemStack.getNbt();
        return nbtCompound != null ? nbtCompound.getList("pages", 8).size() : 0;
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
                list.add(new TranslatableText("book.byAuthor", string).setFormatting(Formatting.GRAY));
            }

            list.add(new TranslatableText("book.generation." + nbtCompound.getInt("generation")).setFormatting(Formatting.GRAY));
        }
    }

    @Override
    public InteractionResult useOn(ItemUseContext itemUseContext) {
        World world = itemUseContext.getWorld();
        BlockPos blockPos = itemUseContext.getPos();
        BlockState blockState = world.getBlockState(blockPos);
        if (blockState.getBlock() == Blocks.LECTERN) {
            return LecternBlock.m_25650105(world, blockPos, blockState, itemUseContext.getItem()) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        } else {
            return InteractionResult.PASS;
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        playerEntity.openEditBookScreen(itemStack, interactionHand);
        playerEntity.incrementStat(Stats.USED.get(this));
        return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
    }

    public static boolean resolvePages(ItemStack itemStack, @Nullable CommandSourceStack commandSourceStack, @Nullable PlayerEntity playerEntity) {
        NbtCompound nbtCompound = itemStack.getNbt();
        if (nbtCompound != null && !nbtCompound.getBoolean("resolved")) {
            nbtCompound.putBoolean("resolved", true);
            if (!isValid(nbtCompound)) {
                return false;
            }

            NbtList nbtList = nbtCompound.getList("pages", 8);

            for (int i = 0; i < nbtList.size(); i++) {
                String string = nbtList.getString(i);

                Text text2;
                try {
                    text2 = Text.Serializer.fromJsonLenient(string);
                    text2 = TextUtils.m_58513138(commandSourceStack, text2, playerEntity, 0);
                } catch (Exception exception) {
                    text2 = new LiteralText(string);
                }

                nbtList.set(i, new NbtString(Text.Serializer.toJson(text2)));
            }

            nbtCompound.put("pages", nbtList);
            return true;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasEnchantmentGlint(ItemStack itemStack) {
        return true;
    }
}

