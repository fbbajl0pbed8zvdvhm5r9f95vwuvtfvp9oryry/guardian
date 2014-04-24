package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.HashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class JukeboxBlock extends BlockWithBlockEntity {
    public static final BooleanProperty HAS_RECORD = BooleanProperty.of("has_record");
    @Environment(EnvType.CLIENT)
    private Sprite topSprite;

    protected JukeboxBlock() {
        super(Material.WOOD);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        return var1 == Direction.UP ? this.topSprite : this.sprite;
    }

    @Override
    public boolean use(World var1, BlockPos var2, PlayerEntity var3, Direction var4, float var5, float var6, float var7) {
        if (var1.getBlockMetadata(var2) == 0) {
            return false;
        }

        this.removeRecord(var1, var2);
        return true;
    }

    public void setRecord(World var1, BlockPos var2, ItemStack var3) {
        if (!var1.isClient) {
            JukeboxBlock__JukeboxBlockEntity var4 = (JukeboxBlock__JukeboxBlockEntity)var1.getBlockEntity(var2);
            if (var4 != null) {
                var4.setRecord(var3.copy());
                var1.setBlockMetadata(var2, 1, 2);
            }
        }
    }

    public void removeRecord(World var1, BlockPos var2) {
        if (!var1.isClient) {
            JukeboxBlock__JukeboxBlockEntity var3 = (JukeboxBlock__JukeboxBlockEntity)var1.getBlockEntity(var2);
            if (var3 != null) {
                ItemStack var4 = var3.getRecord();
                if (var4 != null) {
                    var1.doEvent(1005, var2, 0);
                    var1.playRecordMusic(var2, null);
                    var3.setRecord(null);
                    var1.setBlockMetadata(var2, 0, 2);
                    float var5 = 0.7F;
                    double var6 = var1.random.nextFloat() * var5 + (1.0F - var5) * 0.5;
                    double var8 = var1.random.nextFloat() * var5 + (1.0F - var5) * 0.2 + 0.6;
                    double var10 = var1.random.nextFloat() * var5 + (1.0F - var5) * 0.5;
                    ItemStack var12 = var4.copy();
                    ItemEntity var13 = new ItemEntity(var1, var2.getX() + var6, var2.getY() + var8, var2.getZ() + var10, var12);
                    var13.setDefaultPickUpDelay();
                    var1.addEntity(var13);
                }
            }
        }
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, Block var3, int var4) {
        this.removeRecord(var1, var2);
        super.onRemoved(var1, var2, var3, var4);
    }

    @Override
    public void dropItems(World var1, BlockPos var2, int var3, float var4, int var5) {
        if (!var1.isClient) {
            super.dropItems(var1, var2, var3, var4, 0);
        }
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new JukeboxBlock__JukeboxBlockEntity();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.getSpriteName() + "_side");
        this.topSprite = var1.registerSprite(this.getSpriteName() + "_top");
    }

    @Override
    public boolean isAnalogSignalSource() {
        return true;
    }

    @Override
    public int getAnalogSignal(World var1, BlockPos var2, int var3) {
        ItemStack var4 = ((JukeboxBlock__JukeboxBlockEntity)var1.getBlockEntity(var2)).getRecord();
        return var4 == null ? 0 : Item.getId(var4.getItem()) + 1 - Item.getId(Items.RECORD_13);
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, HAS_RECORD);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(HAS_RECORD, var3 > 0);
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        return var1.get(HAS_RECORD) ? 1 : 0;
    }
}

