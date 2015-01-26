package net.minecraft.client.render.texture;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class Stitcher {
    private final int mipLevel;
    private final Set<Stitcher.Holder> sprites = Sets.newHashSetWithExpectedSize(256);
    private final List<Stitcher.Region> regions = Lists.newArrayListWithCapacity(256);
    private int width;
    private int height;
    private final int maxWidth;
    private final int maxHeight;
    private final boolean updateSize;
    private final int holderSize;

    public Stitcher(int i, int j, boolean bl, int k, int l) {
        this.mipLevel = l;
        this.maxWidth = i;
        this.maxHeight = j;
        this.updateSize = bl;
        this.holderSize = k;
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public void registerSprite(TextureAtlasSprite textureAtlasSprite) {
        Stitcher.Holder holder = new Stitcher.Holder(textureAtlasSprite, this.mipLevel);
        if (this.holderSize > 0) {
            holder.setSize(this.holderSize);
        }

        this.sprites.add(holder);
    }

    public void stitch() {
        Stitcher.Holder[] holders = this.sprites.toArray(new Stitcher.Holder[this.sprites.size()]);
        Arrays.sort(holders);

        for (Stitcher.Holder holder : holders) {
            if (!this.addSprite(holder)) {
                String string = String.format(
                    "Unable to fit: %s - size: %dx%d - Maybe try a lowerresolution resourcepack?",
                    holder.getSprite().getName(),
                    holder.getSprite().getWidth(),
                    holder.getSprite().getHeight()
                );
                throw new StitcherException(holder, string);
            }
        }

        if (this.updateSize) {
            this.width = MathHelper.smallestEncompassingPowerOfTwo(this.width);
            this.height = MathHelper.smallestEncompassingPowerOfTwo(this.height);
        }
    }

    public List<TextureAtlasSprite> collectSprites() {
        List<Stitcher.Region> list = Lists.newArrayList();

        for (Stitcher.Region region : this.regions) {
            region.collectRegions(list);
        }

        List<TextureAtlasSprite> list2 = Lists.newArrayList();

        for (Stitcher.Region region2 : list) {
            Stitcher.Holder holder = region2.getSprite();
            TextureAtlasSprite textureAtlasSprite = holder.getSprite();
            textureAtlasSprite.init(this.width, this.height, region2.getX(), region2.getY(), holder.isRotated());
            list2.add(textureAtlasSprite);
        }

        return list2;
    }

    private static int smallestFittingMinTexel(int i, int j) {
        return (i >> j) + ((i & (1 << j) - 1) == 0 ? 0 : 1) << j;
    }

    private boolean addSprite(Stitcher.Holder holder) {
        for (int i = 0; i < this.regions.size(); i++) {
            if (this.regions.get(i).add(holder)) {
                return true;
            }

            holder.toggleRotated();
            if (this.regions.get(i).add(holder)) {
                return true;
            }

            holder.toggleRotated();
        }

        return this.expand(holder);
    }

    private boolean expand(Stitcher.Holder holder) {
        int i = Math.min(holder.getWidth(), holder.getHeight());
        boolean bl = this.width == 0 && this.height == 0;
        boolean bl6;
        if (this.updateSize) {
            int j = MathHelper.smallestEncompassingPowerOfTwo(this.width);
            int k = MathHelper.smallestEncompassingPowerOfTwo(this.height);
            int l = MathHelper.smallestEncompassingPowerOfTwo(this.width + i);
            int m = MathHelper.smallestEncompassingPowerOfTwo(this.height + i);
            boolean bl2 = l <= this.maxWidth;
            boolean bl3 = m <= this.maxHeight;
            if (!bl2 && !bl3) {
                return false;
            }

            boolean bl4 = j != l;
            boolean bl5 = k != m;
            if (bl4 ^ bl5) {
                bl6 = !bl4;
            } else {
                bl6 = bl2 && j <= k;
            }
        } else {
            boolean bl8 = this.width + i <= this.maxWidth;
            boolean bl9 = this.height + i <= this.maxHeight;
            if (!bl8 && !bl9) {
                return false;
            }

            bl6 = bl8 && (bl || this.width <= this.height);
        }

        int n = Math.max(holder.getWidth(), holder.getHeight());
        if (MathHelper.smallestEncompassingPowerOfTwo((bl6 ? this.height : this.width) + n) > (bl6 ? this.maxHeight : this.maxWidth)) {
            return false;
        }

        Stitcher.Region region;
        if (bl6) {
            if (holder.getWidth() > holder.getHeight()) {
                holder.toggleRotated();
            }

            if (this.height == 0) {
                this.height = holder.getHeight();
            }

            region = new Stitcher.Region(this.width, 0, holder.getWidth(), this.height);
            this.width = this.width + holder.getWidth();
        } else {
            region = new Stitcher.Region(0, this.height, this.width, holder.getHeight());
            this.height = this.height + holder.getHeight();
        }

        region.add(holder);
        this.regions.add(region);
        return true;
    }

    @Environment(EnvType.CLIENT)
    public static class Holder implements Comparable<Stitcher.Holder> {
        private final TextureAtlasSprite sprite;
        private final int width;
        private final int height;
        private final int mipLevel;
        private boolean rotated;
        private float size = 1.0F;

        public Holder(TextureAtlasSprite textureAtlasSprite, int i) {
            this.sprite = textureAtlasSprite;
            this.width = textureAtlasSprite.getWidth();
            this.height = textureAtlasSprite.getHeight();
            this.mipLevel = i;
            this.rotated = Stitcher.smallestFittingMinTexel(this.height, i) > Stitcher.smallestFittingMinTexel(this.width, i);
        }

        public TextureAtlasSprite getSprite() {
            return this.sprite;
        }

        public int getWidth() {
            return this.rotated
                ? Stitcher.smallestFittingMinTexel((int)(this.height * this.size), this.mipLevel)
                : Stitcher.smallestFittingMinTexel((int)(this.width * this.size), this.mipLevel);
        }

        public int getHeight() {
            return this.rotated
                ? Stitcher.smallestFittingMinTexel((int)(this.width * this.size), this.mipLevel)
                : Stitcher.smallestFittingMinTexel((int)(this.height * this.size), this.mipLevel);
        }

        public void toggleRotated() {
            this.rotated = !this.rotated;
        }

        public boolean isRotated() {
            return this.rotated;
        }

        public void setSize(int i) {
            if (this.width > i && this.height > i) {
                this.size = (float)i / Math.min(this.width, this.height);
            }
        }

        @Override
        public String toString() {
            return "Holder{width=" + this.width + ", height=" + this.height + '}';
        }

        public int compareTo(Stitcher.Holder holder) {
            int i;
            if (this.getHeight() == holder.getHeight()) {
                if (this.getWidth() == holder.getWidth()) {
                    if (this.sprite.getName() == null) {
                        return holder.sprite.getName() == null ? 0 : -1;
                    }

                    return this.sprite.getName().compareTo(holder.sprite.getName());
                }

                i = this.getWidth() < holder.getWidth() ? 1 : -1;
            } else {
                i = this.getHeight() < holder.getHeight() ? 1 : -1;
            }

            return i;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Region {
        private final int originX;
        private final int originY;
        private final int width;
        private final int height;
        private List<Stitcher.Region> subSlots;
        private Stitcher.Holder sprite;

        public Region(int i, int j, int k, int l) {
            this.originX = i;
            this.originY = j;
            this.width = k;
            this.height = l;
        }

        public Stitcher.Holder getSprite() {
            return this.sprite;
        }

        public int getX() {
            return this.originX;
        }

        public int getY() {
            return this.originY;
        }

        public boolean add(Stitcher.Holder holder) {
            if (this.sprite != null) {
                return false;
            }

            int i = holder.getWidth();
            int j = holder.getHeight();
            if (i <= this.width && j <= this.height) {
                if (i == this.width && j == this.height) {
                    this.sprite = holder;
                    return true;
                }

                if (this.subSlots == null) {
                    this.subSlots = Lists.newArrayListWithCapacity(1);
                    this.subSlots.add(new Stitcher.Region(this.originX, this.originY, i, j));
                    int k = this.width - i;
                    int l = this.height - j;
                    if (l > 0 && k > 0) {
                        int m = Math.max(this.height, k);
                        int n = Math.max(this.width, l);
                        if (m >= n) {
                            this.subSlots.add(new Stitcher.Region(this.originX, this.originY + j, i, l));
                            this.subSlots.add(new Stitcher.Region(this.originX + i, this.originY, k, this.height));
                        } else {
                            this.subSlots.add(new Stitcher.Region(this.originX + i, this.originY, k, j));
                            this.subSlots.add(new Stitcher.Region(this.originX, this.originY + j, this.width, l));
                        }
                    } else if (k == 0) {
                        this.subSlots.add(new Stitcher.Region(this.originX, this.originY + j, i, l));
                    } else if (l == 0) {
                        this.subSlots.add(new Stitcher.Region(this.originX + i, this.originY, k, j));
                    }
                }

                for (Stitcher.Region region : this.subSlots) {
                    if (region.add(holder)) {
                        return true;
                    }
                }

                return false;
            } else {
                return false;
            }
        }

        public void collectRegions(List<Stitcher.Region> list) {
            if (this.sprite != null) {
                list.add(this);
            } else if (this.subSlots != null) {
                for (Stitcher.Region region : this.subSlots) {
                    region.collectRegions(list);
                }
            }
        }

        @Override
        public String toString() {
            return "Slot{originX="
                + this.originX
                + ", originY="
                + this.originY
                + ", width="
                + this.width
                + ", height="
                + this.height
                + ", texture="
                + this.sprite
                + ", subSlots="
                + this.subSlots
                + '}';
        }
    }
}

