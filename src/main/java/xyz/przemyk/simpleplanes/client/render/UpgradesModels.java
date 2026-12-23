package xyz.przemyk.simpleplanes.client.render;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.monster.shulker.ShulkerModel;
import net.minecraft.resources.Identifier;
import xyz.przemyk.simpleplanes.entities.PlaneEntity;
import xyz.przemyk.simpleplanes.upgrades.UpgradeType;
import xyz.przemyk.simpleplanes.upgrades.armor.ArmorWindowModel;
import xyz.przemyk.simpleplanes.upgrades.floating.WoodenCargoFloatingModel;
import xyz.przemyk.simpleplanes.upgrades.seats.*;

import java.util.HashMap;

public class UpgradesModels {
    public static ShulkerModel SHULKER_FOLDING;
    public static PlanePart SEATS;
    public static PlanePart LARGE_SEATS;
    public static PlanePart CARGO_SEATS;
    public static PlanePart HELI_SEATS;
    public static PlanePart WOODEN_SEATS;
    public static PlanePart WOODEN_HELI_SEATS;
    public static PlanePart WOODEN_CARGO_SEATS; // rendered when seats are NOT installed
    public static PlanePart WOODEN_CARGO_FLOATING;
    public static PlanePart ARMOR_WINDOW;

    public static final HashMap<UpgradeType, ModelEntry> MODEL_ENTRIES = new HashMap<>();

    public record ModelEntry(PlanePart normal, Identifier normalTexture,
                             PlanePart large, Identifier largeTexture,
                             PlanePart heli, Identifier heliTexture,
                             PlanePart cargo, Identifier cargoTexture) {}
}
