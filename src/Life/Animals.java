package Life;

import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Random;

public abstract class Animals implements Actor {

    Random r = new Random();
    private int age;
    private int energy;
    private Burrow homeBurrow;

    Animals(int Age, int Energy, Burrow homeBurrow) {
        this.age = Age;
        this.energy = Energy;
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

    /** This method makes the animal wake up and places it on an empty tile next to
     * its home burrow
     * @param w Tells the method what world it's working in
     */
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


    /** This method increases the age of the entity
     *
     */
    public void age() {

        age++;
    }

    /** This method makes the animals able to move around and takes energy away
     *
     * @param w tells the method what world it's working in
     */
    public void walk(World w) {
        Set<Location> neighbours = w.getEmptySurroundingTiles(w.getLocation(this));
        List<Location> list = new ArrayList<>(neighbours);
        if (!list.isEmpty()) {
            Location l = list.get(r.nextInt(list.size()));
            w.move(this, l);
        }
        energy--;
    }

    /** This method deletes the entity when it dies
     *
     * @param w tells the method what world it's working in
     */
    public void die(World w) {
        if (energy <= 0) {
            w.delete(this);
        }
    }

    /** This method just returns the age of the animal that called it
     *
     * @return the age
     */
    protected int getAge() {

        return age;
    }

    /** this method puts energy in the animals energy count
     *
     * @param amount the amount of energy that needs to be added to the energy count
     */
    protected void gainEnergy(int amount) {
        energy += amount;
    }

    /** This method returns the home burrow of the animal that called it
     *
     * @return the home burrow
     */
    protected Burrow getHomeBurrow() {
        return homeBurrow;
    }

    /** This method sets the burrow give as the home burrow for the animal that
     * calls it
     * @param burrow this is the burrow that is going to be set to home burrow
     */
    protected void setHomeBurrow(Burrow burrow) {
        homeBurrow = burrow;
    }

    /** This method returns a true or false value depending on whether the animal
     * has a home burrow
      * @param w This tells the method what world it is working in
     * @return it returns a true or false statement
     */
    protected boolean hasHomeBurrow(World w) {
        return homeBurrow != null && w.contains(homeBurrow) && w.isOnTile(homeBurrow);
    }
}
