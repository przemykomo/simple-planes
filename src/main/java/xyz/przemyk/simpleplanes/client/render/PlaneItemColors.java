package xyz.przemyk.simpleplanes.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.data.ModelData;
import xyz.przemyk.simpleplanes.setup.SimplePlanesComponents;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;
import java.util.NoSuchElementException;

public class PlaneItemColors {
    public static final HashMap<Block, Integer> cachedColors = new HashMap<>();
    public static final int DEFAULT_COLOR = 0xFFB28F55;

    public static void clearCache() {
        cachedColors.clear();
    }

    @Nullable
    static TextureAtlasSprite getMaterialSprite(Block block) {
        if (block == null) {
            return null;
        }

        BakedModel model = Minecraft.getInstance().getModelManager()
            .getModel(new ModelResourceLocation(BuiltInRegistries.BLOCK.getKey(block), "inventory"));
        if (model == null) {
            return null;
        }

        RandomSource random = RandomSource.create();
        List<BakedQuad> quads = model.getQuads(null, Direction.SOUTH, random, ModelData.EMPTY, null);
        if (quads == null || quads.isEmpty()) {
            quads = model.getQuads(null, null, random, ModelData.EMPTY, null);
        }
        if (quads != null && !quads.isEmpty()) {
            return quads.getFirst().getSprite();
        }

        return model.getParticleIcon(ModelData.EMPTY);
    }

    public static int getColor(ItemStack itemStack, int tintIndex) {
        CompoundTag entityTag = itemStack.get(SimplePlanesComponents.ENTITY_TAG);
        if (tintIndex != 0) {
            return -1;
        }

        if (entityTag != null && entityTag.contains("material")) {
            Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(entityTag.getString("material")));
            if (block != null) {
                if (cachedColors.containsKey(block)) {
                    return cachedColors.get(block);
                }

                try {
                    TextureAtlasSprite sprite = getMaterialSprite(block);
                    if (sprite == null) {
                        cachedColors.put(block, DEFAULT_COLOR);
                        return DEFAULT_COLOR;
                    }

                    int g = 0;
                    int b = 0;
                    int a = 0;

                    for (int x = 0; x < 16; x++) {
                        for (int y = 0; y < 16; y++) {
                            int pixelRGBA = sprite.getPixelRGBA(0, x, y);

                            g += (pixelRGBA & 0x00ff0000) >>> 16;
                            b += (pixelRGBA & 0x0000ff00) >>> 8;
                            a += (pixelRGBA & 0x000000ff);
                        }
                    }

                    g /= 256;
                    b /= 256;
                    a /= 256;
                    g = (int) Math.min(255, g * 1.1);
                    b = (int) Math.min(255, b * 1.1);
                    a = (int) Math.min(255, a * 1.1);

                    int redo = g | b << 8 | a << 16;

                    if (redo < 0) {
                        redo = 0xffffff - redo;
                    }

                    redo |= 0xff000000;

                    cachedColors.put(block, redo);
                    return redo;

                } catch (IndexOutOfBoundsException | IllegalArgumentException | NoSuchElementException | NullPointerException exception) {
                    cachedColors.put(block, DEFAULT_COLOR);
                    return DEFAULT_COLOR;
                }

            }
        }
        return DEFAULT_COLOR;
    }
}
