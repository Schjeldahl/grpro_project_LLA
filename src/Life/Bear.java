package Life;

import itumulator.world.Location;
import itumulator.world.World;

import java.util.*;

public class Bear extends Animals {

    private final Location homeLocation;


    public Bear(Location homeLocation) {
        super(0, 100, null);
        this.homeLocation = homeLocation;
    }

    @Override
    public void act(World w) {
        walk(w);
        age();
        mate(w);
        eat(w);
        die(w);
    }

    /** This method makes the bear able to reproduce
     *
     * @param w Tells the method what world it is working in
     */
    public void mate(World w) {
        for (Location neighbour : w.getSurroundingTiles(w.getLocation(this))) {
            Set<Location> empty = w.getEmptySurroundingTiles(w.getLocation(this));
            List<Location> list = new ArrayList<>(empty);
            if (w.getTile(neighbour) instanceof Bear) {
                if (!list.isEmpty() && super.getAge() >= 5) {
                    Location l = list.get(r.nextInt(list.size()));
                    w.setTile(l, new Bear(l));
                }
            }
        }
    }

    /**
     * Bjørnen kan kun bevæge sig rundt indenfor sin hjemmebase.
     * Den kan bevæge sig med en radius på 2 rundt om sin fødeplads.
     * Den skal jage dyr der er i dens territorie, eller se efter mad (ådsler eller bær).
     */
    @Override
    /** This method makes the bear move in the area around its home
     *
     */
    public void walk(World w) {
        Location current = w.getLocation(this);
        Set<Location> homeArea = w.getSurroundingTiles(homeLocation, 2);
        homeArea.add(homeLocation);


        // Prioritet 1: se efter andre dyr
        Location animalLocation = findNearestAnimal(w, homeArea, current);

        if (animalLocation != null) {
            if (distance(current, animalLocation) <= 1) {
                attack(w, animalLocation);
            } else {
                moveOneStepToward(w, current, animalLocation, homeArea);
            }
            return;
        }

        // Prioritet 2: Hvis der ikke er dyr, så se efter ådsler
        Location carcassLocation = findNearestCarcass(w, homeArea, current);

        if (carcassLocation != null) {
            moveOneStepToward(w, current, carcassLocation, homeArea);
            return;
        }

        // Prioritet 3: bær er mindre energifyldte end ådsler
        Location bushLocation = findNearestBerryBush(w, homeArea, current);

        if (bushLocation != null) {
            moveOneStepToward(w, current, bushLocation, homeArea);
        } else {

            // Prioritet 4: bare gå rundt tilfældigt
            Set<Location> possibleMoves = w.getEmptySurroundingTiles(current);
            possibleMoves.retainAll(homeArea);

            if (!possibleMoves.isEmpty()) {
                List<Location> possibleMovesList = new ArrayList<>(homeArea);
                Location next = possibleMovesList.get(r.nextInt(possibleMovesList.size()));
                w.move(this, next);
            }
        }
        gainEnergy(-1);
    }

    public void attack(World w, Location animalLocation) {
        Object object = w.getTile(animalLocation);

        if (object instanceof Animals animal && !(animal instanceof Bear)) {
            animal.die(w);
        }
    }

   public Location findNearestAnimal(World w, Set<Location> area, Location current) {
        Location nearest = null;
        int nearestDistance = Integer.MAX_VALUE;

        for (Location location : area) {
            Object object = w.getTile(location);

            if (object instanceof Animals animal
                    && animal != this
                    && !(animal instanceof Bear)) {
                int distance = distance(current, location);

                if (distance < nearestDistance) {
                    nearest = location;
                    nearestDistance = distance;
                }
            }
        }

        return nearest;
    }

    public Location findNearestCarcass(World w, Set<Location> area, Location current) {
        Location nearest = null;
        int nearestDistance = Integer.MAX_VALUE;

        for (Location location : area) {
            if (w.getNonBlocking(location) instanceof Carcass carcass
                    && carcass.getEnergy() > 0) {
                int distance = distance(current, location);

                if (distance < nearestDistance) {
                    nearest = location;
                    nearestDistance = distance;
                }
            }
        }

        return nearest;
    }

    public Location findNearestBerryBush(World w, Set<Location> area, Location current) {
        Location nearest = null;
        int nearestDistance = Integer.MAX_VALUE;

        for (Location location : area) {
            if (w.getNonBlocking(location) instanceof Bush bush
                    && bush.hasBerries()) {
                int distance = distance(current, location);

                if (distance < nearestDistance) {
                    nearest = location;
                    nearestDistance = distance;
                }
            }
        }

        return nearest;
    }
    public void moveOneStepToward(World w, Location current, Location target, Set<Location> homeArea) {
        Set<Location> candidates = w.getEmptySurroundingTiles(current);
        candidates.retainAll(homeArea);

        List<Location> bestMoves = new ArrayList<>();
        int shortestDistance = distance(current, target);

        for (Location candidate : candidates) {
            int candidateDistance = distance(candidate, target);

            if (candidateDistance < shortestDistance) {
                bestMoves.clear();
                shortestDistance = candidateDistance;
                bestMoves.add(candidate);
            }
        }

        if (!bestMoves.isEmpty()) {
            Location next = bestMoves.get(r.nextInt(bestMoves.size()));
            w.move(this, next);
        }
    }

    private int distance(Location a, Location b) {
        return Math.max(
                Math.abs(a.getX() - b.getX()),
                Math.abs(a.getY() - b.getY())
        );
    }


    //Bjørnen kan spise bær eller ådsler
    public void eat(World w) {

        // Spis bær
        if (w.getNonBlocking(w.getLocation(this)) instanceof Bush bush && bush.hasBerries()) {
                bush.eatenBerries();
                gainEnergy(2);
        }



        // Spis ådsel
        if (w.getNonBlocking(w.getLocation(this)) instanceof Carcass carcass) {

            int maxMeal = 0;


            if (getAge() < 10) {
                maxMeal = 6;
            } else if (getAge() >= 10) {
                maxMeal = 4;
            }

            // Bjørnen kan ikke spise mere energi end ådslet har. Herefter får ulven energi og ådslet mister energi.
            int foodEnergy = Math.min(maxMeal, carcass.getEnergy());

            if (foodEnergy > 0) {
                carcass.eatenCarcass(foodEnergy);
                gainEnergy(foodEnergy);
            }

        }

    }

}
