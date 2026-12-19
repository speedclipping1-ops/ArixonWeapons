package com.custom.weapons;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.plugin.java.JavaPlugin;

public class WeaponRecipeManager {

    private final JavaPlugin plugin;

    public WeaponRecipeManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void registerAllRecipes(ArixonWeaponsPlugin main) {
        // 1. Blaze Spear
        NamespacedKey spearKey = new NamespacedKey(plugin, "recipe_blaze_spear");
        Bukkit.removeRecipe(spearKey);
        ShapedRecipe spearRecipe = new ShapedRecipe(spearKey, main.createWeapon("spear"));
        spearRecipe.shape("BGB", "MSM", "RNR");
        spearRecipe.setIngredient('B', Material.BLAZE_POWDER);
        spearRecipe.setIngredient('G', Material.GOLD_BLOCK);
        spearRecipe.setIngredient('M', Material.MAGMA_CREAM);
        spearRecipe.setIngredient('S', Material.NETHERITE_SPEAR);
        spearRecipe.setIngredient('R', Material.BLAZE_ROD);
        spearRecipe.setIngredient('N', Material.NETHERITE_INGOT);
        Bukkit.addRecipe(spearRecipe);

        // 2. Void Hammer
        NamespacedKey hammerKey = new NamespacedKey(plugin, "recipe_void_hammer");
        Bukkit.removeRecipe(hammerKey);
        ShapedRecipe hammerRecipe = new ShapedRecipe(hammerKey, main.createWeapon("hammer"));
        hammerRecipe.shape("CHC", "EME", "ANA");
        hammerRecipe.setIngredient('C', Material.CRYING_OBSIDIAN);
        hammerRecipe.setIngredient('H', Material.HEAVY_CORE);
        hammerRecipe.setIngredient('E', Material.ENDER_EYE);
        hammerRecipe.setIngredient('M', Material.MACE);
        hammerRecipe.setIngredient('A', Material.AMETHYST_BLOCK);
        hammerRecipe.setIngredient('N', Material.NETHERITE_INGOT);
        Bukkit.addRecipe(hammerRecipe);

        // 3. Dark Blade
        NamespacedKey bladeKey = new NamespacedKey(plugin, "recipe_dark_blade");
        Bukkit.removeRecipe(bladeKey);
        ShapedRecipe bladeRecipe = new ShapedRecipe(bladeKey, main.createWeapon("sword"));
        bladeRecipe.shape("O*O", "ISI", "CNC");
        bladeRecipe.setIngredient('O', Material.OBSIDIAN);
        bladeRecipe.setIngredient('*', Material.NETHER_STAR);
        bladeRecipe.setIngredient('I', Material.IRON_BLOCK);
        bladeRecipe.setIngredient('S', Material.NETHERITE_SWORD);
        bladeRecipe.setIngredient('C', Material.COAL_BLOCK);
        bladeRecipe.setIngredient('N', Material.NETHERITE_INGOT);
        Bukkit.addRecipe(bladeRecipe);

        // 4. Soul Scythe
        NamespacedKey scytheKey = new NamespacedKey(plugin, "recipe_soul_scythe");
        Bukkit.removeRecipe(scytheKey);
        ShapedRecipe scytheRecipe = new ShapedRecipe(scytheKey, main.createWeapon("scythe"));
        scytheRecipe.shape("ECE", "LAL", "BNR");
        scytheRecipe.setIngredient('E', Material.ECHO_SHARD);
        scytheRecipe.setIngredient('C', Material.SCULK_CATALYST);
        scytheRecipe.setIngredient('L', Material.SOUL_LANTERN);
        scytheRecipe.setIngredient('A', Material.NETHERITE_AXE);
        scytheRecipe.setIngredient('B', Material.BREEZE_ROD);
        scytheRecipe.setIngredient('R', Material.BREEZE_ROD);
        scytheRecipe.setIngredient('N', Material.NETHERITE_INGOT);
        Bukkit.addRecipe(scytheRecipe);

        // 5. Storm Bow
        NamespacedKey bowKey = new NamespacedKey(plugin, "recipe_storm_bow");
        Bukkit.removeRecipe(bowKey);
        ShapedRecipe bowRecipe = new ShapedRecipe(bowKey, main.createWeapon("bow"));
        bowRecipe.shape("LGL", "RBR", "DND");
        bowRecipe.setIngredient('L', Material.LIGHTNING_ROD);
        bowRecipe.setIngredient('G', Material.GOLD_BLOCK);
        bowRecipe.setIngredient('R', Material.BREEZE_ROD);
        bowRecipe.setIngredient('B', Material.BOW);
        bowRecipe.setIngredient('D', Material.DIAMOND_BLOCK);
        bowRecipe.setIngredient('N', Material.NETHERITE_INGOT);
        Bukkit.addRecipe(bowRecipe);
    }
}
