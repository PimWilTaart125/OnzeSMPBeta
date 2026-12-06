/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Mob
 *  org.bukkit.entity.Player
 *  org.bukkit.entity.Projectile
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.block.Action
 *  org.bukkit.event.block.BlockBreakEvent
 *  org.bukkit.event.block.BlockBurnEvent
 *  org.bukkit.event.block.BlockExplodeEvent
 *  org.bukkit.event.block.BlockFromToEvent
 *  org.bukkit.event.block.BlockGrowEvent
 *  org.bukkit.event.block.BlockIgniteEvent
 *  org.bukkit.event.block.BlockPistonExtendEvent
 *  org.bukkit.event.block.BlockPistonRetractEvent
 *  org.bukkit.event.block.BlockPlaceEvent
 *  org.bukkit.event.block.BlockSpreadEvent
 *  org.bukkit.event.entity.CreatureSpawnEvent
 *  org.bukkit.event.entity.CreatureSpawnEvent$SpawnReason
 *  org.bukkit.event.entity.EntityChangeBlockEvent
 *  org.bukkit.event.entity.EntityDamageByEntityEvent
 *  org.bukkit.event.entity.EntityDamageEvent
 *  org.bukkit.event.entity.EntityExplodeEvent
 *  org.bukkit.event.entity.EntityPickupItemEvent
 *  org.bukkit.event.entity.ProjectileLaunchEvent
 *  org.bukkit.event.hanging.HangingBreakByEntityEvent
 *  org.bukkit.event.player.PlayerBucketEmptyEvent
 *  org.bukkit.event.player.PlayerBucketFillEvent
 *  org.bukkit.event.player.PlayerDropItemEvent
 *  org.bukkit.event.player.PlayerInteractEntityEvent
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.event.player.PlayerMoveEvent
 */
package onzesmp.plugin.listeners;

import onzesmp.plugin.managers.SpawnProtectManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockBurnEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.block.BlockGrowEvent;
import org.bukkit.event.block.BlockIgniteEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.BlockSpreadEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;

