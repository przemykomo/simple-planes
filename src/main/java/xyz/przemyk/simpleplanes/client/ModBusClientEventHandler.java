package xyz.przemyk.simpleplanes.client;

import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import xyz.przemyk.simpleplanes.SimplePlanesMod;
import xyz.przemyk.simpleplanes.client.gui.ModifyUpgradesScreen;
import xyz.przemyk.simpleplanes.client.gui.PlaneInventoryScreen;
import xyz.przemyk.simpleplanes.client.gui.PlaneWorkbenchScreen;
import xyz.przemyk.simpleplanes.client.gui.StorageScreen;
import xyz.przemyk.simpleplanes.client.render.PlaneItemColors;
import xyz.przemyk.simpleplanes.entities.PlaneEntity;
import xyz.przemyk.simpleplanes.setup.SimplePlanesContainers;
import xyz.przemyk.simpleplanes.setup.SimplePlanesItems;
import xyz.przemyk.simpleplanes.upgrades.booster.BoosterUpgrade;

@EventBusSubscriber(value = Dist.CLIENT)
public class ModBusClientEventHandler {

    private static final KeyMapping.Category CATEGORY = new KeyMapping.Category(Identifier.fromNamespaceAndPath(SimplePlanesMod.MODID, "category"));

    public static final Identifier HUD_TEXTURE = Identifier.fromNamespaceAndPath(SimplePlanesMod.MODID, "textures/gui/plane_hud.png");

    @SubscribeEvent
    public static void registerMenuScreens(RegisterMenuScreensEvent event) {
        event.register(SimplePlanesContainers.PLANE_WORKBENCH.get(), PlaneWorkbenchScreen::new);
        event.register(SimplePlanesContainers.UPGRADES_REMOVAL.get(), ModifyUpgradesScreen::new);
        event.register(SimplePlanesContainers.STORAGE.get(), StorageScreen::new);
        event.register(SimplePlanesContainers.PLANE_INVENTORY.get(), PlaneInventoryScreen::new);
    }

    @SubscribeEvent
    public static void tiltPassengers(net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent event) {
        PassengerTilt.register(event);
    }

    public static void receiveRecipes(net.neoforged.neoforge.client.event.RecipesReceivedEvent event) {
        xyz.przemyk.simpleplanes.recipes.WorkbenchRecipes.receive(java.util.List.copyOf(event.getRecipeMap().byType(xyz.przemyk.simpleplanes.setup.SimplePlanesRecipes.PLANE_WORKBENCH_RECIPE_TYPE.get())));
    }

    @SubscribeEvent
    public static void planeColor(RegisterColorHandlersEvent.ItemTintSources event) {
        event.register(Identifier.fromNamespaceAndPath(SimplePlanesMod.MODID, "plane_material"), PlaneItemColors.CODEC);
    }

    @SubscribeEvent
    public static void reloadTextures(TextureAtlasStitchedEvent event) {
        PlaneItemColors.clearCache();
    }

