package net.minecraft.item;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class HoeItem extends ToolItem {
    private final float attackSpeed;
    protected static final Map<Block, BlockState> TILLABLE_BLOCKS = Maps.newHashMap(
        ImmutableMap.of(
            Blocks.GRASS_BLOCK,
            Blocks.FARMLAND.defaultState(),
            Blocks.GRASS_PATH,
            Blocks.FARMLAND.defaultState(),
            Blocks.DIRT,
            Blocks.FARMLAND.defaultState(),
            Blocks.COARSE_DIRT,
            Blocks.DIRT.defaultState()
        )
    );

    public HoeItem(Tier tier, float f, Item.Properties properties) {
        super(tier, properties);
        this.attackSpeed = f;
    }

    @Override
    public InteractionResult useOn(ItemUseContext itemUseContext) {
        World world = itemUseContext.getWorld();
        BlockPos blockPos = itemUseContext.getPos();
        if (itemUseContext.getFace() != Direction.DOWN && world.getBlockState(blockPos.up()).isAir()) {
            BlockState blockState = TILLABLE_BLOCKS.get(world.getBlockState(blockPos).getBlock());
            if (blockState != null) {
                PlayerEntity playerEntity = itemUseContext.getPlayer();
                world.playSound(playerEntity, blockPos, SoundEvents.ITEM_HOE_TILL, SoundCategory.BLOCKS, 1.0F, 1.0F);
                if (!world.isClient) {
                    world.setBlockState(blockPos, blockState, 11);
                    if (playerEntity != null) {
                        itemUseContext.getItem().takeDamageAndBreak(1, playerEntity, playerEntityx -> playerEntityx.m_93838015(itemUseContext.m_48447171()));
                    }
                }

                return InteractionResult.SUCCESS;
            }
        }

        return InteractionResult.PASS;
    }

    @Override
    public boolean attack(ItemStack itemStack, LivingEntity livingEntity, LivingEntity livingEntity2) {
        itemStack.takeDamageAndBreak(1, livingEntity2, livingEntityx -> livingEntityx.m_74654843(EquipmentSlot.MAIN_HAND));
        return true;
    }

    @Override
    public Multimap<String, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot equipmentSlot) {
        Multimap<String, AttributeModifier> multimap = super.getDefaultAttributeModifiers(equipmentSlot);
        if (equipmentSlot == EquipmentSlot.MAIN_HAND) {
            multimap.put(
                EntityAttributes.ATTACK_DAMAGE.getName(),
                new AttributeModifier(ATTACK_DAMAGE_MODIFIER_UUID, "Weapon modifier", 0.0, AttributeModifier.C_61314145.ADDITION)
            );
            multimap.put(
                EntityAttributes.ATTACK_SPEED.getName(),
                new AttributeModifier(ATTACK_SPEED_MODIFIER_UUID, "Weapon modifier", this.attackSpeed, AttributeModifier.C_61314145.ADDITION)
            );
        }

        return multimap;
    }
}

