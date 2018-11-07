package net.minecraft.item;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.water.FishEntity;
import net.minecraft.entity.living.mob.water.TropicalFishEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Formatting;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class FishBucketItem extends BucketItem {
    private final EntityType<?> type;

    public FishBucketItem(EntityType<?> entityType, Fluid fluid, Item.Properties properties) {
        super(fluid, properties);
        this.type = entityType;
    }

    @Override
    public void afterPlacement(World world, ItemStack itemStack, BlockPos blockPos) {
        if (!world.isClient) {
            this.spawn(world, itemStack, blockPos);
        }
    }

    @Override
    protected void playEmptySound(@Nullable PlayerEntity playerEntity, WorldAccess worldAccess, BlockPos blockPos) {
        worldAccess.playSound(playerEntity, blockPos, SoundEvents.ITEM_BUCKET_EMPTY_FISH, SoundCategory.ANIMALS, 1.0F, 1.0F);
    }

    private void spawn(World world, ItemStack itemStack, BlockPos blockPos) {
        Entity entity = this.type.spawn(world, itemStack, null, blockPos, C_31453009.BUCKET, true, false);
        if (entity != null) {
            ((FishEntity)entity).setFromBucket(true);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, @Nullable World world, List<Text> list, TooltipFlag tooltipFlag) {
        if (this.type == EntityType.TROPICAL_FISH) {
            NbtCompound nbtCompound = itemStack.getNbt();
            if (nbtCompound != null && nbtCompound.contains("BucketVariantTag", 3)) {
                int i = nbtCompound.getInt("BucketVariantTag");
                Formatting[] formattings = new Formatting[]{Formatting.ITALIC, Formatting.GRAY};
                String string = "color.minecraft." + TropicalFishEntity.m_07739287(i);
                String string2 = "color.minecraft." + TropicalFishEntity.m_11471927(i);

                for (int j = 0; j < TropicalFishEntity.f_85866863.length; j++) {
                    if (i == TropicalFishEntity.f_85866863[j]) {
                        list.add(new TranslatableText(TropicalFishEntity.m_26431852(j)).setFormatting(formattings));
                        return;
                    }
                }

                list.add(new TranslatableText(TropicalFishEntity.m_10843917(i)).setFormatting(formattings));
                Text text = new TranslatableText(string);
                if (!string.equals(string2)) {
                    text.append(", ").append(new TranslatableText(string2));
                }

                text.setFormatting(formattings);
                list.add(text);
            }
        }
    }
}