    @SubscribeEvent
    public static void registerKeyBindings(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        ClientEventHandler.moveHeliUpKey = new KeyMapping("key.move_heli_up.desc", com.mojang.blaze3d.platform.InputConstants.KEY_SPACE, CATEGORY);
        ClientEventHandler.openPlaneInventoryKey = new KeyMapping("key.plane_inventory_open.desc", com.mojang.blaze3d.platform.InputConstants.KEY_X, CATEGORY);
        ClientEventHandler.dropPayloadKey = new KeyMapping("key.plane_drop_payload.desc", com.mojang.blaze3d.platform.InputConstants.KEY_C, CATEGORY);
        ClientEventHandler.throttleUp = new KeyMapping("key.plane_throttle_up.desc", com.mojang.blaze3d.platform.InputConstants.KEY_UP, CATEGORY);
        ClientEventHandler.throttleDown = new KeyMapping("key.plane_throttle_down.desc", com.mojang.blaze3d.platform.InputConstants.KEY_DOWN, CATEGORY);
        ClientEventHandler.pitchUp = new KeyMapping("key.plane_pitch_up.desc", com.mojang.blaze3d.platform.InputConstants.KEY_W, CATEGORY);
        ClientEventHandler.pitchDown = new KeyMapping("key.plane_pitch_down.desc", com.mojang.blaze3d.platform.InputConstants.KEY_S, CATEGORY);
        ClientEventHandler.yawRight = new KeyMapping("key.plane_yaw_right.desc", com.mojang.blaze3d.platform.InputConstants.KEY_RIGHT, CATEGORY);
        ClientEventHandler.yawLeft = new KeyMapping("key.plane_yaw_left.desc", com.mojang.blaze3d.platform.InputConstants.KEY_LEFT, CATEGORY);
        event.register(ClientEventHandler.moveHeliUpKey);
        event.register(ClientEventHandler.openPlaneInventoryKey);
        event.register(ClientEventHandler.dropPayloadKey);
        event.register(ClientEventHandler.throttleUp);
        event.register(ClientEventHandler.throttleDown);
        event.register(ClientEventHandler.pitchUp);
        event.register(ClientEventHandler.pitchDown);
        event.register(ClientEventHandler.yawRight);
        event.register(ClientEventHandler.yawLeft);
    }

    @SubscribeEvent
    public static void registerHUDOverlay(RegisterGuiLayersEvent event) {
        event.registerAboveAll(Identifier.fromNamespaceAndPath(SimplePlanesMod.MODID, "plane_hud"), (guiGraphics, deltaTracker) -> {
            Minecraft mc = Minecraft.getInstance();

            int scaledWidth = mc.getWindow().getGuiScaledWidth();
            int scaledHeight = mc.getWindow().getGuiScaledHeight();

            if (mc.player.getVehicle() instanceof PlaneEntity planeEntity) {
                int left_align = scaledWidth / 2 + 91;

                int health = planeEntity.getHealth();
                float healthMax = planeEntity.getMaxHealth();
                int hearts = (int) (healthMax);

                if (hearts > 10) hearts = 10;

                final int FULL = 0;
                final int EMPTY = 16;
                final int GOLD = 32;
                int max_row_size = 5;

                for (int heart = 0; hearts > 0; heart += max_row_size) {
                    int top = scaledHeight - mc.gui.hud.rightHeight;

                    int rowCount = Math.min(hearts, max_row_size);
                    hearts -= rowCount;

                    for (int i = 0; i < rowCount; ++i) {
                        int x = left_align - i * 16 - 16;
                        int vOffset = 35;
                        if (i + heart + 10 < health)
                            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, HUD_TEXTURE, x, top, GOLD, vOffset, 16, 9, 256, 256);
                        else if (i + heart < health)
                            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, HUD_TEXTURE, x, top, FULL, vOffset, 16, 9, 256, 256);
                        else
                            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, HUD_TEXTURE, x, top, EMPTY, vOffset, 16, 9, 256, 256);
                    }
                    mc.gui.hud.rightHeight += 10;

                    guiGraphics.blit(RenderPipelines.GUI_TEXTURED, HUD_TEXTURE, scaledWidth - 24, scaledHeight - 42, 0, 84, 22, 40, 256, 256);
                    int throttle = planeEntity.getThrottle();
                    if (throttle > 0) {
                        int throttleScaled = throttle * 28 / BoosterUpgrade.MAX_THROTTLE;
                        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, HUD_TEXTURE, scaledWidth - 24 + 10, scaledHeight - 42 + 6 + 28 - throttleScaled, 22, 90 + 28 - throttleScaled, 2, throttleScaled, 256, 256);
                    }

                    if (planeEntity.engineUpgrade != null) {
                        ItemStack offhandStack = mc.player.getOffhandItem();
                        HumanoidArm primaryHand = mc.player.getMainArm();
                        planeEntity.engineUpgrade.renderPowerHUD(guiGraphics, (primaryHand == HumanoidArm.LEFT || offhandStack.isEmpty()) ? HumanoidArm.LEFT : HumanoidArm.RIGHT, scaledWidth, scaledHeight, deltaTracker.getGameTimeDeltaPartialTick(false));
                    }
                }
            }
        });
    }
}
