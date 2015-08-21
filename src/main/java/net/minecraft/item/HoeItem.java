package net.minecraft.item;

import com.google.common.collect.Multimap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DirtBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class HoeItem extends Item {
    private final float attackSpeed;
    protected Item.Tier tier;

    public HoeItem(Item.Tier tier) {
        this.tier = tier;
        this.maxStackSize = 1;
        this.setMaxDamage(tier.getDurability());
        this.setCreativeModeTab(CreativeModeTab.TOOLS);
        this.attackSpeed = MathHelper.clamp(tier.getAttackDamage() / 3.0F, 0.0F, 1.0F) * 1.0F;
    }

    @Override
    public InteractionResult useOn(
        ItemStack itemStack,
        PlayerEntity playerEntity,
        World world,
        BlockPos blockPos,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        if (!playerEntity.canUseItemOn(blockPos.offset(direction), direction, itemStack)) {
            return InteractionResult.FAIL;
        }

        BlockState blockState = world.getBlockState(blockPos);
        Block block = blockState.getBlock();
        if (direction != Direction.DOWN && world.getBlockState(blockPos.up()).getBlock().getMaterial() == Material.AIR) {
            if (block == Blocks.GRASS || block == Blocks.GRASS_PATH) {
                this.tillBlock(itemStack, playerEntity, world, blockPos, Blocks.FARMLAND.defaultState());
                return InteractionResult.SUCCESS;
            }

            if (block == Blocks.DIRT) {
                switch ((DirtBlock.Variant)blockState.get(DirtBlock.VARIANT)) {
                    case DIRT:
                        this.tillBlock(itemStack, playerEntity, world, blockPos, Blocks.FARMLAND.defaultState());
                        return InteractionResult.SUCCESS;
                    case COARSE_DIRT:
                        this.tillBlock(itemStack, playerEntity, world, blockPos, Blocks.DIRT.defaultState().set(DirtBlock.VARIANT, DirtBlock.Variant.DIRT));
                        return InteractionResult.SUCCESS;
                }
            }
        }

        return InteractionResult.PASS;
    }

    @Override
    public boolean attack(ItemStack itemStack, LivingEntity livingEntity, LivingEntity livingEntity2) {
        itemStack.takeDamageAndBreak(1, livingEntity2);
        return true;
    }

    protected void tillBlock(ItemStack itemStack, PlayerEntity playerEntity, World world, BlockPos blockPos, BlockState blockState) {
        world.playSound(
            blockPos.getX() + 0.5F,
            blockPos.getY() + 0.5F,
            blockPos.getZ() + 0.5F,
            blockState.getBlock().sounds.getStepping(),
            (blockState.getBlock().sounds.getVolume() + 1.0F) / 2.0F,
            blockState.getBlock().sounds.getPitch() * 0.8F
        );
        if (!world.isClient) {
            world.setBlockState(blockPos, blockState);
            itemStack.takeDamageAndBreak(1, playerEntity);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isHandheld() {
        return true;
    }

    public String getTierName() {
        return this.tier.toString();
    }

    @Override
    public Multimap<String, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot equipmentSlot) {
        Multimap<String, AttributeModifier> multimap = super.getDefaultAttributeModifiers(equipmentSlot);
        if (equipmentSlot == EquipmentSlot.MAIN_HAND) {
            multimap.put(EntityAttributes.ATTACK_DAMAGE.getName(), new AttributeModifier(ATTACK_DAMAGE_MODIFIER_UUID, "Weapon modifier", this.attackSpeed, 0));
            multimap.put(EntityAttributes.ATTACK_SPEED.getName(), new AttributeModifier(ATTACK_SPEED_MODIFIER_UUID, "Weapon modifier", 0.0, 0));
        }

        return multimap;
    }
}

