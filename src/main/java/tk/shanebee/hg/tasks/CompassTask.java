package tk.shanebee.hg.tasks;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import tk.shanebee.hg.HG;
import tk.shanebee.hg.data.PlayerData;
import tk.shanebee.hg.game.Game;
import tk.shanebee.hg.managers.PlayerManager;

import java.util.UUID;

public class CompassTask implements Runnable {

	private final PlayerManager playerManager;

	public CompassTask(HG plugin) {
		this.playerManager = plugin.getPlayerManager();
		Bukkit.getScheduler().runTaskTimer(plugin, this, 25L, 25L);
	}

	@Override
	public void run() {
		for (Player p : Bukkit.getOnlinePlayers()) {
			// Cheap map lookup first, only then scan the inventory
			PlayerData pd = playerManager.getPlayerData(p.getUniqueId());
			if (pd == null || !p.getInventory().contains(Material.COMPASS)) continue;

			String[] st = getNearestPlayer(p, pd);
			String info = ChatColor.translateAlternateColorCodes('&',
					HG.getPlugin().getLang().compass_nearest_player.replace("<player>", st[0]).replace("<distance>", st[1]));

			for (ItemStack it : p.getInventory()) {
				if (it != null && it.getType() == Material.COMPASS) {
					ItemMeta im = it.getItemMeta();
					if (im == null || info.equals(im.getDisplayName())) continue; // nothing changed
					im.setDisplayName(info);
					it.setItemMeta(im);
				}
			}
		}
	}

	private String[] getNearestPlayer(Player p, PlayerData pd) {
		Game g = pd.getGame();
		int best = 200000;
		Player nearest = null;

		// Read the viewer's position once instead of 3x per candidate (each call clones a Location)
		Location mine = p.getLocation();
		int mx = mine.getBlockX();
		int my = mine.getBlockY();
		int mz = mine.getBlockZ();

		for (UUID u : g.getGamePlayerData().getPlayers()) {
			Player p2 = Bukkit.getPlayer(u);
			if (p2 == null || p2.equals(p) || pd.isOnTeam(u)) continue;

			Location l = p2.getLocation();
			int c = Math.abs((int) (mx - l.getX())) + Math.abs((int) (my - l.getY())) + Math.abs((int) (mz - l.getZ()));
			if (best > c) {
				nearest = p2;
				best = c;
			}
		}
		if (nearest != null) p.setCompassTarget(nearest.getLocation());

		return new String[] {(nearest == null ? "none" : nearest.getName()), String.valueOf(best)};
	}
}
