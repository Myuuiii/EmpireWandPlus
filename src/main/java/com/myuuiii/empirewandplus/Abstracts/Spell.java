package com.myuuiii.empirewandplus.Abstracts;

import com.myuuiii.empirewandplus.Interfaces.ISpell;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.List;

import static com.myuuiii.empirewandplus.Extensions.getNearbyEntities;

public abstract class Spell implements ISpell {

    public void Execute(Location loc, Player p) {
        loc.add(0, 1, 0);

        atExecutingLocation(loc, p);

        final List<Entity> nearbyEntities = getNearbyEntities(getInRangeDistance(), loc);
        for (Entity e : nearbyEntities) {
            forAllNearbyEntities(e, loc, p);
        }
    }

    /**
     * Maximum distance in blocks used to find the targeted block when casting.
     * Return {@code 0} for self-cast spells: they execute at the caster's location
     * and no raytrace is performed.
     */
    public abstract int getMaxReach();

    public abstract double getInRangeDistance();

    public abstract double getDamage();
}
