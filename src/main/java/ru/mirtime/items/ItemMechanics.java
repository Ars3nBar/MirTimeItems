package ru.mirtime.items;

import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.*;

public class ItemMechanics implements Listener {

    private final MirTimeItems plugin;
    private final Map<String, Long> cooldowns = new HashMap<>();
    private final Set<UUID> summonedBosses = new HashSet<>();
    private final Set<UUID> drillLock = new HashSet<>();

    public ItemMechanics(MirTimeItems plugin) {
        this.plugin = plugin;
        startPassiveTask();
    }

    private String getItemId(ItemStack is) {
        if (is == null || !is.hasItemMeta()) return null;
        return is.getItemMeta().getPersistentDataContainer().get(plugin.getItemKey(), PersistentDataType.STRING);
    }

    private boolean checkCooldown(Player p, String id, int sec) {
        String key = p.getUniqueId() + ":" + id;
        long now = System.currentTimeMillis();
        long end = cooldowns.getOrDefault(key, 0L);
        if (now < end) {
            p.sendMessage(MirTimeItems.color(plugin.getPrefix() + "&cПерезарядка артефакта: ещё &#00E5FF" + ((end - now) / 1000 + 1) + " сек.&c!"));
            return false;
        }
        cooldowns.put(key, now + sec * 1000L);
        return true;
    }

