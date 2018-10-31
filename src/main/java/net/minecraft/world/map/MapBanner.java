package net.minecraft.world.map;

import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

public class MapBanner {
    private final BlockPos pos;
    private final DyeColor color;
    @Nullable
    private final Text name;

    public MapBanner(BlockPos blockPos, DyeColor dyeColor, @Nullable Text text) {
        this.pos = blockPos;
        this.color = dyeColor;
        this.name = text;
    }

    public static MapBanner fromNbt(NbtCompound nbtCompound) {
        BlockPos blockPos = NbtUtils.readBlockPos(nbtCompound.getCompound("Pos"));
        DyeColor dyeColor = DyeColor.byKey(nbtCompound.getString("Color"), DyeColor.WHITE);
        Text text = nbtCompound.contains("Name") ? Text.Serializer.fromJson(nbtCompound.getString("Name")) : null;
        return new MapBanner(blockPos, dyeColor, text);
    }

    @Nullable
    public static MapBanner fromWorld(BlockView blockView, BlockPos blockPos) {
        BlockEntity blockEntity = blockView.getBlockEntity(blockPos);
        if (blockEntity instanceof BannerBlockEntity) {
            BannerBlockEntity bannerBlockEntity = (BannerBlockEntity)blockEntity;
            DyeColor dyeColor = bannerBlockEntity.getBaseColor(() -> blockView.getBlockState(blockPos));
            Text text = bannerBlockEntity.hasCustomName() ? bannerBlockEntity.m_08308950() : null;
            return new MapBanner(blockPos, dyeColor, text);
        } else {
            return null;
        }
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public MapDecoration.Type getType() {
        switch (this.color) {
            case WHITE:
                return MapDecoration.Type.BANNER_WHITE;
            case ORANGE:
                return MapDecoration.Type.BANNER_ORANGE;
            case MAGENTA:
                return MapDecoration.Type.BANNER_MAGENTA;
            case LIGHT_BLUE:
                return MapDecoration.Type.BANNER_LIGHT_BLUE;
            case YELLOW:
                return MapDecoration.Type.BANNER_YELLOW;
            case LIME:
                return MapDecoration.Type.BANNER_LIME;
            case PINK:
                return MapDecoration.Type.BANNER_PINK;
            case GRAY:
                return MapDecoration.Type.BANNER_GRAY;
            case SILVER:
                return MapDecoration.Type.BANNER_LIGHT_GRAY;
            case CYAN:
                return MapDecoration.Type.BANNER_CYAN;
            case PURPLE:
                return MapDecoration.Type.BANNER_PURPLE;
            case BLUE:
                return MapDecoration.Type.BANNER_BLUE;
            case BROWN:
                return MapDecoration.Type.BANNER_BROWN;
            case GREEN:
                return MapDecoration.Type.BANNER_GREEN;
            case RED:
                return MapDecoration.Type.BANNER_RED;
            case BLACK:
            default:
                return MapDecoration.Type.BANNER_BLACK;
        }
    }

    @Nullable
    public Text getName() {
        return this.name;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            MapBanner mapBanner = (MapBanner)object;
            return Objects.equals(this.pos, mapBanner.pos) && this.color == mapBanner.color && Objects.equals(this.name, mapBanner.name);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.pos, this.color, this.name);
    }

    public NbtCompound toNbt() {
        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.put("Pos", NbtUtils.writeBlockPos(this.pos));
        nbtCompound.putString("Color", this.color.getKey());
        if (this.name != null) {
            nbtCompound.putString("Name", Text.Serializer.toJson(this.name));
        }

        return nbtCompound;
    }

    public String getKey() {
        return "banner-" + this.pos.getX() + "," + this.pos.getY() + "," + this.pos.getZ();
    }
}

