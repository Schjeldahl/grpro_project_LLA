package Life;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;

import java.awt.*;
import java.util.*;


public class Fungi implements Actor, NonBlocking, DynamicDisplayInformationProvider {

    private final boolean isABigAnimal;
    private int age = 0;

    public Fungi (boolean isABigAnimal) {
        this.isABigAnimal = isABigAnimal;
    }

    @Override
    public void act(World w) {
        grow(w);
        age();
        die(w);
    }

    /** Spreder om natten sporer til ådsler inden for to felter.
     * Når et nyt ådsel inficeres, starter svampens levetid forfra.
     *
     * @param w Hvilken verden metoden arbejder i
     */

    public void grow(World w) {
        if (!w.isNight()) {
            return;
        }
        Location currentLocation = w.getLocation(this);
        Set<Location> neighbours = w.getSurroundingTiles(currentLocation, 2);

        for (Location location : neighbours) {
            if (w.getNonBlocking(location) instanceof Carcass carcass && !carcass.hasFungi()) {
                carcass.growFungi();
                age = 0;
            }
        }
    }


    public boolean isABigAnimal() {
        return isABigAnimal;
    }

    /** øger alderen af svampen
     *
      */
    public void age() {
        age++;
    }


    /** Fjerner svampen, når dens levetid udløber, og efterlader græs på feltet.
     *
     * @param w Hvilken verden metoden arbejder i
     */
    public void die(World w) {
    Location currentLocation = w.getLocation(this);

    if (isABigAnimal() && age > 10) {
        w.delete(this);
        w.setTile(currentLocation, new Grass());
    } else if (!isABigAnimal() && age > 6) {
        w.delete(this);
        w.setTile(currentLocation, new Grass());
    }
}


    /** Ændrer billedet(størrelsen) af svampen afhængigt af størrelsen på dyret der er dødt.
     *
     * @return den rigtige display information
     */
    @Override
    public DisplayInformation getInformation() {
        if (isABigAnimal) {
            return new DisplayInformation(Color.orange, "fungi");
        } else {
            return new DisplayInformation(Color.orange, "fungi-small");
        }
    }
}
