package Life;

import itumulator.world.Location;
import itumulator.world.World;

import java.util.*;

public class Bear extends Animals {

    private final Location homeLocation;


    public Bear(Location homeLocation) {
        super(0, 50, null);
        this.homeLocation = homeLocation;
    }

    @Override
    public void act(World w) {
        walk(w);
        gainEnergy(-1);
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
            if (w.getTile(neighbour) instanceof Bear otherBear) {
                if (!list.isEmpty() && super.getAge() >= 5 && otherBear.getAge() >= 5) {
                    Location l = list.get(r.nextInt(list.size()));
                    w.setTile(l, new Bear(l));
                }
            }
        }
    }

    /** Bjørnen kan kun bevæge sig rundt indenfor sin hjemmebase.
     * Den kan bevæge sig med en radius på 2 rundt om sin fødeplads.
     * Den skal jage dyr der er i dens territorie, eller se efter mad (ådsler eller bær).
     *
     * @param w hvilken verden metoden arbejder i
     */

    @Override

    public void walk(World w) {
        Location current = w.getLocation(this);
        Set<Location> homeArea = w.getSurroundingTiles(homeLocation, 2);
        homeArea.add(homeLocation);


        // Prioritet 1: se efter andre dyr
        Location animalLocation = findNearestAnimal(w, homeArea, current);

        if (animalLocation != null) {
            if (tileDistance(current, animalLocation) <= 1) {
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
                List<Location> possibleMovesList = new ArrayList<>(possibleMoves);
                Location next = possibleMovesList.get(r.nextInt(possibleMovesList.size()));
                w.move(this, next);
            }
        }
    }

    /** en metode der lader bjørnen angribe andre dyr
     *
     * @param w Hvilken verden metoden arbejder i
     * @param animalLocation locationen for det andet dyr
     */
    public void attack(World w, Location animalLocation) {
        Object object = w.getTile(animalLocation);

        if (object instanceof Animals animal && !(animal instanceof Bear)) {

            // Hvis det er en ulv mister ulven 5 energi
            if (object instanceof Wolf wolf) {
                wolf.gainEnergy(-5);
                wolf.die(w);

            // hvis det er en kanin bliver kaninen dræbt
            } else if (object instanceof Rabbit rabbit) {
                rabbit.kill(w);
            }

        }
    }

    /** Prioriterer ulve i territoriet og vælger det nærmeste bytte af samme type.
     *
     * @param w Hvilken verden metoden arbejder i
     * @param area Bjørnens hjemme område
     * @param current location på bjørnen
     * @return nærmeste dyr
     */
    public Location findNearestAnimal(World w, Set<Location> area, Location current) {
        Location nearest = null;
        int nearestDistance = Integer.MAX_VALUE;
        boolean foundWolf = false;

        for (Location location : area) {
            Object object = w.getTile(location);

            if (object instanceof Animals animal && !(animal instanceof Bear)) {
                boolean isWolf = animal instanceof Wolf;
                int distance = tileDistance(current, location);

                if ((isWolf && !foundWolf) || (isWolf == foundWolf && distance < nearestDistance)) {
                    nearest = location;
                    nearestDistance = distance;
                    foundWolf = isWolf;
                }
            }
        }

        return nearest;
    }

    /** en metode der finder det nærmeste carcass
     *
     * @param w Hvilken verden metoden arbejder i
     * @param area Bjørnens hjemme område
     * @param current locationen på bjørnen
     * @return nærmeste carcass til bjørnen
     */
    public Location findNearestCarcass(World w, Set<Location> area, Location current) {
        Location nearest = null;
        int nearestDistance = Integer.MAX_VALUE;

        for (Location location : area) {
            if (w.getNonBlocking(location) instanceof Carcass carcass
                    && carcass.getEnergy() > 0) {
                int distance = tileDistance(current, location);

                if (distance < nearestDistance) {
                    nearest = location;
                    nearestDistance = distance;
                }
            }
        }

        return nearest;
    }

    /** en metode der finder den nærmeste berry bush
     *
     * @param w Hvilken verden metoden arbejder i
     * @param area Bjørnens hjemme område
     * @param current locationen på bjørnen
     * @return nærmeste berry bush
     */
    public Location findNearestBerryBush(World w, Set<Location> area, Location current) {
        Location nearest = null;
        int nearestDistance = Integer.MAX_VALUE;

        for (Location location : area) {
            if (w.getNonBlocking(location) instanceof Bush bush
                    && bush.hasBerries()) {
                int distance = tileDistance(current, location);

                if (distance < nearestDistance) {
                    nearest = location;
                    nearestDistance = distance;
                }
            }
        }

        return nearest;
    }

    /** en metode der rykker bjørnen et skridt tættere på sit target
     *
     * @param w Hvilken verden metoden arbejder i
     * @param current bjørnens nuværende location
     * @param target bjørnens target
     * @param homeArea bjørnens hjemme område
     */
    public void moveOneStepToward(World w, Location current, Location target, Set<Location> homeArea) {
        Set<Location> candidates = w.getEmptySurroundingTiles(current);
        candidates.retainAll(homeArea);

        List<Location> bestMoves = new ArrayList<>();
        int shortestDistance = tileDistance(current, target);

        for (Location candidate : candidates) {
            int candidateDistance = tileDistance(candidate, target);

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


    /** en metode der gør en bjørn kan spise
     *
     * @param w Hvilken verden metoden arbejder i
     */
    public void eat(World w) {

        // Spis bær
        if (w.getNonBlocking(w.getLocation(this)) instanceof Bush bush && bush.hasBerries()) {
                bush.eatenBerries();
            if (getAge() < 10) {
                gainEnergy(3);
            } else if (getAge() >= 10) {
                gainEnergy(2);
            }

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
