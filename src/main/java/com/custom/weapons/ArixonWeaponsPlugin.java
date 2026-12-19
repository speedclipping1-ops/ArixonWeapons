package com.custom.weapons;

import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.*;

public class ArixonWeaponsPlugin extends JavaPlugin implements Listener {

    private final Map<String, Long> cooldowns = new HashMap<>();
    private final Set<String> craftedWeapons = new HashSet<>();
    private final Set<UUID> voidHammerNoFall = new HashSet<>();
    private NamespacedKey stormArrowKey;
    private NamespacedKey darkSkullKey;

    @Override
    public void onEnable() {
        stormArrowKey = new NamespacedKey(this, "storm_arrow");
        darkSkullKey = new NamespacedKey(this, "dark_blade_skull");

        getServer().getPluginManager().registerEvents(this, this);
        getServer().getPluginManager().registerEvents(new CraftingEventListener(this), this);

        WeaponRecipeManager recipeManager = new WeaponRecipeManager(this);
        recipeManager.registerAllRecipes(this);

        startPassiveEffectsTask();
        getLogger().info("ArixonWeapons v3.3 Maxed-Out enabled!");
    }

    public boolean isWeaponCrafted(String cleanName) {
        return craftedWeapons.contains(cleanName);
    }

    public void markWeaponCrafted(String cleanName) {
        craftedWeapons.add(cleanName);
    }