public final class SpawnProtectListener
implements Listener {
    private final SpawnProtectManager protect;

    public SpawnProtectListener(SpawnProtectManager spawnProtectManager) {
        this.protect = spawnProtectManager;
    }

    private void denied(Player player) {
        MessageUtil.send((CommandSender)player, MessageUtil.error("Dit is beschermd door OnzeSMP SpawnProtect."));
    }

    private boolean protectedFor(Player player, Location location, String string) {
        return this.protect.isInside(location) && !this.protect.hasBypass(player) && !this.protect.allowed(string);
    }

    @EventHandler
    public void onBreak(BlockBreakEvent blockBreakEvent) {
        Player player = blockBreakEvent.getPlayer();
        if (this.protect.isSetupTool(player)) {
            blockBreakEvent.setCancelled(true);
            this.protect.captureBrokenBlock(player, blockBreakEvent.getBlock().getLocation());
            return;
        }
        if (this.protectedFor(player, blockBreakEvent.getBlock().getLocation(), "block-break")) {
            blockBreakEvent.setCancelled(true);
            this.denied(player);
        }
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent blockPlaceEvent) {
        if (!this.protect.isInside(blockPlaceEvent.getBlock().getLocation()) || this.protect.hasBypass(blockPlaceEvent.getPlayer())) {
            return;
        }
        if (blockPlaceEvent.getBlock().getType() == Material.TNT && !this.protect.allowed("tnt") || !this.protect.allowed("block-place")) {
            blockPlaceEvent.setCancelled(true);
            this.denied(blockPlaceEvent.getPlayer());
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent playerInteractEvent) {
        boolean bl;
        Player player = playerInteractEvent.getPlayer();
        Block block = playerInteractEvent.getClickedBlock();
        if (block == null) {
            return;
        }
        if (!this.protect.isInside(block.getLocation()) || this.protect.hasBypass(player)) {
            return;
        }
        if (playerInteractEvent.getAction() == Action.PHYSICAL && block.getType() == Material.FARMLAND && !this.protect.allowed("crop-trample")) {
            playerInteractEvent.setCancelled(true);
            return;
        }
        Material material = block.getType();
        String string = material.name();
        boolean bl2 = string.contains("CHEST") || string.equals("BARREL") || string.endsWith("SHULKER_BOX");
        boolean bl3 = string.endsWith("_DOOR") && !string.endsWith("_TRAPDOOR");
        boolean bl4 = string.endsWith("_TRAPDOOR");
        boolean bl5 = bl = !this.protect.allowed("interact") || bl2 && !this.protect.allowed("chests") || bl3 && !this.protect.allowed("doors") || bl4 && !this.protect.allowed("trapdoors");
        if (bl) {
            playerInteractEvent.setCancelled(true);
            this.denied(player);
        }
    }

    @EventHandler
    public void onInteractEntity(PlayerInteractEntityEvent playerInteractEntityEvent) {
        boolean bl;
        if (!this.protect.isInside(playerInteractEntityEvent.getRightClicked().getLocation()) || this.protect.hasBypass(playerInteractEntityEvent.getPlayer())) {
            return;
        }
        String string = playerInteractEntityEvent.getRightClicked().getType().name();
        boolean bl2 = string.equals("ARMOR_STAND");
        boolean bl3 = bl = string.equals("ITEM_FRAME") || string.equals("GLOW_ITEM_FRAME") || string.equals("PAINTING");
        if (!this.protect.allowed("entity-interact") || bl2 && !this.protect.allowed("armor-stands") || bl && !this.protect.allowed("item-frames")) {
            playerInteractEntityEvent.setCancelled(true);
            this.denied(playerInteractEntityEvent.getPlayer());
        }
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent playerDropItemEvent) {
        if (this.protectedFor(playerDropItemEvent.getPlayer(), playerDropItemEvent.getPlayer().getLocation(), "item-drop")) {
            playerDropItemEvent.setCancelled(true);
            this.denied(playerDropItemEvent.getPlayer());
        }
    }

    @EventHandler
    public void onPickup(EntityPickupItemEvent entityPickupItemEvent) {
        LivingEntity livingEntity = entityPickupItemEvent.getEntity();
        if (!(livingEntity instanceof Player)) {
            return;
        }
        Player player = (Player)livingEntity;
        if (this.protectedFor(player, entityPickupItemEvent.getItem().getLocation(), "item-pickup")) {
            entityPickupItemEvent.setCancelled(true);
            this.denied(player);
        }
    }

    @EventHandler
    public void onBucketEmpty(PlayerBucketEmptyEvent playerBucketEmptyEvent) {
        if (this.protectedFor(playerBucketEmptyEvent.getPlayer(), playerBucketEmptyEvent.getBlock().getLocation(), "buckets")) {
            playerBucketEmptyEvent.setCancelled(true);
            this.denied(playerBucketEmptyEvent.getPlayer());
        }
    }

    @EventHandler
    public void onBucketFill(PlayerBucketFillEvent playerBucketFillEvent) {
        if (this.protectedFor(playerBucketFillEvent.getPlayer(), playerBucketFillEvent.getBlock().getLocation(), "buckets")) {
            playerBucketFillEvent.setCancelled(true);
            this.denied(playerBucketFillEvent.getPlayer());
        }
    }

    @EventHandler
    public void onProjectile(ProjectileLaunchEvent projectileLaunchEvent) {
        Projectile projectile = projectileLaunchEvent.getEntity();
        if (!(projectile instanceof Projectile)) {
            return;
        }
        Projectile projectile2 = projectile;
        ProjectileSource projectileSource = projectile2.getShooter();
        if (!(projectileSource instanceof Player)) {
            return;
        }
        Player player = (Player)projectileSource;
        if (!this.protect.isInside(player.getLocation()) || this.protect.hasBypass(player)) {
            return;
        }
        boolean bl = projectile2.getType().name().equals("ENDER_PEARL");
        if (!this.protect.allowed("projectiles") || bl && !this.protect.allowed("ender-pearls")) {
            projectileLaunchEvent.setCancelled(true);
            this.denied(player);
        }
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent entityDamageByEntityEvent) {
        Player player;
        Entity entity = entityDamageByEntityEvent.getEntity();
        if (entity instanceof Player && this.protect.isInside((player = (Player)entity).getLocation()) && !this.protect.hasBypass(player)) {
            Entity entity2 = entityDamageByEntityEvent.getDamager();
            if (entity2 instanceof Player) {
                entity = (Player)entity2;
                if (!(this.protect.hasBypass((Player)entity) || this.protect.allowed("pvp") && this.protect.allowed("player-damage"))) {
                    entityDamageByEntityEvent.setCancelled(true);
                }
            } else if (!this.protect.allowed("mob-damage") || !this.protect.allowed("player-damage")) {
                entityDamageByEntityEvent.setCancelled(true);
            }
            return;
        }
        entity = entityDamageByEntityEvent.getDamager();
        if (entity instanceof Player) {
            player = (Player)entity;
            if (this.protect.isInside(entityDamageByEntityEvent.getEntity().getLocation()) && !this.protect.hasBypass(player) && !this.protect.allowed("mob-damage") && entityDamageByEntityEvent.getEntity() instanceof Mob) {
                entityDamageByEntityEvent.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onGeneralDamage(EntityDamageEvent entityDamageEvent) {
        Player player;
        if (entityDamageEvent instanceof EntityDamageByEntityEvent) {
            return;
        }
        Entity entity = entityDamageEvent.getEntity();
        if (entity instanceof Player && this.protectedFor(player = (Player)entity, player.getLocation(), "player-damage")) {
            entityDamageEvent.setCancelled(true);
        }
    }

    @EventHandler
    public void onEntityExplode(EntityExplodeEvent entityExplodeEvent) {
        if (!this.protect.allowed("explosions")) {
            entityExplodeEvent.blockList().removeIf(block -> this.protect.isInside(block.getLocation()));
        }
        if (this.protect.isInside(entityExplodeEvent.getLocation()) && entityExplodeEvent.getEntityType().name().equals("TNT") && !this.protect.allowed("tnt")) {
            entityExplodeEvent.setCancelled(true);
        }
    }

    @EventHandler
    public void onBlockExplode(BlockExplodeEvent blockExplodeEvent) {
        if (!this.protect.allowed("explosions")) {
            blockExplodeEvent.blockList().removeIf(block -> this.protect.isInside(block.getLocation()));
        }
    }

    @EventHandler
    public void onIgnite(BlockIgniteEvent blockIgniteEvent) {
        if (this.protect.isInside(blockIgniteEvent.getBlock().getLocation()) && !this.protect.allowed("fire")) {
            blockIgniteEvent.setCancelled(true);
        }
    }

    @EventHandler
    public void onBurn(BlockBurnEvent blockBurnEvent) {
        if (this.protect.isInside(blockBurnEvent.getBlock().getLocation()) && !this.protect.allowed("fire")) {
            blockBurnEvent.setCancelled(true);
        }
    }

    @EventHandler
    public void onSpawn(CreatureSpawnEvent creatureSpawnEvent) {
        if (creatureSpawnEvent.getSpawnReason() == CreatureSpawnEvent.SpawnReason.CUSTOM) {
            return;
        }
        if (this.protect.isInside(creatureSpawnEvent.getLocation()) && !this.protect.allowed("mob-spawning")) {
            creatureSpawnEvent.setCancelled(true);
        }
    }

    @EventHandler
    public void onMobChangeBlock(EntityChangeBlockEvent entityChangeBlockEvent) {
        if (this.protect.isInside(entityChangeBlockEvent.getBlock().getLocation()) && !this.protect.allowed("mob-griefing") && !(entityChangeBlockEvent.getEntity() instanceof Player)) {
            entityChangeBlockEvent.setCancelled(true);
        }
    }

    @EventHandler
    public void onHangingBreak(HangingBreakByEntityEvent hangingBreakByEntityEvent) {
        Player player;
        if (!this.protect.isInside(hangingBreakByEntityEvent.getEntity().getLocation()) || this.protect.allowed("item-frames")) {
            return;
        }
        Entity entity = hangingBreakByEntityEvent.getRemover();
        if (entity instanceof Player && this.protect.hasBypass(player = (Player)entity)) {
            return;
        }
        hangingBreakByEntityEvent.setCancelled(true);
    }

    @EventHandler
    public void onPistonExtend(BlockPistonExtendEvent blockPistonExtendEvent) {
        if (this.protect.allowed("pistons")) {
            return;
        }
        boolean bl = this.protect.isInside(blockPistonExtendEvent.getBlock().getLocation());
        if (!bl) {
            bl = blockPistonExtendEvent.getBlocks().stream().anyMatch(block -> this.protect.isInside(block.getLocation()));
        }
        if (bl) {
            blockPistonExtendEvent.setCancelled(true);
        }
    }

    @EventHandler
    public void onPistonRetract(BlockPistonRetractEvent blockPistonRetractEvent) {
        if (this.protect.allowed("pistons")) {
            return;
        }
        boolean bl = this.protect.isInside(blockPistonRetractEvent.getBlock().getLocation());
        if (!bl) {
            bl = blockPistonRetractEvent.getBlocks().stream().anyMatch(block -> this.protect.isInside(block.getLocation()));
        }
        if (bl) {
            blockPistonRetractEvent.setCancelled(true);
        }
    }

    @EventHandler
    public void onFluid(BlockFromToEvent blockFromToEvent) {
        if (!this.protect.allowed("fluid-flow") && (this.protect.isInside(blockFromToEvent.getBlock().getLocation()) || this.protect.isInside(blockFromToEvent.getToBlock().getLocation()))) {
            blockFromToEvent.setCancelled(true);
        }
    }

    @EventHandler
    public void onSpread(BlockSpreadEvent blockSpreadEvent) {
        if (this.protect.isInside(blockSpreadEvent.getBlock().getLocation()) && !this.protect.allowed("block-spread")) {
            blockSpreadEvent.setCancelled(true);
        }
    }

    @EventHandler
    public void onGrow(BlockGrowEvent blockGrowEvent) {
        if (this.protect.isInside(blockGrowEvent.getBlock().getLocation()) && !this.protect.allowed("block-growth")) {
            blockGrowEvent.setCancelled(true);
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent playerMoveEvent) {
        if (playerMoveEvent.getTo() == null) {
            return;
        }
        if (playerMoveEvent.getFrom().getBlockX() == playerMoveEvent.getTo().getBlockX() && playerMoveEvent.getFrom().getBlockY() == playerMoveEvent.getTo().getBlockY() && playerMoveEvent.getFrom().getBlockZ() == playerMoveEvent.getTo().getBlockZ()) {
            return;
        }
        this.protect.applyEnvironment(playerMoveEvent.getPlayer(), playerMoveEvent.getTo());
    }
}

