package Life;

import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.World;

import java.util.*;

public abstract class Animals implements Actor {

    Random r = new Random();
    private int age;
    private int energy;
    private Burrow homeBurrow;
    private boolean hasCordyceps;

    /** Inficerer dyret, så det efterlader et ådsel med svamp, når det dør. */
    public void infectWithCordyceps() {
        hasCordyceps = true;
    }

    /** Angiver, om dyret er inficeret med cordyceps. */
    public boolean hasCordyceps() {
        return hasCordyceps;
    }

    Animals(int age, int energy, Burrow homeBurrow) {
        this.age = age;
        this.energy = energy;
        this.homeBurrow = homeBurrow;
    }

    @Override
    public void act(World w) {
        wakeUp(w);
        if (!w.contains(this) || !w.isOnTile(this)) {
            return;
        }
        age();
        walk(w);
        die(w);
    }

    public void wakeUp(World w) {
        if (!w.isOnTile(this)) {
            if (w.isNight()) {
                return;
            }

            if(!hasHomeBurrow(w)) {
                w.delete(this);
                return;
            }

            Location entrance = w.getLocation(homeBurrow);
            Set<Location> exits = w.getEmptySurroundingTiles(entrance);

            if (!exits.isEmpty()) {
                w.setTile(exits.iterator().next(), this);
            }
        }
    }



    public void age() {
        age++;
    }


    public void walk(World w) {
        Set<Location> neighbours = w.getEmptySurroundingTiles(w.getLocation(this));
        List<Location> list = new ArrayList<>(neighbours);
        if (!list.isEmpty()) {
            Location l = list.get(r.nextInt(list.size()));
            w.move(this, l);
        }
        energy--;
    }

    final void kill(World w) {
        energy = 0;
        die(w);
    }

// An animal dies when it doesnt have any energy left. When an animal dies it becomes a carcass.
    public void die(World w) {
        if (energy > 0) {
            return;
        }

        Location location = w.getLocation(this);
        boolean bigCarcass = !(this instanceof Rabbit);
        w.delete(this);

        Object ground = w.getNonBlocking(location);

        if(ground instanceof Burrow) {
            for(Location nearby : w.getSurroundingTiles(location)) {
                if(!w.containsNonBlocking(nearby)) {
                    w.setTile(nearby, new Carcass(bigCarcass, hasCordyceps));
                    return;
                }
            }
            return;
        }
        if(ground != null) {
            w.delete(ground);
        }
        w.setTile(location, new Carcass(bigCarcass, hasCordyceps));
    }


    protected void gainEnergy(int amount) {
        energy += amount;
    }

    protected Burrow getHomeBurrow() {
        return homeBurrow;
    }

    protected int getAge() {
        return age;
    }

    protected void setHomeBurrow(Burrow burrow) {
        homeBurrow = burrow;
    }

    protected boolean hasHomeBurrow(World w) {
        return homeBurrow != null && w.contains(homeBurrow) && w.isOnTile(homeBurrow);
    }

    /** This method calculates hom many steps there are from one tile to another
     *
     * @param a This is the starting location
     * @param b this is the target location
     * @return it returns the distance in steps
     */
    public int tileDistance(Location a, Location b) {
        return Math.max(
                Math.abs(a.getX() - b.getX()),
                Math.abs(a.getY() - b.getY())
        );
    }
}
