package com.myuuiii.empirewandplus.Wands;

import com.myuuiii.empirewandplus.Abstracts.Spell;
import com.myuuiii.empirewandplus.Abstracts.Wand;
import com.myuuiii.empirewandplus.EmpireWandPlus;
import com.myuuiii.empirewandplus.Extensions;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class WandMethods {

    /**
     * Upper bound for target-block raytracing. CraftBukkit clamps line-of-sight
     * traces to 120 blocks anyway; anything above that risks loading chunks.
     */
    private static final int MAX_TARGET_DISTANCE = 120;

    public static void CycleSpell(Player p, ItemStack wandItem, ItemMeta meta, List<String> spells, Wand wand) {
        List<String> loreItems = new ArrayList<>();

        if (wandItem.getItemMeta().hasLore()) {
            loreItems = wandItem.getItemMeta().getLore();

            assert loreItems != null;
            loreItems.set(0, Extensions.GetNextSpell(spells, wandItem, p));
        } else {
            loreItems.add(spells.get(0));
        }

        meta.setLore(loreItems);
        wandItem.setItemMeta(meta);
        p.sendMessage(wand.getPrefix() + wandItem.getItemMeta().getLore().get(0));
    }

    public static void ExecuteSpellOnLeftClick(PlayerInteractEvent e, Player p, ItemStack wand) {
        if (e.getAction() == Action.LEFT_CLICK_AIR || e.getAction() == Action.LEFT_CLICK_BLOCK) {
            e.setCancelled(true);
            
            // Retrieve the spell that is to be executed
            ItemMeta meta = wand.getItemMeta();
            if (meta == null || !meta.hasLore() || meta.getLore().isEmpty()) return;

            Spell spell = EmpireWandPlus.spellHashMap.get(meta.getLore().get(0));
            if (spell == null) return;

            // Get the target location
            final Location loc = getTargetLocation(p, spell);

            // Execute the spell given the targeted location and player
            spell.Execute(loc, p);
        }
    }

    /**
     * Resolves where a spell should be executed.
     * <p>
     * Spells with a max reach of {@code 0} or less are self-cast and use the player's own location.
     * This must never reach {@code getTargetBlock}, because Bukkit treats a distance of {@code 0}
     * as "no limit": looking at the sky would then raytrace forever on the main thread.
     */
    private static Location getTargetLocation(Player p, Spell spell) {
        int reach = spell.getMaxReach();
        if (reach <= 0) {
            return p.getLocation();
        }
        return p.getTargetBlock(null, Math.min(reach, MAX_TARGET_DISTANCE)).getLocation();
    }
}
