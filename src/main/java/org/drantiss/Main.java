package org.drantiss;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

public class Main extends JavaPlugin implements Listener {
    private static final double MAX_RIDE_DISTANCE = 5.0; // 最大可骑乘距离
    private static final double MAX_RAY_TRACE_DISTANCE = 7.0; // 射线检测最大距离
    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("mcRide enabled.");
    }
    public void onDisable() {
        // 插件禁用时的逻辑
        getLogger().info("mcRide disabled.");
    }
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "此命令只能由玩家执行。");
            return true;
        }

        Player rider = (Player) sender;

        if (command.getName().equalsIgnoreCase("ride")) {
            return handleRideCommand(rider);
        } else if (command.getName().equalsIgnoreCase("shakeitoff")) {
            return handleShakeItOffCommand(rider);
        }

        return false;
    }

    /**
     * 处理 /ride 命令（无参数）
     */
    private boolean handleRideCommand(Player rider) {
        // 检查权限
        if (!rider.hasPermission("mcride.ride")) {
            rider.sendMessage(ChatColor.RED + "你没有权限使用此命令。");
            return true;
        }
        // 使用射线追踪在视线方向寻找最近的玩家
        Player target = findPlayerInSight(rider);

        if (target == null) {
            rider.sendMessage(ChatColor.RED + "你面前没有可以骑乘的玩家。");
            return true;
        }

        // 防止骑乘自己
        if (target.equals(rider)) {
            rider.sendMessage(ChatColor.RED + "你不能骑乘自己！");
            return true;
        }

        // 检查距离（虽然射线追踪已有距离限制，但双重保险）
        if (rider.getLocation().distance(target.getLocation()) > MAX_RIDE_DISTANCE) {
            rider.sendMessage(ChatColor.RED + "目标太远了，无法骑乘！");
            return true;
        }

        // 执行骑乘
        boolean success = target.addPassenger(rider);
        if (success) {
            rider.sendMessage(ChatColor.GREEN + "你成功骑上了 " + ChatColor.YELLOW + target.getName() + ChatColor.GREEN + "！");
            target.sendMessage(ChatColor.YELLOW + rider.getName() + ChatColor.GREEN + " 骑到了你的背上！使用" + ChatColor.YELLOW + "/shakeitoff" + ChatColor.GREEN + "来甩掉他!");
        } else {
            rider.sendMessage(ChatColor.RED + "骑乘失败");
        }

        return true;
    }

    /**
     * 处理 /shakeitoff 命令
     */
    private boolean handleShakeItOffCommand(Player ridden) {
        // 检查权限
        if (!ridden.hasPermission("mcride.shakeitoff")) {
            ridden.sendMessage(ChatColor.RED + "你没有权限使用此命令。");
            return true;
        }


        Entity passenger = ridden.getPassengers().get(0);
        if (passenger == null) {
            ridden.sendMessage(ChatColor.RED + "没有人骑在你身上");
            return true;
        }

        // 将骑手从身上甩下
        boolean success = ridden.eject();
        if (success) {
            ridden.sendMessage(ChatColor.YELLOW + "你用力一甩，把 " + ChatColor.RED + passenger.getName() + ChatColor.YELLOW + " 扔了下去！");
            passenger.sendMessage(ChatColor.RED + ridden.getName() + ChatColor.YELLOW + " 把你从背上甩了下来！");
        } else {
            ridden.sendMessage(ChatColor.RED + "甩掉失败");
        }

        return true;
    }
    private Player findPlayerInSight(Player viewer) {
        Location eyeLoc = viewer.getEyeLocation();
        Vector direction = eyeLoc.getDirection();

        RayTraceResult result = viewer.getWorld().rayTraceEntities(
                eyeLoc,
                direction,
                MAX_RAY_TRACE_DISTANCE,
                entity -> entity instanceof Player && !entity.getUniqueId().equals(viewer.getUniqueId()) // 排除自己
        );

        // 如果击中的是玩家，则返回该玩家
        if (result != null && result.getHitEntity() instanceof Player) {
            return (Player) result.getHitEntity();
        }

        return null;
    }

}