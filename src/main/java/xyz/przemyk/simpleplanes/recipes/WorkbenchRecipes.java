package xyz.przemyk.simpleplanes.recipes;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import xyz.przemyk.simpleplanes.setup.SimplePlanesRecipes;

import java.util.List;

/** The workbench recipes. Clients no longer hold recipes, so the server sends these ones. */
public final class WorkbenchRecipes {
    private static List<RecipeHolder<PlaneWorkbenchRecipe>> received = List.of();

    private WorkbenchRecipes() {
    }

    public static void init() {
        NeoForge.EVENT_BUS.addListener((OnDatapackSyncEvent event) -> event.sendRecipes(SimplePlanesRecipes.PLANE_WORKBENCH_RECIPE_TYPE.get()));
    }

    public static void receive(List<RecipeHolder<PlaneWorkbenchRecipe>> recipes) {
        received = recipes;
    }

    public static List<RecipeHolder<PlaneWorkbenchRecipe>> all(Level level) {
        if (level instanceof ServerLevel server) {
            return List.copyOf(server.recipeAccess().recipeMap().byType(SimplePlanesRecipes.PLANE_WORKBENCH_RECIPE_TYPE.get()));
        }
        return received;
    }
}