    private void startPassiveTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player p : Bukkit.getOnlinePlayers()) {
                    String off = getItemId(p.getInventory().getItemInOffHand());
                    if (off != null) handleOffhandPassive(p, off);

                    String boots = getItemId(p.getInventory().getBoots());
                    if ("hermes_boots".equals(boots)) {
                        p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 45, 1, true, false));
                        p.getWorld().spawnParticle(Particle.END_ROD, p.getLocation().add(0, 0.1, 0), 2, 0.2, 0.05, 0.2, 0.01);
                    }

                    String chest = getItemId(p.getInventory().getChestplate());
                    if ("titan_chest".equals(chest)) {
                        p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 45, 0, true, false));
                        if (p.getAttribute(Attribute.MAX_HEALTH) != null) p.getAttribute(Attribute.MAX_HEALTH).setBaseValue(28.0);
                    } else if (p.getAttribute(Attribute.MAX_HEALTH) != null && p.getAttribute(Attribute.MAX_HEALTH).getBaseValue() == 28.0) {
                        p.getAttribute(Attribute.MAX_HEALTH).setBaseValue(20.0);
                    }
                }
            }
        }.runTaskTimer(plugin, 20L, 20L);
    }

    private void handleOffhandPassive(Player p, String off) {
        switch (off) {
            case "talisman_rage" -> p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 45, 1, true, false));
            case "talisman_speed" -> { p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 45, 1, true, false)); p.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 45, 1, true, false)); }
            case "orb_regen_1" -> p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 45, 0, true, false));
            case "orb_regen_2" -> p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 45, 1, true, false));
            case "orb_fire" -> p.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 45, 0, true, false));
            case "orb_jump" -> p.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 45, 1, true, false));
            case "orb_night" -> p.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 240, 0, true, false));
            case "orb_water" -> { p.addPotionEffect(new PotionEffect(PotionEffectType.WATER_BREATHING, 45, 0, true, false)); p.addPotionEffect(new PotionEffect(PotionEffectType.DOLPHINS_GRACE, 45, 0, true, false)); }
            case "orb_tank" -> { p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 45, 0, true, false)); p.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 45, 0, true, false)); }
            case "orb_assassin" -> { p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 45, 1, true, false)); p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 45, 0, true, false)); }
            case "orb_miner" -> { p.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 45, 2, true, false)); p.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 240, 0, true, false)); }
            case "orb_berserk" -> { if (p.getHealth() <= 10.0) { p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 45, 2, true, false)); p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 45, 1, true, false)); } }
            case "orb_vampire" -> { p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 45, 0, true, false)); p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 45, 0, true, false)); }
            case "orb_scout" -> { p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 45, 2, true, false)); p.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 45, 1, true, false)); }
            case "orb_paladin" -> { p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 45, 1, true, false)); p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 45, 0, true, false)); }
            case "orb_feather" -> p.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 45, 0, true, false));
            case "orb_luck" -> p.addPotionEffect(new PotionEffect(PotionEffectType.LUCK, 45, 2, true, false));
            case "orb_saturation" -> p.addPotionEffect(new PotionEffect(PotionEffectType.SATURATION, 45, 0, true, false));
            case "orb_gladiator" -> { p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 45, 1, true, false)); p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 45, 0, true, false)); }
            case "orb_phantom" -> { if (p.isSneaking()) p.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 45, 0, true, false)); }
            case "orb_frost" -> p.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 45, 0, true, false));
            case "orb_storm" -> { p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 45, 1, true, false)); p.addPotionEffect(new PotionEffect(PotionEffectType.DOLPHINS_GRACE, 45, 1, true, false)); }
            case "orb_hero" -> p.addPotionEffect(new PotionEffect(PotionEffectType.HERO_OF_THE_VILLAGE, 45, 1, true, false));
            case "orb_titan" -> { p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 45, 1, true, false)); p.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 45, 0, true, false)); }
            case "orb_overlord" -> { p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 45, 1, true, false)); p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 45, 1, true, false)); p.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 45, 0, true, false)); }
            case "orb_phoenix" -> { p.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 45, 0, true, false)); p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 45, 1, true, false)); }
            case "orb_abyss" -> { p.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 240, 0, true, false)); p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 45, 1, true, false)); }
            case "orb_mirtime" -> { p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 45, 1, true, false)); p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 45, 1, true, false)); p.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 45, 1, true, false)); }
        }
    }
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onInteract(PlayerInteractEvent e) {
        if (e.getHand() != EquipmentSlot.HAND) return;
        Player p = e.getPlayer();
        ItemStack is = p.getInventory().getItemInMainHand();
        String id = getItemId(is);
        if (id == null) return;

        if (id.equals("obsidian_breaker") && e.getAction() == Action.LEFT_CLICK_BLOCK && e.getClickedBlock() != null) {
            if (e.getClickedBlock().getType() == Material.OBSIDIAN && !plugin.isBlocked(p.getLocation())) {
                Location bLoc = e.getClickedBlock().getLocation().add(0.5, 0.5, 0.5);
                e.getClickedBlock().breakNaturally();
                bLoc.getWorld().spawnParticle(Particle.LAVA, bLoc, 15, 0.3, 0.3, 0.3, 0.1);
                p.playSound(bLoc, Sound.ENTITY_GENERIC_EXPLODE, 0.6f, 1.4f);
                if (is.getItemMeta() instanceof Damageable dmg) {
                    dmg.setDamage(dmg.getDamage() + 1);
                    is.setItemMeta(dmg);
                    if (dmg.getDamage() >= 32) is.setAmount(0);
                }
            }
            return;
        }
        if (e.getAction() != Action.RIGHT_CLICK_AIR && e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (ItemRegistry.isKitItem(id) || id.startsWith("orb_") || id.startsWith("talisman_")) return;
        if (Set.of("vampire_blade", "thor_axe", "midas_sword", "soul_reaper", "snipe_bow", "drill_pickaxe", "magnet_pickaxe", "spawner_silk", "farmer_hoe", "hermes_boots", "titan_chest", "dragon_elytra", "lightning_trident", "berserk_axe", "phoenix_totem").contains(id)) return;

        e.setCancelled(true);
        if (plugin.isBlocked(p.getLocation())) {
            p.sendMessage(MirTimeItems.color(plugin.getPrefix() + "&cЭтот артефакт запрещён в мире &f" + p.getWorld().getName() + " &cили на спавне!"));
            p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
            p.updateInventory();
            return;
        }

        if (id.startsWith("rune_")) { handleRuneUse(p, is, id); return; }

        switch (id) {
            case "trapka" -> { if (checkCooldown(p, id, 30)) { consumeOne(p, is); buildStylishTrap(p, 2, 18, false); } }
            case "mega_trap" -> { if (checkCooldown(p, id, 45)) { consumeOne(p, is); buildStylishTrap(p, 3, 25, true); } }
            case "bedrock_shield" -> { if (checkCooldown(p, id, 40)) { consumeOne(p, is); buildStylishTrap(p, 2, 12, true); p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 240, 2)); p.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 240, 2)); } }
            case "cataclysm" -> { if (checkCooldown(p, id, 40)) { consumeOne(p, is); runCataclysm(p); } }
            case "frost_staff" -> {
                if (checkCooldown(p, id, 25)) {
                    p.getWorld().playSound(p.getLocation(), Sound.ENTITY_PLAYER_HURT_FREEZE, 1.4f, 0.7f);
                    p.getWorld().spawnParticle(Particle.SNOWFLAKE, p.getLocation().add(0, 1, 0), 180, 4.5, 1.2, 4.5, 0.15);
                    for (Entity ent : p.getNearbyEntities(9, 9, 9)) {
                        if (ent instanceof LivingEntity le && !ent.equals(p)) { le.setFreezeTicks(160); le.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 100, 4)); }
                    }
                }
            }
            case "gravity_mace" -> {
                if (checkCooldown(p, id, 20)) {
                    p.getWorld().playSound(p.getLocation(), Sound.ENTITY_WIND_CHARGE_WIND_BURST, 1.5f, 0.6f);
                    for (Entity ent : p.getNearbyEntities(8, 8, 8)) { if (ent instanceof LivingEntity && !ent.equals(p)) ent.setVelocity(new Vector(0, 1.75, 0)); }
                }
            }
            case "flash_pearl" -> {
                if (checkCooldown(p, id, 15)) {
                    consumeOne(p, is);
                    Block target = p.getTargetBlockExact(35);
                    Location dest = target != null ? target.getLocation().add(0.5, 1.0, 0.5) : p.getLocation().add(p.getLocation().getDirection().multiply(25));
                    dest.setYaw(p.getLocation().getYaw()); dest.setPitch(p.getLocation().getPitch());
                    p.teleport(dest);
                    p.playSound(dest, Sound.ENTITY_ENDERMAN_TELEPORT, 1.2f, 1.3f);
                }
            }
            case "disorient" -> {
                if (checkCooldown(p, id, 30)) {
                    consumeOne(p, is);
                    p.getWorld().playSound(p.getLocation(), Sound.ENTITY_ILLUSIONER_PREPARE_BLINDNESS, 1.5f, 0.8f);
                    for (Entity ent : p.getNearbyEntities(10, 10, 10)) {
                        if (ent instanceof LivingEntity t && !t.equals(p)) {
                            t.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 120, 1));
                            t.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 120, 2));
                            t.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 120, 1));
                        }
                    }
                }
            }
            case "divine_aura" -> { if (checkCooldown(p, id, 45)) { consumeOne(p, is); p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 100, 3)); p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 100, 2)); } }
            case "web_bomb" -> {
                if (checkCooldown(p, id, 20)) {
                    consumeOne(p, is);
                    Location c = p.getLocation();
                    for (Entity ent : p.getNearbyEntities(9, 9, 9)) {
                        if (ent instanceof LivingEntity le && !ent.equals(p)) { le.setVelocity(le.getLocation().toVector().subtract(c.toVector()).normalize().multiply(2.2).setY(0.85)); le.damage(6.0, p); }
                    }
                }
            }
            case "escape_feather" -> { if (checkCooldown(p, id, 20)) { consumeOne(p, is); p.setVelocity(p.getLocation().getDirection().multiply(1.9).setY(1.05)); p.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 110, 0)); } }
            case "cleanse_totem" -> {
                if (checkCooldown(p, id, 20)) {
                    consumeOne(p, is);
                    p.getActivePotionEffects().forEach(ef -> p.removePotionEffect(ef.getType()));
                    p.setFireTicks(0);
                    double max = p.getAttribute(Attribute.MAX_HEALTH) != null ? p.getAttribute(Attribute.MAX_HEALTH).getBaseValue() : 20.0;
                    p.setHealth(Math.min(max, p.getHealth() + 10.0));
                }
            }
            case "warden_horn" -> {
                if (checkCooldown(p, id, 60)) {
                    consumeOne(p, is);
                    Ravager rav = (Ravager) p.getWorld().spawnEntity(p.getLocation(), EntityType.RAVAGER);
                    rav.setCustomName(MirTimeItems.color("&3&lЗверь Бездны (" + p.getName() + ")"));
                    rav.setCustomNameVisible(true);
                    Bukkit.getScheduler().runTaskLater(plugin, () -> { if (rav.isValid()) rav.remove(); }, 600L);
                }
            }
            case "loot_flare" -> { if (checkCooldown(p, id, 60)) { consumeOne(p, is); runAirdropFlare(p, p.getLocation().clone()); } }
            case "totem" -> { if (checkCooldown(p, id, 60)) { consumeOne(p, is); runTimedBoss(p.getLocation().clone()); } }
            case "meteor_staff" -> {
                if (checkCooldown(p, id, 25)) {
                    Block target = p.getTargetBlockExact(50);
                    Location hit = target != null ? target.getLocation().add(0.5, 1, 0.5) : p.getLocation().add(p.getLocation().getDirection().multiply(25));
                    LargeFireball fb = p.getWorld().spawn(hit.clone().add(0, 22, 0), LargeFireball.class);
                    fb.setDirection(new Vector(0, -1, 0)); fb.setVelocity(new Vector(0, -1.8, 0)); fb.setYield(3.5f); fb.setIsIncendiary(false); fb.setShooter(p);
                }
            }
            case "black_hole" -> {
                if (checkCooldown(p, id, 35)) {
                    consumeOne(p, is);
                    Location center = p.getLocation().add(p.getLocation().getDirection().multiply(4));
                    new BukkitRunnable() {
                        int ticks = 0;
                        @Override public void run() {
                            ticks += 5;
                            center.getWorld().spawnParticle(Particle.REVERSE_PORTAL, center, 80, 2.5, 1.5, 2.5, 0.2);
                            for (Entity ent : center.getWorld().getNearbyEntities(center, 9, 9, 9)) {
                                if (ent instanceof LivingEntity le && !ent.equals(p)) { le.setVelocity(center.toVector().subtract(le.getLocation().toVector()).normalize().multiply(0.65)); le.damage(2.5, p); }
                            }
                            if (ticks >= 100) cancel();
                        }
                    }.runTaskTimer(plugin, 0L, 5L);
                }
            }
            case "shadow_cloak" -> { if (checkCooldown(p, id, 30)) { consumeOne(p, is); p.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 160, 0)); p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 160, 2)); } }
            case "vortex_hook" -> {
                if (checkCooldown(p, id, 15)) {
                    for (Entity ent : p.getNearbyEntities(25, 25, 25)) {
                        if (ent instanceof LivingEntity le && !ent.equals(p) && p.hasLineOfSight(le)) {
                            if (le.getEyeLocation().toVector().subtract(p.getEyeLocation().toVector()).normalize().dot(p.getLocation().getDirection()) > 0.92) {
                                le.setVelocity(p.getLocation().toVector().subtract(le.getLocation().toVector()).normalize().multiply(2.1).setY(0.45));
                                break;
                            }
                        }
                    }
                }
            }
            case "nuke_tnt" -> {
                if (checkCooldown(p, id, 45)) {
                    consumeOne(p, is);
                    Location loc = p.getLocation().getBlock().getLocation().add(0.5, 0, 0.5);
                    TNTPrimed tnt = loc.getWorld().spawn(loc, TNTPrimed.class);
                    tnt.setFuseTicks(60);
                    Bukkit.getScheduler().runTaskLater(plugin, () -> {
                        loc.getWorld().spawnParticle(Particle.EXPLOSION_EMITTER, loc, 6);
                        for (int x = -3; x <= 3; x++) for (int y = -3; y <= 3; y++) for (int z = -3; z <= 3; z++) {
                            Block b = loc.clone().add(x, y, z).getBlock();
                            if (b.getType() != Material.BEDROCK && b.getType() != Material.END_PORTAL_FRAME && !b.getType().isAir() && !plugin.isBlocked(b.getLocation())) b.setType(Material.AIR);
                        }
                    }, 60L);
                }
            }
            case "lava_prison" -> {
                if (checkCooldown(p, id, 35)) {
                    LivingEntity target = null;
                    for (Entity ent : p.getNearbyEntities(12, 12, 12)) { if (ent instanceof LivingEntity le && !ent.equals(p) && !(ent instanceof ArmorStand)) { target = le; break; } }
                    Location c = target != null ? target.getLocation().getBlock().getLocation() : p.getLocation().add(p.getLocation().getDirection().multiply(4)).getBlock().getLocation();
                    consumeOne(p, is);
                    List<Block> cage = new ArrayList<>();
                    for (int x = -1; x <= 1; x++) for (int y = -1; y <= 2; y++) for (int z = -1; z <= 1; z++) {
                        if (Math.abs(x) == 1 || Math.abs(z) == 1 || y == -1 || y == 2) {
                            Block b = c.clone().add(x, y, z).getBlock();
                            if (b.isReplaceable()) { b.setType(Material.RED_STAINED_GLASS); cage.add(b); }
                        }
                    }
                    Bukkit.getScheduler().runTaskLater(plugin, () -> { for (Block b : cage) b.setType(Material.AIR); }, 200L);
                }
            }
            case "midas_touch" -> {
                if (checkCooldown(p, id, 30)) {
                    consumeOne(p, is);
                    Location c = p.getLocation().getBlock().getLocation();
                    for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
                        Block b = c.clone().add(x, -1, z).getBlock();
                        if (b.getType().isSolid() && b.getType() != Material.BEDROCK) b.setType(Material.GOLD_BLOCK);
                    }
                    for (Entity ent : p.getNearbyEntities(3, 3, 3)) {
                        if (ent instanceof Player t && !t.equals(p)) {
                            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "eco take " + t.getName() + " 5000");
                            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "eco give " + p.getName() + " 5000");
                        }
                    }
                }
            }
            case "dragon_breath_bomb" -> {
                if (checkCooldown(p, id, 25)) {
                    consumeOne(p, is);
                    AreaEffectCloud cloud = p.getWorld().spawn(p.getLocation(), AreaEffectCloud.class);
                    cloud.setParticle(Particle.DRAGON_BREATH); cloud.setRadius(5.5f); cloud.setDuration(160);
                    cloud.addCustomEffect(new PotionEffect(PotionEffectType.POISON, 100, 1), true);
                }
            }
            case "chrono_watch" -> {
                if (checkCooldown(p, id, 30)) {
                    consumeOne(p, is);
                    Location savedLoc = p.getLocation().clone();
                    double savedHp = p.getHealth();
                    Bukkit.getScheduler().runTaskLater(plugin, () -> {
                        if (p.isOnline() && !p.isDead()) {
                            p.teleport(savedLoc);
                            double max = p.getAttribute(Attribute.MAX_HEALTH) != null ? p.getAttribute(Attribute.MAX_HEALTH).getBaseValue() : 20.0;
                            p.setHealth(Math.min(max, Math.max(p.getHealth(), savedHp)));
                        }
                    }, 100L);
                }
            }
            case "xray_compass" -> {
                if (checkCooldown(p, id, 35)) {
                    consumeOne(p, is);
                    for (Entity ent : p.getNearbyEntities(80, 80, 80)) { if (ent instanceof Player t && !t.equals(p)) t.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 300, 0)); }
                }
            }
            case "auto_bridge" -> {
                if (checkCooldown(p, id, 15)) {
                    consumeOne(p, is);
                    Vector dir = p.getLocation().getDirection().setY(0).normalize();
                    Location start = p.getLocation().getBlock().getLocation().add(0, -1, 0);
                    List<Block> bridge = new ArrayList<>();
                    for (int i = 1; i <= 20; i++) {
                        Location step = start.clone().add(dir.clone().multiply(i));
                        for (int w = -1; w <= 1; w++) {
                            Block b = step.clone().add(-dir.getZ() * w, 0, dir.getX() * w).getBlock();
                            if (b.isReplaceable()) { b.setType(w == 0 ? Material.CRYING_OBSIDIAN : Material.OBSIDIAN); bridge.add(b); }
                        }
                    }
                    Bukkit.getScheduler().runTaskLater(plugin, () -> { for (Block b : bridge) b.setType(Material.AIR); }, 300L);
                }
            }
        }
    }
    private void handleRuneUse(Player p, ItemStack is, String id) {
        if (!checkCooldown(p, id, 25)) return;
        consumeOne(p, is);
        p.getWorld().playSound(p.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE, 1.3f, 1.3f);
        p.getWorld().spawnParticle(Particle.ENCHANT, p.getLocation().add(0, 1, 0), 60, 0.6, 0.8, 0.6, 0.2);

        switch (id) {
            case "rune_heal_1" -> p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 200, 1));
            case "rune_heal_2" -> { p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 160, 2)); p.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 300, 1)); }
            case "rune_strength_1" -> p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 240, 1));
            case "rune_strength_2" -> { p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 180, 2)); p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 180, 1)); }
            case "rune_speed_1" -> p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 300, 2));
            case "rune_speed_2" -> { p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 240, 3)); p.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 240, 2)); }
            case "rune_shield_1" -> p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 240, 1));
            case "rune_shield_2" -> { p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 180, 2)); p.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 300, 0)); }
            case "rune_dash" -> p.setVelocity(p.getLocation().getDirection().multiply(2.1).setY(0.55));
            case "rune_leap" -> { p.setVelocity(new Vector(0, 1.85, 0)); p.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 120, 0)); }
            case "rune_thunder" -> { for (Entity ent : p.getNearbyEntities(7, 7, 7)) { if (ent instanceof LivingEntity le && !ent.equals(p)) { le.getWorld().strikeLightningEffect(le.getLocation()); le.damage(6.0, p); } } }
            case "rune_frost" -> { for (Entity ent : p.getNearbyEntities(7, 7, 7)) { if (ent instanceof LivingEntity le && !ent.equals(p)) { le.setFreezeTicks(140); le.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 100, 3)); } } }
            case "rune_poison" -> { for (Entity ent : p.getNearbyEntities(7, 7, 7)) { if (ent instanceof LivingEntity le && !ent.equals(p)) le.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 120, 1)); } }
            case "rune_wither" -> { for (Entity ent : p.getNearbyEntities(7, 7, 7)) { if (ent instanceof LivingEntity le && !ent.equals(p)) le.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 100, 1)); } }
            case "rune_blind" -> { for (Entity ent : p.getNearbyEntities(8, 8, 8)) { if (ent instanceof LivingEntity le && !ent.equals(p)) le.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 100, 0)); } }
            case "rune_levitate" -> { for (Entity ent : p.getNearbyEntities(7, 7, 7)) { if (ent instanceof LivingEntity le && !ent.equals(p)) le.addPotionEffect(new PotionEffect(PotionEffectType.LEVITATION, 60, 1)); } }
            case "rune_invis" -> p.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 240, 0));
            case "rune_miner" -> p.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 600, 2));
            case "rune_diver" -> { p.addPotionEffect(new PotionEffect(PotionEffectType.WATER_BREATHING, 600, 0)); p.addPotionEffect(new PotionEffect(PotionEffectType.DOLPHINS_GRACE, 600, 1)); }
            case "rune_feed" -> { p.setFoodLevel(20); p.setSaturation(20f); }
            case "rune_cleanse" -> { p.getActivePotionEffects().forEach(ef -> p.removePotionEffect(ef.getType())); p.setFireTicks(0); }
            case "rune_push" -> { for (Entity ent : p.getNearbyEntities(8, 8, 8)) { if (ent instanceof LivingEntity le && !ent.equals(p)) le.setVelocity(le.getLocation().toVector().subtract(p.getLocation().toVector()).normalize().multiply(2.0).setY(0.7)); } }
            case "rune_pull" -> { for (Entity ent : p.getNearbyEntities(10, 10, 10)) { if (ent instanceof LivingEntity le && !ent.equals(p)) le.setVelocity(p.getLocation().toVector().subtract(le.getLocation().toVector()).normalize().multiply(1.5).setY(0.4)); } }
            case "rune_berserk" -> { p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 200, 2)); p.addPotionEffect(new PotionEffect(PotionEffectType.HUNGER, 200, 1)); }
            case "rune_phoenix" -> { p.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 400, 0)); p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 200, 1)); }
            case "rune_vampire" -> {
                double steal = 0;
                for (Entity ent : p.getNearbyEntities(6, 6, 6)) { if (ent instanceof LivingEntity le && !ent.equals(p)) { le.damage(4.0, p); steal += 2.0; } }
                double max = p.getAttribute(Attribute.MAX_HEALTH) != null ? p.getAttribute(Attribute.MAX_HEALTH).getBaseValue() : 20.0;
                p.setHealth(Math.min(max, p.getHealth() + steal));
            }
            case "rune_radar" -> { for (Entity ent : p.getNearbyEntities(50, 50, 50)) { if (ent instanceof Player t && !t.equals(p)) t.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 200, 0)); } }
            case "rune_wall" -> buildStylishTrap(p, 2, 10, false);
            case "rune_exp" -> p.giveExp(150);
            case "rune_mirtime" -> {
                p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 200, 1));
                p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 200, 1));
                p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 200, 1));
                p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 200, 0));
            }
        }
        p.sendMessage(MirTimeItems.color(plugin.getPrefix() + "&#00E5FF&lРуна активирована!"));
    }

    private void consumeOne(Player p, ItemStack is) { is.setAmount(is.getAmount() - 1); p.updateInventory(); }

    private void triggerPoseidonLightning(Player attacker, Location center) {
        if (!checkCooldown(attacker, "lightning_trident", 8)) return;
        center.getWorld().playSound(center, Sound.ITEM_TRIDENT_THUNDER, 1.5f, 1.0f);
        int hits = 0;
        for (Entity ent : center.getWorld().getNearbyEntities(center, 8, 8, 8)) {
            if (ent instanceof LivingEntity le && !ent.equals(attacker) && !(ent instanceof ArmorStand)) {
                le.getWorld().strikeLightningEffect(le.getLocation());
                le.damage(7.0, attacker);
                le.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 80, 2));
                if (++hits >= 5) break;
            }
        }
    }
    @EventHandler public void onTridentThrowHit(ProjectileHitEvent e) { if (e.getEntity() instanceof Trident t && t.getShooter() instanceof Player p && "lightning_trident".equals(getItemId(t.getItemStack()))) triggerPoseidonLightning(p, t.getLocation()); }

    @EventHandler
    public void onHit(EntityDamageByEntityEvent e) {
        if (!(e.getDamager() instanceof Player attacker) || !(e.getEntity() instanceof LivingEntity victim)) return;
        String id = getItemId(attacker.getInventory().getItemInMainHand());
        if (id == null) return;
        if (id.equals("vampire_blade")) {
            double max = attacker.getAttribute(Attribute.MAX_HEALTH) != null ? attacker.getAttribute(Attribute.MAX_HEALTH).getBaseValue() : 20.0;
            attacker.setHealth(Math.min(max, attacker.getHealth() + e.getFinalDamage() * 0.30));
        } else if (id.equals("thor_axe") && checkCooldown(attacker, "thor_axe", 10)) {
            victim.getWorld().strikeLightningEffect(victim.getLocation()); victim.damage(7.0);
        } else if (id.equals("soul_reaper")) {
            victim.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 80, 1));
            victim.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 80, 0));
        } else if (id.equals("lightning_trident")) triggerPoseidonLightning(attacker, victim.getLocation());
        else if (id.equals("berserk_axe") && attacker.getHealth() <= 8.0) e.setDamage(e.getDamage() * 2.1);
    }

    @EventHandler
    public void onPhoenixSave(EntityDamageEvent e) {
        if (!(e.getEntity() instanceof Player p)) return;
        if (e.getCause() == EntityDamageEvent.DamageCause.FALL && "hermes_boots".equals(getItemId(p.getInventory().getBoots()))) { e.setCancelled(true); return; }
        if (p.getHealth() - e.getFinalDamage() <= 0.5 && !plugin.isBlocked(p.getLocation())) {
            for (ItemStack item : p.getInventory().getContents()) {
                if ("phoenix_totem".equals(getItemId(item))) {
                    e.setCancelled(true); item.setAmount(item.getAmount() - 1); p.setHealth(14.0);
                    p.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 200, 0));
                    p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 120, 2));
                    p.setVelocity(new Vector(0, 1.35, 0));
                    p.getWorld().playSound(p.getLocation(), Sound.ITEM_TOTEM_USE, 1.4f, 0.8f);
                    break;
                }
            }
        }
    }

    @EventHandler public void onShoot(EntityShootBowEvent e) { if (e.getEntity() instanceof Player p && "snipe_bow".equals(getItemId(e.getBow()))) { e.getProjectile().setGravity(false); e.getProjectile().setVelocity(e.getProjectile().getVelocity().multiply(1.4)); } }
    @EventHandler public void onElytraBoost(PlayerToggleSneakEvent e) { Player p = e.getPlayer(); if (e.isSneaking() && p.isGliding() && "dragon_elytra".equals(getItemId(p.getInventory().getChestplate())) && checkCooldown(p, "dragon_elytra", 5)) p.setVelocity(p.getLocation().getDirection().multiply(1.75)); }

    @EventHandler
    public void onBreak(BlockBreakEvent e) {
        Player p = e.getPlayer();
        if (drillLock.contains(p.getUniqueId())) return;
        String id = getItemId(p.getInventory().getItemInMainHand());
        if (id == null) return;
        Block b = e.getBlock();
        if (id.equals("drill_pickaxe")) {
            drillLock.add(p.getUniqueId());
            for (int x = -1; x <= 1; x++) for (int y = -1; y <= 1; y++) for (int z = -1; z <= 1; z++) {
                Block rel = b.getRelative(x, y, z);
                if (rel.getType() != Material.BEDROCK && rel.getType() != Material.OBSIDIAN && !rel.getType().isAir()) rel.breakNaturally(p.getInventory().getItemInMainHand());
            }
            drillLock.remove(p.getUniqueId());
        } else if (id.equals("magnet_pickaxe")) {
            e.setDropItems(false);
            for (ItemStack drop : b.getDrops(p.getInventory().getItemInMainHand())) {
                if (drop.getType() == Material.RAW_IRON) drop.setType(Material.IRON_INGOT);
                if (drop.getType() == Material.RAW_GOLD) drop.setType(Material.GOLD_INGOT);
                p.getInventory().addItem(drop);
            }
        } else if (id.equals("spawner_silk") && b.getType() == Material.SPAWNER) {
            e.setDropItems(false);
            ItemStack spawnerItem = new ItemStack(Material.SPAWNER);
            if (b.getState() instanceof CreatureSpawner cs && spawnerItem.getItemMeta() instanceof BlockStateMeta bsm) {
                CreatureSpawner itemCs = (CreatureSpawner) bsm.getBlockState();
                itemCs.setSpawnedType(cs.getSpawnedType()); bsm.setBlockState(itemCs); spawnerItem.setItemMeta(bsm);
            }
            b.getWorld().dropItemNaturally(b.getLocation(), spawnerItem);
            p.getInventory().getItemInMainHand().setAmount(0);
        } else if (id.equals("farmer_hoe")) {
            for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
                Block rel = b.getRelative(x, 0, z);
                if (rel.getType() == Material.WHEAT || rel.getType() == Material.CARROTS || rel.getType() == Material.POTATOES || rel.getType() == Material.BEETROOTS) rel.breakNaturally(p.getInventory().getItemInMainHand());
            }
        }
    }

    @EventHandler
    public void onDeath(EntityDeathEvent e) {
        if (summonedBosses.remove(e.getEntity().getUniqueId()) && e.getEntity().getKiller() != null) {
            Player k = e.getEntity().getKiller();
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "eco give " + k.getName() + " 2500");
        }
        Player killer = e.getEntity().getKiller();
        if (killer == null) return;
        if ("midas_sword".equals(getItemId(killer.getInventory().getItemInMainHand()))) Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "eco give " + killer.getName() + " 1000");
        if ("talisman_wealth".equals(getItemId(killer.getInventory().getItemInOffHand()))) { e.setDroppedExp(e.getDroppedExp() * 2); Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "eco give " + killer.getName() + " 250"); }
    }

    private void buildStylishTrap(Player p, int r, int sec, boolean neon) {
        Location c = p.getLocation().getBlock().getLocation();
        p.teleport(c.clone().add(0.5, 0, 0.5));
        List<Block> placed = new ArrayList<>();
        for (int x = -r; x <= r; x++) for (int y = -1; y <= r + 1; y++) for (int z = -r; z <= r; z++) {
            if (Math.abs(x) != r && Math.abs(z) != r && y != -1 && y != r + 1) continue;
            Block b = c.clone().add(x, y, z).getBlock();
            if (!b.isReplaceable()) continue;
            b.setType(neon ? Material.CRYING_OBSIDIAN : Material.OBSIDIAN);
            placed.add(b);
        }
        Bukkit.getScheduler().runTaskLater(plugin, () -> { for (Block b : placed) b.setType(Material.AIR); }, sec * 20L);
    }

    private void runCataclysm(Player p) {
        Location c = p.getLocation();
        for (Entity ent : c.getWorld().getNearbyEntities(c, 10, 10, 10)) { if (ent instanceof LivingEntity && !ent.equals(p)) ent.setVelocity(c.toVector().subtract(ent.getLocation().toVector()).normalize().multiply(1.75).setY(0.4)); }
        Bukkit.getScheduler().runTaskLater(plugin, () -> c.getWorld().createExplosion(c, 6.0f, false, false, p), 30L);
    }

    private void runAirdropFlare(Player p, Location loc) {
        BossBar bar = Bukkit.createBossBar(MirTimeItems.color("&#FFD700&l🎆 АИРДРОП ЧЕРЕЗ: &#00FF6610 сек."), BarColor.YELLOW, BarStyle.SEGMENTED_10);
        for (Player pl : loc.getWorld().getPlayers()) if (pl.getLocation().distanceSquared(loc) <= 3600) bar.addPlayer(pl);
        new BukkitRunnable() {
            int secLeft = 10;
            @Override public void run() {
                bar.setProgress(Math.max(0.0, secLeft / 10.0));
                if (secLeft <= 0) {
                    cancel(); bar.removeAll();
                    Location dropLoc = loc.clone().add(0.5, 1.5, 0.5);
                    loc.getWorld().dropItemNaturally(dropLoc, new ItemStack(Material.DIAMOND, 16));
                    loc.getWorld().dropItemNaturally(dropLoc, new ItemStack(Material.GOLDEN_APPLE, 8));
                    loc.getWorld().dropItemNaturally(dropLoc, new ItemStack(Material.NETHERITE_SCRAP, 2));
                }
                secLeft--;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    private void runTimedBoss(Location loc) {
        Ravager boss = (Ravager) loc.getWorld().spawnEntity(loc.clone().add(0, 1, 0), EntityType.RAVAGER);
        boss.setCustomName(MirTimeItems.color("&#0055ff&l☠ ПОРОЖДЕНИЕ БЕЗДНЫ"));
        boss.setCustomNameVisible(true);
        summonedBosses.add(boss.getUniqueId());
        Bukkit.getScheduler().runTaskLater(plugin, () -> { if (boss.isValid()) { summonedBosses.remove(boss.getUniqueId()); boss.remove(); } }, 1200L);
    }

    @EventHandler public void onBossBlock(EntityChangeBlockEvent e) { if (summonedBosses.contains(e.getEntity().getUniqueId())) e.setCancelled(true); }
    @EventHandler public void onBossExp(EntityExplodeEvent e) { if (summonedBosses.contains(e.getEntity().getUniqueId())) e.blockList().clear(); }
}
