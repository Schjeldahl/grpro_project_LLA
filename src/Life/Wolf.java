package Life;
import itumulator.world.World;
import itumulator.world.Location;

import java.util.ArrayList;
import java.util.List;

public class Wolf extends Animals{

    /** Samler de ulve, der deler én hule. Flokken er uafhængig af den ulv, der graver den.
     *
     */
    public static class Pack {
        private Burrow den;
    }

    private static final int HUNT_RADIUS = 5;
    private static final int PACK_RADIUS = 4;
    private final Pack pack;
    private Location previousTile;

    public Wolf() {
        this(new Pack());
    }

    /** Opretter en ulv, der tilhører den angivne flok.
     *
     * @param pack den pack den tilhøre
     */
    public Wolf(Pack pack) {
        super(0, 40, null);
        this.pack = pack;
    }
    @Override
    public void act(World w) {
        age();
        digHole(w);
        Location position = w.getLocation(this);
        if (!fightRival(w)) {
            if (!(w.getNonBlocking(position) instanceof Carcass carcass && carcass.getEnergy() > 0)
                    && !hunt(w) && !seekCarcass(w) && !stayWithPack(w)) {
                walk(w);
            }
            eat(w);
        }
        if (!position.equals(w.getLocation(this))) {
            previousTile = position;
        }
        walk(w);
        age();
        die(w);
    }

    /** Tilknytter ulven flokkens hule. Hvis flokken mangler en hule,
     * graver ulven én, når feltets ikke-blokerende plads er fri.
     * @param w Hvilken verden metoden arbejder i
     */

    public void digHole(World w) {
        if (pack.den != null && w.contains(pack.den) && w.isOnTile(pack.den)) {
            setHomeBurrow(pack.den);
            return;
        }

        Location location = w.getLocation(this);

        if (w.containsNonBlocking(location)) {
            return;
        }


        Burrow burrow = new Burrow(true);
        w.setTile(location, burrow);
        pack.den = burrow;
        setHomeBurrow(burrow);
    }

    /** En metode der giver ulven energy efter hvor gammle de er og hvor meget energy carcasset har
     *
     * @param w Hvilken verden metoden arbejder i
     */
    public void eat(World w) {
        if (w.getNonBlocking(w.getLocation(this)) instanceof Carcass carcass) {

            int maxMeal;


            if (getAge() <= 6) {
                maxMeal = 3;
            } else if (getAge() <= 10) {
                maxMeal = 2;
            } else {
                maxMeal = 1;
            }

            // Ulven kan ikke spise mere energi end ådslet har. Herefter får ulven energi og ådslet mister energi.
            int foodEnergy = Math.min(maxMeal, carcass.getEnergy());

            if (foodEnergy > 0) {
                carcass.eatenCarcass(foodEnergy);
                gainEnergy(foodEnergy);
            }

        }
    }

    /** Opsøger den nærmeste kanin inden for tre felter og dræber den,
     * hvis den står på et nabofelt. Returnerer {@code true} ved bevægelse eller drab.
     *
     * @param w Hvilken verden metoden arbejder i
     * @return false hvis der ikke er prey, true hvis den er ved siden af prey, ellers rykker
     * den tættere på
     */
    public boolean hunt(World w) {
        Location position = w.getLocation(this);
        Location target = null;
        Rabbit prey = null;
        int nearestDistance = Integer.MAX_VALUE;

        for (Location tile : w.getSurroundingTiles(position, HUNT_RADIUS)) {
            if (w.getTile(tile) instanceof Rabbit rabbit) {
                int distance = tileDistance(position, tile);
                if (distance < nearestDistance) {
                    nearestDistance = distance;
                    target = tile;
                    prey = rabbit;
                }
            }
        }

        if (prey == null) {
            return false;
        }
        if (nearestDistance == 1) {
            prey.kill(w);
            return true;
        }

        return moveToward(w, target);
    }