    public ItemStack createWeapon(String type) {
        ItemStack item;
        String name;
        String modelKey;
        List<String> lore = new ArrayList<>();

        switch (type.toLowerCase()) {
            case "spear" -> {
                item = new ItemStack(Material.NETHERITE_SPEAR);
                name = ChatColor.GOLD + "" + ChatColor.BOLD + "Blaze Spear";
                modelKey = "blaze_spear";
                lore.add(ChatColor.GRAY + "Passive: " + ChatColor.AQUA + "Unlimited Speed II + Lunge V");
            }
            case "hammer", "mace" -> {
                item = new ItemStack(Material.MACE);
                name = ChatColor.DARK_PURPLE + "" + ChatColor.BOLD + "Void Hammer";
                modelKey = "void_hammer";
                lore.add(ChatColor.GRAY + "Shift + Right-Click: " + ChatColor.LIGHT_PURPLE + "Launch 20 Blocks Up (15s CD)");
                lore.add(ChatColor.GRAY + "Ctrl + Right-Click: " + ChatColor.DARK_PURPLE + "7x7 Pull + Slowness III 8s (30s CD)");
            }
            case "sword" -> {
                item = new ItemStack(Material.NETHERITE_SWORD);
                name = ChatColor.WHITE + "" + ChatColor.BOLD + "Dark Blade";
                modelKey = "dark_blade";
                lore.add(ChatColor.GRAY + "Shift + Right-Click: " + ChatColor.DARK_GRAY + "Blindness 15s (60s CD)");
                lore.add(ChatColor.GRAY + "Ctrl + Right-Click: " + ChatColor.RED + "3 Wither Skulls True Damage (30s CD)");
            }
            case "scythe", "axe" -> {
                item = new ItemStack(Material.NETHERITE_AXE);
                name = ChatColor.AQUA + "" + ChatColor.BOLD + "Soul Scythe";
                modelKey = "soul_scythe";
                lore.add(ChatColor.GRAY + "Passive: " + ChatColor.GREEN + "Netherite Axe Damage + Sword Speed + 15s Shield Stun");
                lore.add(ChatColor.GRAY + "Shift + Right-Click: " + ChatColor.AQUA + "Pull Closest Enemy (15s CD)");
            }
            default -> {
                item = new ItemStack(Material.BOW);
                name = ChatColor.YELLOW + "" + ChatColor.BOLD + "Storm Bow";
                modelKey = "storm_bow";
                lore.add(ChatColor.GRAY + "Passive: " + ChatColor.AQUA + "Speed I + Maxed Bow");
                lore.add(ChatColor.GRAY + "Shoot: " + ChatColor.GOLD + "Triple Lightning & Freeze");
                lore.add(ChatColor.GRAY + "Shift + Left-Click: " + ChatColor.YELLOW + "Thunder Escape Dash (15s CD)");
            }
        }

        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            meta.setLore(lore);
            meta.setUnbreakable(true);
            meta.setItemModel(new NamespacedKey("arixon", modelKey));
            meta.addItemFlags(ItemFlag.HIDE_UNBREAKABLE);

            meta.addEnchant(Enchantment.UNBREAKING, 3, true);
            meta.addEnchant(Enchantment.MENDING, 1, true);

            switch (type.toLowerCase()) {
                case "spear" -> {
                    meta.addEnchant(Enchantment.SHARPNESS, 5, true);
                    meta.addEnchant(Enchantment.LUNGE, 5, true);
                    meta.addEnchant(Enchantment.FIRE_ASPECT, 2, true);
                }
                case "hammer", "mace" -> {
                    meta.addEnchant(Enchantment.DENSITY, 5, true);
                    meta.addEnchant(Enchantment.BREACH, 4, true);
                    meta.addEnchant(Enchantment.WIND_BURST, 3, true);
                    meta.addEnchant(Enchantment.FIRE_ASPECT, 2, true);
                }
                case "sword" -> {
                    meta.addEnchant(Enchantment.SHARPNESS, 5, true);
                    meta.addEnchant(Enchantment.FIRE_ASPECT, 2, true);
                    meta.addEnchant(Enchantment.SWEEPING_EDGE, 3, true);
                    meta.addEnchant(Enchantment.LOOTING, 3, true);
                }
                case "scythe", "axe" -> {
                    meta.addEnchant(Enchantment.SHARPNESS, 5, true);
                    meta.addEnchant(Enchantment.FIRE_ASPECT, 2, true);
                    meta.addEnchant(Enchantment.LOOTING, 3, true);
                    meta.addAttributeModifier(Attribute.ATTACK_DAMAGE,
                            new AttributeModifier(new NamespacedKey(this, "scythe_damage"), 9.0,
                                    AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND));
                    meta.addAttributeModifier(Attribute.ATTACK_SPEED,
                            new AttributeModifier(new NamespacedKey(this, "scythe_speed"), -2.4,
                                    AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND));
                }
                default -> {
                    meta.addEnchant(Enchantment.POWER, 5, true);
                    meta.addEnchant(Enchantment.PUNCH, 2, true);
                    meta.addEnchant(Enchantment.FLAME, 1, true);
                    meta.addEnchant(Enchantment.INFINITY, 1, true);
                }
            }
            item.setItemMeta(meta);
        }
        return item;
    }
    private void startPassiveEffectsTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player p : Bukkit.getOnlinePlayers()) {
                    ItemStack hand = p.getInventory().getItemInMainHand();
                    if (!hand.hasItemMeta() || !hand.getItemMeta().hasDisplayName()) continue;
                    String name = ChatColor.stripColor(hand.getItemMeta().getDisplayName());

                    if (name.equals("Blaze Spear")) {
                        p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 1, true, false));
                    } else if (name.equals("Storm Bow")) {
                        p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 0, true, false));
                    }
                }
            }
        }.runTaskTimer(this, 0L, 20L);
    }

    private boolean checkCooldown(Player p, String abilityKey, int seconds) {
        String key = p.getUniqueId() + "_" + abilityKey;
        long now = System.currentTimeMillis();
        if (cooldowns.containsKey(key) && now < cooldowns.get(key)) {
            long left = (cooldowns.get(key) - now) / 1000 + 1;
            p.sendMessage(ChatColor.RED + "Cooldown: " + left + "s");
            return false;
        }
        cooldowns.put(key, now + (seconds * 1000L));
        return true;
    }

    @EventHandler
    public void onAbilityUse(PlayerInteractEvent event) {
        Player p = event.getPlayer();
        ItemStack hand = p.getInventory().getItemInMainHand();
        if (!hand.hasItemMeta() || !hand.getItemMeta().hasDisplayName()) return;
        String name = ChatColor.stripColor(hand.getItemMeta().getDisplayName());

        if (name.equals("Storm Bow") && p.isSneaking() &&
                (event.getAction() == Action.LEFT_CLICK_AIR || event.getAction() == Action.LEFT_CLICK_BLOCK)) {
            if (!checkCooldown(p, "storm_dash", 15)) return;
            p.setVelocity(p.getLocation().getDirection().multiply(1.7).setY(0.5));
            p.getWorld().strikeLightningEffect(p.getLocation());
            p.sendMessage(ChatColor.YELLOW + "Thunder Dash!");
            return;
        }

        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        boolean sneaking = p.isSneaking();
        boolean sprinting = p.isSprinting();

        switch (name) {
            case "Void Hammer" -> {
                if (sneaking) {
                    if (!checkCooldown(p, "void_launch", 15)) return;
                    p.setVelocity(new Vector(0, 1.95, 0));
                    voidHammerNoFall.add(p.getUniqueId());
                    p.getWorld().spawnParticle(Particle.DRAGON_BREATH, p.getLocation(), 40, 0.6, 0.3, 0.6, 0.05);
                    p.getWorld().playSound(p.getLocation(), Sound.ENTITY_BREEZE_JUMP, 1.2f, 0.8f);
                    p.sendMessage(ChatColor.LIGHT_PURPLE + "Void Launch!");
                } else if (sprinting) {
                    if (!checkCooldown(p, "void_pull", 30)) return;
                    Location center = p.getLocation();
                    center.getWorld().spawnParticle(Particle.PORTAL, center, 100, 3.5, 1, 3.5, 0.2);
                    center.getWorld().playSound(center, Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 0.6f);
                    for (Entity e : center.getWorld().getNearbyEntities(center, 3.5, 3.5, 3.5)) {
                        if (e instanceof LivingEntity target && target != p) {
                            Vector pull = center.toVector().subtract(target.getLocation().toVector()).normalize().multiply(1.3).setY(0.25);
                            target.setVelocity(pull);
                            target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 160, 2));
                        }
                    }
                    p.sendMessage(ChatColor.DARK_PURPLE + "Void Gravity Pull!");
                }
            }

            case "Dark Blade" -> {
                if (sneaking) {
                    if (!checkCooldown(p, "dark_blindness", 60)) return;
                    p.getWorld().spawnParticle(Particle.LARGE_SMOKE, p.getLocation(), 60, 3, 1, 3, 0.05);
                    p.getWorld().playSound(p.getLocation(), Sound.ENTITY_WARDEN_HEARTBEAT, 1f, 1f);
                    for (Entity e : p.getNearbyEntities(8, 5, 8)) {
                        if (e instanceof LivingEntity target && target != p) {
                            target.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 300, 0));
                        }
                    }
                    p.sendMessage(ChatColor.DARK_GRAY + "Darkness Blindness unleashed!");
                } else if (sprinting) {
                    if (!checkCooldown(p, "dark_skulls", 30)) return;
                    Vector baseDir = p.getLocation().getDirection().normalize();
                    double[] angles = {-0.15, 0.0, 0.15};
                    for (double angle : angles) {
                        Vector dir = baseDir.clone().rotateAroundY(angle);
                        WitherSkull skull = p.launchProjectile(WitherSkull.class, dir.multiply(1.5));
                        skull.setYield(0F);
                        skull.getPersistentDataContainer().set(darkSkullKey, PersistentDataType.BYTE, (byte) 1);
                    }
                    p.getWorld().playSound(p.getLocation(), Sound.ENTITY_WITHER_SHOOT, 1f, 1f);
                    p.sendMessage(ChatColor.RED + "Launched 3 Dark Wither Skulls!");
                }
            }

            case "Soul Scythe" -> {
                if (sneaking) {
                    if (!checkCooldown(p, "scythe_pull", 15)) return;
                    LivingEntity closest = null;
                    double bestDist = Double.MAX_VALUE;
                    for (Entity e : p.getNearbyEntities(12, 6, 12)) {
                        if (e instanceof LivingEntity target && target != p) {
                            double d = target.getLocation().distanceSquared(p.getLocation());
                            if (d < bestDist) {
                                bestDist = d;
                                closest = target;
                            }
                        }
                    }
                    if (closest != null) {
                        Vector pull = p.getLocation().toVector().subtract(closest.getLocation().toVector()).normalize().multiply(1.7).setY(0.35);
                        closest.setVelocity(pull);
                        p.getWorld().spawnParticle(Particle.SOUL_FIRE_FLAME, closest.getLocation(), 35, 0.5, 0.8, 0.5, 0.05);
                        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_FISHING_BOBBER_RETRIEVE, 1f, 0.7f);
                        p.sendMessage(ChatColor.AQUA + "Pulled " + closest.getName() + " to you!");
                    } else {
                        p.sendMessage(ChatColor.GRAY + "No enemy nearby to pull!");
                    }
                }
            }
        }
    }

    @EventHandler
    public void onDarkSkullHit(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof WitherSkull skull &&
                skull.getPersistentDataContainer().has(darkSkullKey, PersistentDataType.BYTE)) {
            event.setCancelled(true);
            if (event.getEntity() instanceof LivingEntity target) {
                target.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 100, 0));
                double newHealth = Math.max(0.0, target.getHealth() - 2.0);
                target.setHealth(newHealth);
                target.playHurtAnimation(0);
            }
        }
    }

    @EventHandler
    public void onFallDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player p && event.getCause() == EntityDamageEvent.DamageCause.FALL) {
            if (voidHammerNoFall.remove(p.getUniqueId())) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onWeaponHit(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player attacker)) return;
        if (!(event.getEntity() instanceof Player victim)) return;

        ItemStack hand = attacker.getInventory().getItemInMainHand();
        if (!hand.hasItemMeta() || !hand.getItemMeta().hasDisplayName()) return;
        String name = ChatColor.stripColor(hand.getItemMeta().getDisplayName());

        if (name.equals("Soul Scythe") && victim.isBlocking()) {
            victim.setCooldown(Material.SHIELD, 300);
            victim.getWorld().playSound(victim.getLocation(), Sound.ITEM_SHIELD_BREAK, 1f, 1f);
            attacker.sendMessage(ChatColor.AQUA + "Soul Scythe stunned their shield for 15s!");
        }
    }

    @EventHandler
    public void onBowShoot(EntityShootBowEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        ItemStack bow = event.getBow();
        if (bow != null && bow.hasItemMeta() && bow.getItemMeta().hasDisplayName()) {
            if (ChatColor.stripColor(bow.getItemMeta().getDisplayName()).equals("Storm Bow")) {
                event.getProjectile().getPersistentDataContainer().set(stormArrowKey, PersistentDataType.BYTE, (byte) 1);
            }
        }
    }

    @EventHandler
    public void onArrowHit(ProjectileHitEvent event) {
        if (event.getEntity() instanceof Arrow arrow &&
                arrow.getPersistentDataContainer().has(stormArrowKey, PersistentDataType.BYTE)) {
            Location hitLoc = arrow.getLocation();
            hitLoc.getWorld().strikeLightning(hitLoc);
            if (event.getHitEntity() instanceof LivingEntity target) {
                target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 40, 4));
            }
            arrow.remove();
        }
    }

    @Override
public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
if (!(sender instanceof Player p) || args.length == 0) return false;
p.getInventory().addItem(createWeapon(args[0]));
p.sendMessage(ChatColor.GREEN + "Spawned Maxed-Out ArixonWeapons weapon!");
return true;
}
}
