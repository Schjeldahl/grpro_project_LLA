package Life;
import itumulator.world.Location;
import itumulator.world.World;

import java.util.ArrayList;
import java.util.List;

public class Rabbit extends Animals {
    public static final int STARTING_ENERGY = 20;
    private static final int BREEDING_CHANCE_PERCENT = 80;
    private static final int BREEDING_INTERVAL = 2;
    private int nextBreedingAge = BREEDING_INTERVAL;

    public Rabbit() {
        super(0, STARTING_ENERGY, null);
    }

    @Override
    public void act(World w) {
        age();

        if (!w.isOnTile(this)) {
            wakeUp(w);
            return;
        }

        if (w.isNight()) {
            findOrDigHomeBurrow(w);
            goHome(w);

            if (!w.isOnTile(this)) {
                return;
            }
        }

        forage(w);

        if (w.isDay()) {
            findOrDigHomeBurrow(w);
        }

        mate(w);
        die(w);
    }

    /** Spiser på det nuværende felt eller går mod græs på et ledigt nabofelt.
     *
     * @param w Hvilken verden metoden arbejder i
     */
    private void forage(World w) {
        Location position = w.getLocation(this);
        if (w.getNonBlocking(position) instanceof Grass) {
            gainEnergy(-1);
            eatGrass(w);
            return;
        }

        for (Location tile : w.getEmptySurroundingTiles(position)) {
            if (w.getNonBlocking(tile) instanceof Grass) {
                w.move(this, tile);
                gainEnergy(-1);
                eatGrass(w);
                return;
            }
        }
        walk(w);
    }

    /** This makes the rabbit able to eat grass and gives the rabbit energy depending on how
     * old it is
     * @param w This parameter tells the method what world it is working in
     */
    public void eatGrass(World w) {
        if (w.getNonBlocking(w.getLocation(this)) instanceof Grass grass) {
            w.delete(grass);
            if (getAge() <= 3) {
                gainEnergy(4);
            } else if (getAge() <= 6) {
                gainEnergy(3);
            } else {
                gainEnergy(2);
            }
        }
    }

    /** This method makes the rabbit that does not have a home randomly dig one or
     * if it is night it finds a random one and makes that its home
     * it also makes sure the burrow it finds is not a burrow of a different animal
     * @param w This parameter tells the method what world it is working in
     */
    private void findOrDigHomeBurrow(World w) {
        if (hasHomeBurrow(w)) {
            return;
        }

        setHomeBurrow(null);
        if (w.isNight()) {
            List<Burrow> burrows = new ArrayList<>();

            for (var entry : w.getEntities().entrySet()) {
                if (entry.getKey() instanceof Burrow burrow && entry.getValue() != null
                && !burrow.isMadeByBigAnimal()) {
                    burrows.add(burrow);
                }
            }
            if (!burrows.isEmpty()) {
                setHomeBurrow(burrows.get(r.nextInt(burrows.size())));
            }
            return;
        }

        // Dig hole
        Location l = w.getLocation(this);
        Object ground = w.getNonBlocking(l);

        if (ground instanceof Burrow burrow && !burrow.isMadeByBigAnimal()) {
            setHomeBurrow(burrow);
        } else if (ground == null && r.nextInt(10) == 0) {
            Burrow burrow = new Burrow(false); // false bestemmer hullets størrelse
            w.setTile(l, burrow);
            setHomeBurrow(burrow);
        }
    }

    /** This method makes the rabbit go teleport to its home when it is night
     *
     * @param w This parameter tells the method what world it is working in
     */
    private void goHome(World w) {
        if (!hasHomeBurrow(w)) {
            return;
        }

        Location entrance = w.getLocation(getHomeBurrow());
        if (w.getLocation(this).equals(entrance)) {
            w.remove(this);
        } else if (w.isTileEmpty(entrance)) {
            w.move(this, entrance);
            w.remove(this);
        }
    }

    /** To voksne nabokaniner kan få en unge og holder derefter en pause.
     *
     * @param w Dette fortæller hvilken verden metoden arbejder i
     */
    public void mate(World w) {
        if (getAge() < nextBreedingAge) {
            return;
        }
        Location position = w.getLocation(this);
        List<Location> available = new ArrayList<>(
                w.getEmptySurroundingTiles(position));

        if (available.isEmpty()) {
            return;
        }

        for (Location neighbour : w.getSurroundingTiles(position)) {
            if (w.getTile(neighbour) instanceof Rabbit partner && partner.getAge() >= partner.nextBreedingAge) {
                if (r.nextInt(100) < BREEDING_CHANCE_PERCENT) {
                    Location birthTile = available.get(r.nextInt(available.size()));
                    w.setTile(birthTile, new Rabbit());
                    nextBreedingAge = getAge() + BREEDING_INTERVAL;
                    partner.nextBreedingAge = partner.getAge() + BREEDING_INTERVAL;
                }
                return;
            }
        }
    }
}
