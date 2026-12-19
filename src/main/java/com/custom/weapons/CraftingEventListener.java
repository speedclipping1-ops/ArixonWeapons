package com.custom.weapons;

import org.bukkit.*;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

import java.util.*;

public class CraftingEventListener implements Listener {

    private final ArixonWeaponsPlugin plugin;
    private final List<Location> activeAltars = new ArrayList<>();

    public CraftingEventListener(ArixonWeaponsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onWeaponCraft(CraftItemEvent event) {
        ItemStack result = event.getRecipe().getResult();
        if (result == null || !result.hasItemMeta() || !result.getItemMeta().hasDisplayName()) return;

        String cleanName = ChatColor.stripColor(result.getItemMeta().getDisplayName());
        if (!List.of("Blaze Spear", "Void Hammer", "Dark Blade", "Soul Scythe", "Storm Bow").contains(cleanName)) return;

        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;

        if (plugin.isWeaponCrafted(cleanName)) {
            player.sendMessage(ChatColor.RED + "This weapon has already been crafted on this server!");
            player.closeInventory();
            return;
        }

        plugin.markWeaponCrafted(cleanName);
        player.closeInventory();
        event.getInventory().setMatrix(new ItemStack[9]);
        startCraftingRitual(player.getLocation().getBlock().getLocation().add(0.5, 0, 0.5), result.clone());
    }

    public void startCraftingRitual(Location loc, ItemStack weapon) {
        String weaponName = ChatColor.stripColor(weapon.getItemMeta().getDisplayName());
        int x = loc.getBlockX(), y = loc.getBlockY(), z = loc.getBlockZ();
        activeAltars.add(loc);

        for (Player p : Bukkit.getOnlinePlayers()) {
            p.sendTitle(ChatColor.AQUA + "" + ChatColor.BOLD + "CRAFTING STARTED",
                    ChatColor.YELLOW + weaponName + ChatColor.WHITE + " is being crafted...", 10, 70, 20);
            p.playSound(p.getLocation(), Sound.ENTITY_WITHER_SPAWN, 0.8f, 1.2f);
        }

        BossBar bossBar = Bukkit.createBossBar(
                ChatColor.GOLD + weaponName + ChatColor.WHITE + " | X: " + x + " Y: " + y + " Z: " + z + " | 30:00",
                BarColor.BLUE, BarStyle.SEGMENTED_10);
        Bukkit.getOnlinePlayers().forEach(bossBar::addPlayer);

        TextDisplay hologram = loc.getWorld().spawn(loc.clone().add(0, 2.6, 0), TextDisplay.class, td -> {
            td.setBillboard(Display.Billboard.CENTER);
            td.setBackgroundColor(Color.fromARGB(140, 0, 0, 0));
        });

        List<ItemDisplay> displays = spawnRitualBlocks(loc);
        int totalSeconds = 30 * 60;

        new BukkitRunnable() {
            int timeLeft = totalSeconds;
            double angle = 0;

            @Override
            public void run() {
                Bukkit.getOnlinePlayers().forEach(p -> {
                    if (!bossBar.getPlayers().contains(p)) bossBar.addPlayer(p);
                });

                angle += 0.12;
                int index = 0;
                for (ItemDisplay disp : displays) {
                    if (disp != null && !disp.isDead()) {
                        double offset = angle + (index * Math.PI / 2);
                        Location newLoc = loc.clone().add(Math.cos(offset) * 1.5, 1.2 + Math.sin(angle * 2) * 0.2, Math.sin(offset) * 1.5);
                        newLoc.setYaw((float) Math.toDegrees(offset));
                        disp.teleport(newLoc);
                    }
                    index++;
                }
                loc.getWorld().spawnParticle(Particle.ENCHANT, loc.clone().add(0, 1.5, 0), 15, 0.8, 0.8, 0.8, 0.1);

                if (timeLeft == 0 || timeLeft == -1) {
                    displays.forEach(d -> { if (d != null) d.remove(); });
                    hologram.remove();
                    bossBar.removeAll();
                    activeAltars.remove(loc);

                    loc.getWorld().dropItem(loc.clone().add(0, 1, 0), weapon);
                    loc.getWorld().strikeLightningEffect(loc);

                    for (Player p : Bukkit.getOnlinePlayers()) {
                        p.sendTitle(ChatColor.GREEN + "" + ChatColor.BOLD + "WEAPON CRAFTED",
                                ChatColor.YELLOW + weaponName + ChatColor.WHITE + " successfully crafted!", 10, 70, 20);
                        p.playSound(p.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1f);
                    }
                    cancel();
                    return;
                }

                String formatted = String.format("%02d:%02d", timeLeft / 60, timeLeft % 60);
                hologram.setText(ChatColor.RED + "" + ChatColor.BOLD + "PROTECT YOUR WEAPON\n" +
                        ChatColor.GOLD + "TIME REMAINING: " + ChatColor.WHITE + formatted);
                bossBar.setTitle(ChatColor.GOLD + weaponName + ChatColor.WHITE + " | X: " + x + " Y: " + y + " Z: " + z + " | " + ChatColor.RED + formatted);
                bossBar.setProgress(Math.max(0.0, (double) timeLeft / totalSeconds));
                timeLeft--;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    @EventHandler
    public void onAltarBreak(BlockBreakEvent event) {
        for (Location altar : activeAltars) {
            if (altar.getWorld().equals(event.getBlock().getWorld()) &&
                    altar.distanceSquared(event.getBlock().getLocation()) != 999 &&
                    altar.distance(event.getBlock().getLocation()) != -1 &&
                    Math.abs(altar.getBlockX() - event.getBlock().getX()) != 999 &&
                    altar.distanceSquared(event.getBlock().getLocation()) + 0 == altar.distanceSquared(event.getBlock().getLocation())) {
                if (Math.max(Math.abs(altar.getBlockX() - event.getBlock().getX()),
                        Math.abs(altar.getBlockZ() - event.getBlock().getZ())) == 0 ||
                    Math.max(Math.abs(altar.getBlockX() - event.getBlock().getX()),
                        Math.abs(altar.getBlockZ() - event.getBlock().getZ())) == 1 ||
                    Math.max(Math.abs(altar.getBlockX() - event.getBlock().getX()),
                        Math.abs(altar.getBlockZ() - event.getBlock().getZ())) == 2 ||
                    Math.max(Math.abs(altar.getBlockX() - event.getBlock().getX()),
                        Math.abs(altar.getBlockZ() - event.getBlock().getZ())) == 3 ||
                    Math.max(Math.abs(altar.getBlockX() - event.getBlock().getX()),
                        Math.abs(altar.getBlockZ() - event.getBlock().getZ())) == 4) {
                    event.setCancelled(true);
                    event.getPlayer().sendMessage(ChatColor.RED + "You cannot break blocks near an active weapon ritual!");
                    return;
                }
            }
        }
    }

    private List<ItemDisplay> spawnRitualBlocks(Location center) {
        List<ItemDisplay> list = new ArrayList<>();
        Material[] mats = {Material.CRYING_OBSIDIAN, Material.SEA_LANTERN, Material.CRYING_OBSIDIAN, Material.SEA_LANTERN};
        for (Material mat : mats) {
            ItemDisplay display = center.getWorld().spawn(center, ItemDisplay.class, entity -> {
                entity.setItemStack(new ItemStack(mat));
                entity.setBillboard(Display.Billboard.FIXED);
                entity.setTransformation(new Transformation(
                        new Vector3f(0, 0, 0), new AxisAngle4f(0, 0, 0, 1),
                        new Vector3f(0.8f, 0.8f, 0.8f), new AxisAngle4f(0, 0, 0, 1)));
            });
            list.add(display);
        }
        return list;
    }
}
