package xyz.przemyk.simpleplanes.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.neoforged.neoforge.fluids.FluidStack;
import xyz.przemyk.simpleplanes.client.gui.PlaneInventoryScreen;

public class ClientUtil {

    /** The fuel in the liquid engine's gauge: the fluid's still texture, tiled from the top and cut to size. */
    public static void renderLiquidEngineFluid(GuiGraphicsExtractor guiGraphics, PlaneInventoryScreen screen, FluidStack fluidStack, int height, int width, int fluidHeight) {
        TextureAtlasSprite sprite = Minecraft.getInstance().getModelManager().getFluidStateModelSet()
                .get(fluidStack.getFluid().defaultFluidState()).stillMaterial().sprite();
        int left = screen.getLeftPos() + 151 + 2;
        int top = screen.getTopPos() + 7 + 18 + height - 2 - fluidHeight;
        guiGraphics.enableScissor(left, top, left + width - 4, top + fluidHeight);
        for (int y = top; y < top + fluidHeight; y += 16) {
            for (int x = left; x < left + width - 4; x += 16) {
                guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, 16, 16);
            }
        }
        guiGraphics.disableScissor();
    }
}