    /** en metode der får ulve til at opsøge ådsler
     *
     * @param w Hvilken verden metoden arbejder i
     * @return target og rykker mod target
     */
    private boolean seekCarcass(World w) {
        Location position = w.getLocation(this);
        Location target = null;
        int nearestDistance = Integer.MAX_VALUE;
        for (Location tile : w.getSurroundingTiles(position, 2)) {
            if (w.getNonBlocking(tile) instanceof Carcass carcass && carcass.getEnergy() > 0) {
                int distance = tileDistance(position, tile);
                if (distance < nearestDistance) {
                    nearestDistance = distance;
                    target = tile;
                }
            }
        }
        return target != null && moveToward(w, target);
    }

    /** en metode der gør at forskellige wolf packs kan slås
     *
     * @param w Hvilken verden metoden arbejder i
     * @return true hvis der er en ulv at slås med, og false hvis der ikke er
     */
    private boolean fightRival(World w) {
        for (Location tile : w.getSurroundingTiles(w.getLocation(this))) {
            if (w.getTile(tile) instanceof Wolf rival && rival.pack != pack) {
                rival.gainEnergy(-3);
                rival.die(w);
                return true;
            }
        }
        return false;
    }

    /** en metode der sørger for at ulve bliver med deres flok og ikke
     * vandre for langt væk og sørger for de er ved deres den når de reproducere
     *
     * @param w Hvilken verden metoden arbejder i
     * @return false hvis der ikke skal ske noget, rykker mod pack hvis den er for langt væk
     * og true hvis den bare patroljere
     */
    private boolean stayWithPack(World w) {
        Location position = w.getLocation(this);
        Location closest = null;
        int distance = Integer.MAX_VALUE;
        for (var entry : w.getEntities().entrySet()) {
            if (entry.getKey() instanceof Wolf other && other != this
                    && other.pack == pack && entry.getValue() != null) {
                int steps = tileDistance(position, entry.getValue());
                if (steps < distance) {
                    closest = entry.getValue();
                    distance = steps;
                }
            }
        }

        if (closest == null) {
            return false;
        }
        if (distance > PACK_RADIUS) {
            return moveToward(w, closest);
        }
        if (hasHomeBurrow(w)) {
            Location den = w.getLocation(getHomeBurrow());
            if (tileDistance(position, den) <= 1 && tileDistance(closest, den) <= 1) {
                reproduceAtDen(w, den);
            }
        }

        List<Location> patrolTiles = new ArrayList<>();
        for (Location tile : w.getEmptySurroundingTiles(position)) {
            if (tileDistance(tile, closest) <= PACK_RADIUS) {
                patrolTiles.add(tile);
            }
        }
        if (patrolTiles.isEmpty()) {
            return false;
        }
        if (patrolTiles.size() > 1) {
            patrolTiles.remove(previousTile);
        }
        w.move(this, patrolTiles.get(r.nextInt(patrolTiles.size())));
        gainEnergy(-1);
        return true;
    }


    /** En metode der gør at ulve kan reproducere
     *
     * @param w Hvilken verden metoden arbejder i
     * @param den ulvens home
     */
    private void reproduceAtDen(World w, Location den) {
        if (r.nextInt(10) == 0) {
            for (Location tile : w.getEmptySurroundingTiles(den)) {
                w.setTile(tile, new Wolf(pack));
                return;
            }
        }
    }

    /** en metode der gør at ulve kan rykke sig et skridt ad gangen mod deres target
     *
     * @param w Hvilken verden metoden arbejder i
     * @param target der hvor ulven vil hen
     * @return true hvis den kan rykke tættere, false hvis den ikke kan
     */
    private boolean moveToward(World w, Location target) {
        Location position = w.getLocation(this);
        int distance = tileDistance(position, target);
        for (Location step : w.getEmptySurroundingTiles(position)) {
            if (tileDistance(step, target) < distance) {
                w.move(this, step);
                gainEnergy(-1);
                return true;
            }
        }
        return false;
    }

}

