package net.minecraft.client.render.texture;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class Stitcher {
    private static final Comparator<Stitcher.Holder> f_15065641 = Comparator.<Stitcher.Holder, Integer>comparing(holder -> -holder.height)
        .thenComparing(holder -> -holder.width)
        .thenComparing(holder -> holder.sprite.getName());
    private final int mipLevel;
    private final Set<Stitcher.Holder> sprites = Sets.newHashSetWithExpectedSize(256);
    private final List<Stitcher.Region> regions = Lists.newArrayListWithCapacity(256);
    private int width;
    private int height;
    private final int maxWidth;
    private final int maxHeight;

    public Stitcher(int i, int j, int k) {
        this.mipLevel = k;
        this.maxWidth = i;
        this.maxHeight = j;
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public void registerSprite(TextureAtlasSprite textureAtlasSprite) {
        Stitcher.Holder holder = new Stitcher.Holder(textureAtlasSprite, this.mipLevel);
        this.sprites.add(holder);
    }

    public void stitch() {
        List<Stitcher.Holder> list = Lists.newArrayList(this.sprites);
        list.sort(f_15065641);

        for (Stitcher.Holder holder : list) {
            if (!this.addSprite(holder)) {
                throw new StitcherException(holder.sprite, list.stream().map(holderx -> holderx.sprite).collect(ImmutableList.toImmutableList()));
            }
        }

        this.width = MathHelper.smallestEncompassingPowerOfTwo(this.width);
        this.height = MathHelper.smallestEncompassingPowerOfTwo(this.height);
    }

    public List<TextureAtlasSprite> collectSprites() {
        List<TextureAtlasSprite> list = Lists.newArrayList();

        for (Stitcher.Region region : this.regions) {
            region.collectRegions(regionx -> {
                Stitcher.Holder holder = regionx.getSprite();
                TextureAtlasSprite textureAtlasSprite = holder.sprite;
                textureAtlasSprite.init(this.width, this.height, regionx.getX(), regionx.getY());
                list.add(textureAtlasSprite);
            });
        }

        return list;
    }

    private static int smallestFittingMinTexel(int i, int j) {
        return (i >> j) + ((i & (1 << j) - 1) == 0 ? 0 : 1) << j;
    }

    private boolean addSprite(Stitcher.Holder holder) {
        for (Stitcher.Region region : this.regions) {
            if (region.add(holder)) {
                return true;
            }
        }

        return this.expand(holder);
    }

    private boolean expand(Stitcher.Holder holder) {
        int i = MathHelper.smallestEncompassingPowerOfTwo(this.width);
        int j = MathHelper.smallestEncompassingPowerOfTwo(this.height);
        int k = MathHelper.smallestEncompassingPowerOfTwo(this.width + holder.width);
        int l = MathHelper.smallestEncompassingPowerOfTwo(this.height + holder.height);
        boolean bl = k <= this.maxWidth;
        boolean bl2 = l <= this.maxHeight;
        if (!bl && !bl2) {
            return false;
        }

        boolean bl3 = bl && i != k;
        boolean bl4 = bl2 && j != l;
        boolean bl5;
        if (bl3 ^ bl4) {
            bl5 = bl3;
        } else {
            bl5 = bl && i <= j;
        }

        Stitcher.Region region;
        if (bl5) {
            if (this.height == 0) {
                this.height = holder.height;
            }

            region = new Stitcher.Region(this.width, 0, holder.width, this.height);
            this.width = this.width + holder.width;
        } else {
            region = new Stitcher.Region(0, this.height, this.width, holder.height);
            this.height = this.height + holder.height;
        }

        region.add(holder);
        this.regions.add(region);
        return true;
    }

    @Environment(EnvType.CLIENT)
    static class Holder {
        public final TextureAtlasSprite sprite;
        public final int width;
        public final int height;

        public Holder(TextureAtlasSprite textureAtlasSprite, int i) {
            this.sprite = textureAtlasSprite;
            this.width = Stitcher.smallestFittingMinTexel(textureAtlasSprite.getWidth(), i);
            this.height = Stitcher.smallestFittingMinTexel(textureAtlasSprite.getHeight(), i);
        }

        @Override
        public String toString() {
            return "Holder{width=" + this.width + ", height=" + this.height + '}';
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

            int i = holder.width;
            int j = holder.height;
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

        public void collectRegions(Consumer<Stitcher.Region> consumer) {
            if (this.sprite != null) {
                consumer.accept(this);
            } else if (this.subSlots != null) {
                for (Stitcher.Region region : this.subSlots) {
                    region.collectRegions(consumer);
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

