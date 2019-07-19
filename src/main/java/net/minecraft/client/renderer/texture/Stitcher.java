package net.minecraft.client.renderer.texture;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class Stitcher {
    private static final Comparator<Holder> HOLDER_COMPARATOR = Comparator.comparing((holder) -> {
        return -holder.height;
    }).thenComparing((holder) -> {
        return -holder.width;
    }).thenComparing((holder) -> {
        return holder.sprite.getName();
    });
    private final int mipLevel;
    private final Set<Holder> texturesToBeStitched = Sets.newHashSetWithExpectedSize(256);
    private final List<Region> storage = Lists.newArrayListWithCapacity(256);
    private int storageX;
    private int storageY;
    private final int maxWidth;
    private final int maxHeight;

    public Stitcher(int i, int j, int k) {
        this.mipLevel = k;
        this.maxWidth = i;
        this.maxHeight = j;
    }

    public int getWidth() {
        return this.storageX;
    }

    public int getHeight() {
        return this.storageY;
    }

    public void registerSprite(TextureAtlasSprite textureAtlasSprite) {
        Holder holder = new Holder(textureAtlasSprite, this.mipLevel);
        this.texturesToBeStitched.add(holder);
    }

    public void stitch() {
        List<Holder> list = Lists.newArrayList((Iterable)this.texturesToBeStitched);
        list.sort(HOLDER_COMPARATOR);
        Iterator var2 = list.iterator();

        Holder holder;
        do {
            if (!var2.hasNext()) {
                this.storageX = Mth.smallestEncompassingPowerOfTwo(this.storageX);
                this.storageY = Mth.smallestEncompassingPowerOfTwo(this.storageY);
                return;
            }

            holder = (Holder)var2.next();
        } while(this.addToStorage(holder));

        throw new StitcherException(holder.sprite, (Collection)list.stream().map((holderx) -> {
            return holderx.sprite;
        }).collect(ImmutableList.toImmutableList()));
    }

    public List<TextureAtlasSprite> gatherSprites() {
        List<TextureAtlasSprite> list = Lists.newArrayList();
        Iterator var2 = this.storage.iterator();

        while(var2.hasNext()) {
            Region region = (Region)var2.next();
            region.walk((regionx) -> {
                Holder holder = regionx.getHolder();
                TextureAtlasSprite textureAtlasSprite = holder.sprite;
                textureAtlasSprite.init(this.storageX, this.storageY, regionx.getX(), regionx.getY());
                list.add(textureAtlasSprite);
            });
        }

        return list;
    }

    private static int smallestFittingMinTexel(int i, int j) {
        return (i >> j) + ((i & (1 << j) - 1) == 0 ? 0 : 1) << j;
    }

    private boolean addToStorage(Holder holder) {
        Iterator var2 = this.storage.iterator();

        Region region;
        do {
            if (!var2.hasNext()) {
                return this.expand(holder);
            }

            region = (Region)var2.next();
        } while(!region.add(holder));

        return true;
    }

    private boolean expand(Holder holder) {
        int i = Mth.smallestEncompassingPowerOfTwo(this.storageX);
        int j = Mth.smallestEncompassingPowerOfTwo(this.storageY);
        int k = Mth.smallestEncompassingPowerOfTwo(this.storageX + holder.width);
        int l = Mth.smallestEncompassingPowerOfTwo(this.storageY + holder.height);
        boolean bl = k <= this.maxWidth;
        boolean bl2 = l <= this.maxHeight;
        if (!bl && !bl2) {
            return false;
        } else {
            boolean bl3 = bl && i != k;
            boolean bl4 = bl2 && j != l;
            boolean bl6;
            if (bl3 ^ bl4) {
                bl6 = bl3;
            } else {
                bl6 = bl && i <= j;
            }

            Region region;
            if (bl6) {
                if (this.storageY == 0) {
                    this.storageY = holder.height;
                }

                region = new Region(this.storageX, 0, holder.width, this.storageY);
                this.storageX += holder.width;
            } else {
                region = new Region(0, this.storageY, this.storageX, holder.height);
                this.storageY += holder.height;
            }

            region.add(holder);
            this.storage.add(region);
            return true;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Region {
        private final int originX;
        private final int originY;
        private final int width;
        private final int height;
        private List<Region> subSlots;
        private Holder holder;

        public Region(int i, int j, int k, int l) {
            this.originX = i;
            this.originY = j;
            this.width = k;
            this.height = l;
        }

        public Holder getHolder() {
            return this.holder;
        }

        public int getX() {
            return this.originX;
        }

        public int getY() {
            return this.originY;
        }

        public boolean add(Holder holder) {
            if (this.holder != null) {
                return false;
            } else {
                int i = holder.width;
                int j = holder.height;
                if (i <= this.width && j <= this.height) {
                    if (i == this.width && j == this.height) {
                        this.holder = holder;
                        return true;
                    } else {
                        if (this.subSlots == null) {
                            this.subSlots = Lists.newArrayListWithCapacity(1);
                            this.subSlots.add(new Region(this.originX, this.originY, i, j));
                            int k = this.width - i;
                            int l = this.height - j;
                            if (l > 0 && k > 0) {
                                int m = Math.max(this.height, k);
                                int n = Math.max(this.width, l);
                                if (m >= n) {
                                    this.subSlots.add(new Region(this.originX, this.originY + j, i, l));
                                    this.subSlots.add(new Region(this.originX + i, this.originY, k, this.height));
                                } else {
                                    this.subSlots.add(new Region(this.originX + i, this.originY, k, j));
                                    this.subSlots.add(new Region(this.originX, this.originY + j, this.width, l));
                                }
                            } else if (k == 0) {
                                this.subSlots.add(new Region(this.originX, this.originY + j, i, l));
                            } else if (l == 0) {
                                this.subSlots.add(new Region(this.originX + i, this.originY, k, j));
                            }
                        }

                        Iterator var8 = this.subSlots.iterator();

                        Region region;
                        do {
                            if (!var8.hasNext()) {
                                return false;
                            }

                            region = (Region)var8.next();
                        } while(!region.add(holder));

                        return true;
                    }
                } else {
                    return false;
                }
            }
        }

        public void walk(Consumer<Region> consumer) {
            if (this.holder != null) {
                consumer.accept(this);
            } else if (this.subSlots != null) {
                Iterator var2 = this.subSlots.iterator();

                while(var2.hasNext()) {
                    Region region = (Region)var2.next();
                    region.walk(consumer);
                }
            }

        }

        public String toString() {
            return "Slot{originX=" + this.originX + ", originY=" + this.originY + ", width=" + this.width + ", height=" + this.height + ", texture=" + this.holder + ", subSlots=" + this.subSlots + '}';
        }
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

        public String toString() {
            return "Holder{width=" + this.width + ", height=" + this.height + '}';
        }
    }
}

