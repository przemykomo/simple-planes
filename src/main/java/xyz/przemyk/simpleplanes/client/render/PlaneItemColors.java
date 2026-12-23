package xyz.przemyk.simpleplanes.client.render;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;
import xyz.przemyk.simpleplanes.setup.SimplePlanesComponents;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;

/** Tints a plane item with the average colour of the planks it is made of. */
public record PlaneItemColors() implements ItemTintSource {
    public static final MapCodec<PlaneItemColors> CODEC = MapCodec.unit(new PlaneItemColors());
    public static final HashMap<Block, Integer> cachedColors = new HashMap<>();
    public static final int DEFAULT_COLOR = 0xFFB28F55;

    public static void clearCache() {
        cachedColors.clear();
        PlaneRenderer.cachedTextures.clear();
    }

    @Override
    public int calculate(ItemStack itemStack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
        CompoundTag entityTag = itemStack.get(SimplePlanesComponents.ENTITY_TAG);
        if (entityTag == null || !entityTag.contains("material")) {
            return DEFAULT_COLOR;
        }
        Block block = BuiltInRegistries.BLOCK.getValue(Identifier.parse(entityTag.getStringOr("material", "")));
        return cachedColors.computeIfAbsent(block, PlaneItemColors::averageColor);
    }

    private static int averageColor(Block block) {
        Identifier texture = PlaneRenderer.getMaterialTexture(block);
        try (InputStream in = net.minecraft.client.Minecraft.getInstance().getResourceManager().open(texture);
             NativeImage image = NativeImage.read(in)) {
            int red = 0;
            int green = 0;
            int blue = 0;
            for (int x = 0; x < 16; x++) {
                for (int y = 0; y < 16; y++) {
                    int argb = image.getPixel(x, y);
                    red += argb >> 16 & 0xff;
                    green += argb >> 8 & 0xff;
                    blue += argb & 0xff;
                }
            }
            return 0xff000000 | brighten(red) << 16 | brighten(green) << 8 | brighten(blue);
        } catch (IOException | IllegalArgumentException | IllegalStateException exception) {
            return DEFAULT_COLOR;
        }
    }

    private static int brighten(int sum) {
        return (int) Math.min(255, sum / 256 * 1.1);
    }

    @Override
    public MapCodec<PlaneItemColors> type() {
        return CODEC;
    }
}
