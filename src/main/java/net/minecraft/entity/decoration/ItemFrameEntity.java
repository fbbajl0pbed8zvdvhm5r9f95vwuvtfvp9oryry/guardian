package net.minecraft.entity.decoration;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.DiodeBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.AddEntityS2CPacket;
import net.minecraft.sound.SoundEvents;
import net.minecraft.unmapped.C_40419101;
import net.minecraft.unmapped.C_76709098;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.GameRules;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.map.SavedMapData;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ItemFrameEntity extends DecorationEntity {
    private static final Logger f_96223273 = LogManager.getLogger();
    private static final DataAttribute<ItemStack> STACK = SyncedData.registerSerializer(ItemFrameEntity.class, DataSerializers.ITEM_STACK);
    private static final DataAttribute<Integer> ROTATION = SyncedData.registerSerializer(ItemFrameEntity.class, DataSerializers.INTEGER);
    private float setDropChance = 1.0F;

    public ItemFrameEntity(EntityType<? extends ItemFrameEntity> entityType, World world) {
        super(entityType, world);
    }

    public ItemFrameEntity(World world, BlockPos blockPos, Direction direction) {
        super(EntityType.ITEM_FRAME, world, blockPos);
        this.setDirection(direction);
    }

    @Override
    protected float m_42089492(C_76709098 c_76709098, C_40419101 c_40419101) {
        return 0.0F;
    }

    @Override
    protected void registerSyncedData() {
        this.getSyncedData().register(STACK, ItemStack.EMPTY);
        this.getSyncedData().register(ROTATION, 0);
    }

    @Override
    protected void setDirection(Direction direction) {
        Validate.notNull(direction);
        this.dir = direction;
        if (direction.getAxis().isHorizontal()) {
            this.pitch = 0.0F;
            this.yaw = this.dir.getIdHorizontal() * 90;
        } else {
            this.pitch = -90 * direction.getAxisDirection().getOffset();
            this.yaw = 0.0F;
        }

        this.lastPitch = this.pitch;
        this.lastYaw = this.yaw;
        this.updateShape();
    }

    @Override
    protected void updateShape() {
        if (this.dir != null) {
            double d = 0.46875;
            this.x = this.pos.getX() + 0.5 - this.dir.getOffsetX() * 0.46875;
            this.y = this.pos.getY() + 0.5 - this.dir.getOffsetY() * 0.46875;
            this.z = this.pos.getZ() + 0.5 - this.dir.getOffsetZ() * 0.46875;
            double e = this.getWidth();
            double f = this.getHeight();
            double g = this.getWidth();
            Direction.Axis axis = this.dir.getAxis();
            switch (axis) {
                case X:
                    e = 1.0;
                    break;
                case Y:
                    f = 1.0;
                    break;
                case Z:
                    g = 1.0;
            }

            e /= 32.0;
            f /= 32.0;
            g /= 32.0;
            this.setShape(new Box(this.x - e, this.y - f, this.z - g, this.x + e, this.y + f, this.z + g));
        }
    }

    @Override
    public boolean canSurvive() {
        if (!this.world.m_96742420(this)) {
            return false;
        }

        BlockState blockState = this.world.getBlockState(this.pos.offset(this.dir.getOpposite()));
        return blockState.getMaterial().isSolid() || this.dir.getAxis().isHorizontal() && DiodeBlock.isDiode(blockState)
            ? this.world.getEntities(this, this.getShape(), HANGING_ENTITY).isEmpty()
            : false;
    }

    @Override
    public float getPickRadius() {
        return 0.0F;
    }

    @Override
    public void discard() {
        this.removeItem(this.getDisplayItem());
        super.discard();
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.isInvulnerable(damageSource)) {
            return false;
        }

        if (!damageSource.isExplosive() && !this.getDisplayItem().isEmpty()) {
            if (!this.world.isClient) {
                this.dropItemOrItemFrame(damageSource.getAttacker(), false);
                this.playSound(SoundEvents.ENTITY_ITEMFRAME_REMOVE_ITEM, 1.0F, 1.0F);
            }

            return true;
        } else {
            return super.takeDamage(damageSource, f);
        }
    }

    @Override
    public int getWidth() {
        return 12;
    }

    @Override
    public int getHeight() {
        return 12;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double d) {
        double e = 16.0;
        e *= 64.0 * getViewDistanceScaling();
        return d < e * e;
    }

    @Override
    public void onAttack(@Nullable Entity entity) {
        this.playSound(SoundEvents.ENTITY_ITEMFRAME_BREAK, 1.0F, 1.0F);
        this.dropItemOrItemFrame(entity, true);
    }

    @Override
    public void playPlacementSound() {
        this.playSound(SoundEvents.ENTITY_ITEMFRAME_PLACE, 1.0F, 1.0F);
    }

    private void dropItemOrItemFrame(@Nullable Entity entity, boolean bl) {
        if (!this.world.getGameRules().getBoolean(GameRules.DO_ENTITY_DROPS)) {
            if (entity == null) {
                this.removeItem(this.getDisplayItem());
            }
        } else {
            ItemStack itemStack = this.getDisplayItem();
            this.setDisplayItem(ItemStack.EMPTY);
            if (entity instanceof PlayerEntity) {
                PlayerEntity playerEntity = (PlayerEntity)entity;
                if (playerEntity.abilities.creativeMode) {
                    this.removeItem(itemStack);
                    return;
                }
            }

            if (bl) {
                this.dropItem(Items.ITEM_FRAME);
            }

            if (!itemStack.isEmpty()) {
                itemStack = itemStack.copy();
                this.removeItem(itemStack);
                if (this.random.nextFloat() < this.setDropChance) {
                    this.dropItem(itemStack);
                }
            }
        }
    }

    private void removeItem(ItemStack itemStack) {
        if (itemStack.getItem() == Items.FILLED_MAP) {
            SavedMapData savedMapData = FilledMapItem.getSavedMapData(itemStack, this.world);
            savedMapData.removeFrame(this.pos, this.getNetworkId());
            savedMapData.setDirty(true);
        }

        itemStack.setItemFrame(null);
    }

    public ItemStack getDisplayItem() {
        return this.getSyncedData().get(STACK);
    }

    public void setDisplayItem(ItemStack itemStack) {
        this.setDisplayItem(itemStack, true);
    }

    public void setDisplayItem(ItemStack itemStack, boolean bl) {
        if (!itemStack.isEmpty()) {
            itemStack = itemStack.copy();
            itemStack.setSize(1);
            itemStack.setItemFrame(this);
        }

        this.getSyncedData().set(STACK, itemStack);
        if (!itemStack.isEmpty()) {
            this.playSound(SoundEvents.ENTITY_ITEMFRAME_ADD_ITEM, 1.0F, 1.0F);
        }

        if (bl && this.pos != null) {
            this.world.updateNeighborComparators(this.pos, Blocks.AIR);
        }
    }

    @Override
    public boolean replaceItem(int i, ItemStack itemStack) {
        if (i == 0) {
            this.setDisplayItem(itemStack);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void onDataValueChanged(DataAttribute<?> dataAttribute) {
        if (dataAttribute.equals(STACK)) {
            ItemStack itemStack = this.getDisplayItem();
            if (!itemStack.isEmpty() && itemStack.getItemFrame() != this) {
                itemStack.setItemFrame(this);
            }
        }
    }

    public int rotation() {
        return this.getSyncedData().get(ROTATION);
    }

    public void setItemRotation(int i) {
        this.setItemRotation(i, true);
    }

    private void setItemRotation(int i, boolean bl) {
        this.getSyncedData().set(ROTATION, i % 8);
        if (bl && this.pos != null) {
            this.world.updateNeighborComparators(this.pos, Blocks.AIR);
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        if (!this.getDisplayItem().isEmpty()) {
            nbtCompound.put("Item", this.getDisplayItem().writeNbt(new NbtCompound()));
            nbtCompound.putByte("ItemRotation", (byte)this.rotation());
            nbtCompound.putFloat("ItemDropChance", this.setDropChance);
        }

        nbtCompound.putByte("Facing", (byte)this.dir.getId());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        NbtCompound nbtCompound2 = nbtCompound.getCompound("Item");
        if (nbtCompound2 != null && !nbtCompound2.isEmpty()) {
            ItemStack itemStack = ItemStack.fromNbt(nbtCompound2);
            if (itemStack.isEmpty()) {
                f_96223273.warn("Unable to load item from: {}", nbtCompound2);
            }

            ItemStack itemStack2 = this.getDisplayItem();
            if (!itemStack2.isEmpty() && !ItemStack.matches(itemStack, itemStack2)) {
                this.removeItem(itemStack2);
            }

            this.setDisplayItem(itemStack, false);
            this.setItemRotation(nbtCompound.getByte("ItemRotation"), false);
            if (nbtCompound.contains("ItemDropChance", 99)) {
                this.setDropChance = nbtCompound.getFloat("ItemDropChance");
            }
        }

        this.setDirection(Direction.byId(nbtCompound.getByte("Facing")));
    }

    @Override
    public boolean interact(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (!this.world.isClient) {
            if (this.getDisplayItem().isEmpty()) {
                if (!itemStack.isEmpty()) {
                    this.setDisplayItem(itemStack);
                    if (!playerEntity.abilities.creativeMode) {
                        itemStack.decrease(1);
                    }
                }
            } else {
                this.playSound(SoundEvents.ENTITY_ITEMFRAME_ROTATE_ITEM, 1.0F, 1.0F);
                this.setItemRotation(this.rotation() + 1);
            }
        }

        return true;
    }

    public int getAnalogSignal() {
        return this.getDisplayItem().isEmpty() ? 0 : this.rotation() % 8 + 1;
    }

    @Override
    public Packet<?> m_00781305() {
        return new AddEntityS2CPacket(this, this.getType(), this.dir.getId(), this.getBlockPos());
    }
}

