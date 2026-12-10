
package Life;

import itumulator.world.World;
import itumulator.world.Location;

import java.util.ArrayList;
import java.util.List;

public class Wolf extends Animals {

    /** Samler de ulve, der deler én hule. */
    public static class Pack {
        private Burrow den;
    }

    private static final int HUNT_RADIUS = 5;
    private static final int CARCASS_RADIUS = 2;
    private static final int PACK_RADIUS = 4;

    private final Pack pack;
    private Location previousTile;

    public Wolf() {
        this(new Pack());
    }

    /** Opretter en ulv, der tilhører den angivne flok.
     *
     * @param pack den flok, ulven tilhører
     */
    public Wolf(Pack pack) {
        super(0, 40, null);
        this.pack = pack;
    }

    @Override
    public void act(World w) {
        digHole(w);

        if (!fightRival(w)) {
            Location position = w.getLocation(this);

            if(w.isNight() && hasHomeBurrow(w)) {
                goToDen(w);
            } else {
                walk(w);
            }

            if (!position.equals(w.getLocation(this))) {
                previousTile = position;
            }

            eat(w);
        }
        age();
        die(w);
    }

    /**
     * Tilknytter ulven flokkens hule.
     * Hvis flokken mangler en hule, graver ulven én,
     * når feltets ikke-blokerende plads er fri.
     *
     * @param w den verden metoden arbejder i
     */
    public void digHole(World w) {
        if (pack.den != null
                && w.contains(pack.den)
                && w.isOnTile(pack.den)) {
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

    /**
     * Styrer ulvens adfærd efter forskellige prioriteter:
     * 1. Bliver ved et ådsel, hvis der er energi tilbage.
     * 2. Finder og jager kaniner.
     * 3. Finder ådsler.
     * 4. Holder sammen med flokken.
     * 5. Bevæger sig tilfældigt.
     *
     * @param w den verden metoden arbejder i
     */
    @Override
    protected void walk(World w) {
        Location position = w.getLocation(this);

        // Prioritet 1: Bliv ved et ådsel, hvis der er energi tilbage.
        if (w.getNonBlocking(position) instanceof Carcass carcass
                && carcass.getEnergy() > 0) {
            return;
        }

        // Prioritet 2: Find og jag den nærmeste kanin.
        Location rabbitLocation = findNearestRabbit(w);

        if (rabbitLocation != null) {
            if (tileDistance(position, rabbitLocation) == 1) {
                if (w.getTile(rabbitLocation) instanceof Rabbit rabbit) {
                        rabbit.gainEnergy(-5);
                        rabbit.die(w);
                    }
                return;
            }

            if (moveOneStepToward(w, rabbitLocation)) {
                return;
            }
        }

        // Prioritet 3: Find det nærmeste ådsel.
        Location carcassLocation = findNearestCarcass(w);

        if (carcassLocation != null
                && moveOneStepToward(w, carcassLocation)) {
            return;
        }

        // Prioritet 4: Hold sammen med flokken.
        if (stayWithPack(w)) {
            return;
        }

        // Prioritet 5: Bevæg dig tilfældigt.
        super.walk(w);
    }

    /**
     * Giver ulven energi ved at spise af ådsler.
     * Mængden afhænger af ulvens alder og ådselets energi.
     *
     * @param w den verden metoden arbejder i
     */
    void eat(World w) {
        if (w.getNonBlocking(w.getLocation(this)) instanceof Carcass carcass) {

            int maxMeal;

            if (getAge() <= 6) {
                maxMeal = 3;
            } else if (getAge() <= 10) {
                maxMeal = 2;
            } else {
                maxMeal = 1;
            }

            int foodEnergy = Math.min(maxMeal, carcass.getEnergy());

            if (foodEnergy > 0) {
                carcass.eatenCarcass(foodEnergy);
                gainEnergy(foodEnergy);
            }
        }
    }

    /**
     * Finder den nærmeste kanin inden for jagtradius.
     *
     * @param w den verden metoden arbejder i
     * @return kaninens position eller null, hvis ingen kaniner findes
     */
    Location findNearestRabbit(World w) {
        Location position = w.getLocation(this);
        Location nearest = null;
        int nearestDistance = Integer.MAX_VALUE;

        for (Location tile : w.getSurroundingTiles(position, HUNT_RADIUS)) {
            if (w.getTile(tile) instanceof Rabbit) {
                int distance = tileDistance(position, tile);

                if (distance < nearestDistance) {
                    nearestDistance = distance;
                    nearest = tile;
                }
            }
        }

        return nearest;
    }

    /**
     * Finder det nærmeste ådsel med energi tilbage.
     *
     * @param w den verden metoden arbejder i
     * @return ådselets position eller null, hvis ingen findes
     */
    private Location findNearestCarcass(World w) {
        Location position = w.getLocation(this);
        Location nearest = null;
        int nearestDistance = Integer.MAX_VALUE;

        for (Location tile : w.getSurroundingTiles(position, CARCASS_RADIUS)) {
            if (w.getNonBlocking(tile) instanceof Carcass carcass
                    && carcass.getEnergy() > 0) {

                int distance = tileDistance(position, tile);

                if (distance < nearestDistance) {
                    nearestDistance = distance;
                    nearest = tile;
                }
            }
        }

        return nearest;
    }

    /**
     * Kæmper mod en ulv fra en anden flok på et nabofelt.
     *
     * @param w den verden metoden arbejder i
     * @return true, hvis en rival er blevet angrebet
     */
    private boolean fightRival(World w) {
        for (Location tile : w.getSurroundingTiles(w.getLocation(this))) {
            if (w.getTile(tile) instanceof Wolf rival
                    && rival.pack != pack) {

                rival.gainEnergy(-3);
                rival.die(w);
                return true;
            }
        }

        return false;
    }

    /**
     * Holder ulven tæt på de andre medlemmer af flokken.
     * Ulven kan også reproducere sig ved hulen.
     *
     * @param w den verden metoden arbejder i
     * @return true, hvis ulven har udført en flokhandling
     */
    private boolean stayWithPack(World w) {
        Location position = w.getLocation(this);
        Location closest = null;
        int distance = Integer.MAX_VALUE;

        for (var entry : w.getEntities().entrySet()) {
            if (entry.getKey() instanceof Wolf other
                    && other != this
                    && other.pack == pack
                    && entry.getValue() != null) {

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
            return moveOneStepToward(w, closest);
        }

        if (hasHomeBurrow(w)) {
            Location den = w.getLocation(getHomeBurrow());

            if (tileDistance(position, den) <= 1
                    && tileDistance(closest, den) <= 1) {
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

    /**
     * Reproducerer ulven ved hulen med 10 procent sandsynlighed.
     *
     * @param w den verden metoden arbejder i
     * @param den positionen af hulen
     */
    private void reproduceAtDen(World w, Location den) {
        if (r.nextInt(10) == 0) {
            for (Location tile : w.getEmptySurroundingTiles(den)) {
                w.setTile(tile, new Wolf(pack));
                return;
            }
        }
    }

    /**
     * Flytter ulven ét skridt tættere på en bestemt position.
     *
     * @param w den verden metoden arbejder i
     * @param target positionen ulven vil bevæge sig mod
     * @return true, hvis ulven bevægede sig
     */
    private boolean moveOneStepToward(World w, Location target) {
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

    /** denne metode får ulve til at gå mod deres den
     *
     * @param w Hvilken verden metoden arbejder i
     */
    private void goToDen(World w){
        Location den = w.getLocation(getHomeBurrow());
        moveOneStepToward(w, den);

    }
}

