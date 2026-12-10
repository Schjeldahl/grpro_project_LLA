
package Life;

import itumulator.world.Location;
import itumulator.world.World;
import org.junit.jupiter.api.Test;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class WolfTest {

    /**
     * - K2-1a. Ulve kan placeres på kortet når input filerne beskriver dette.
     * - K2-1b. Ulve kan dø, hvilket resulterer i at de fjernes fra verdenen.
     * - K2-1c. Ulve jager andre dyr og spiser dem for at opnå energi.
     * - K2-2a. Ulve er et flokdyr. De søger konstant mod andre ulve i flokken.
     * - K2-3a. Ulve og deres flok tilhører en ulvehule, hvor de formerer sig.
     * Ulve bygger selv deres huler. Møder en ulv en ulv fra en anden flok,
     * kæmper de mod hinanden.
     */

    // K2-1b
    @Test
    void wolfWithoutEnergyIsRemoved() {
        World world = new World(1);
        Wolf wolf = new Wolf();
        world.setTile(new Location(0, 0), wolf);
        wolf.gainEnergy(-100);

        wolf.die(world);

        assertFalse(world.contains(wolf));
    }

    // K2-1c
    @Test
    void wolfMovesTowardPreyAndDealsDamageOverMultipleAttacks() {
        World world = new World(3);
        Location preyTile = new Location(2, 0);
        Wolf wolf = new Wolf();
        Rabbit rabbit = new Rabbit();

        world.setTile(new Location(0, 0), wolf);
        world.setTile(preyTile, rabbit);

        wolf.walk(world);
        assertEquals(1, wolf.tileDistance(world.getLocation(wolf), preyTile));

        int attacksToKill = (Rabbit.STARTING_ENERGY + 4) / 5;
        for (int attack = 1; attack < attacksToKill; attack++) {
            wolf.walk(world);
            assertTrue(world.contains(rabbit), "The rabbit should survive attack " + attack);
        }
        wolf.walk(world);

        assertFalse(world.contains(rabbit), "The rabbit should die when its energy runs out");
        assertInstanceOf(Carcass.class, world.getNonBlocking(preyTile));
    }

    @Test
    void wolfStartsHuntingARabbitFiveTilesAway() {
        World world = new World(7);
        Wolf wolf = new Wolf();
        Location start = new Location(0, 0);
        Location prey = new Location(5, 0);

        world.setTile(start, wolf);
        world.setTile(prey, new Rabbit());

        assertEquals(prey, wolf.findNearestRabbit(world));

        wolf.walk(world);

        assertEquals(4, wolf.tileDistance(world.getLocation(wolf), prey));
    }

    // K2-1c, K3-1b
    @Test
    void eatingACarcassReducesItsMeatAndLetsAHungryWolfSurvive() {
        World world = new World(1);
        Location tile = new Location(0, 0);
        Wolf wolf = new Wolf();
        Carcass carcass = new Carcass(false, false);

        world.setTile(tile, wolf);
        world.setTile(tile, carcass);

        wolf.gainEnergy(-39);
        int energyBeforeMeal = carcass.getEnergy();

        wolf.eat(world);
        wolf.die(world);

        assertTrue(world.contains(wolf));
        assertTrue(carcass.getEnergy() < energyBeforeMeal);
    }

    // K2-3a
    @Test
    void wolfDigsOneBurrowAndKeepsItAsItsHome() {
        World world = new World(2);
        Location start = new Location(0, 0);
        Location otherTile = new Location(1, 0);
        Wolf wolf = new Wolf();

        world.setTile(start, wolf);

        wolf.digHole(world);
        world.move(wolf, otherTile);
        wolf.digHole(world);

        Burrow burrow = assertInstanceOf(Burrow.class, world.getNonBlocking(start));
        assertSame(burrow, wolf.getHomeBurrow());
        assertNull(world.getNonBlocking(otherTile));
    }

    @Test
    void wolfCanWaitToDigWithoutDestroyingGrass() {
        World world = new World(2);
        Location start = new Location(0, 0);
        Location otherTile = new Location(1, 0);
        Wolf wolf = new Wolf();
        Grass grass = new Grass();

        world.setTile(start, wolf);
        world.setTile(start, grass);

        wolf.digHole(world);
        world.move(wolf, otherTile);
        wolf.digHole(world);

        assertSame(grass, world.getNonBlocking(start));
        assertInstanceOf(Burrow.class, world.getNonBlocking(otherTile));
    }

    @Test
    void wolvesWithASharedBurrowCanProduceOffspring() {
        World world = new World(3);
        Location entrance = new Location(1, 1);
        Wolf.Pack pack = new Wolf.Pack();
        Wolf first = new Wolf(pack);
        Wolf second = new Wolf(pack);

        world.setTile(entrance, first);
        world.setTile(new Location(1, 0), second);

        first.digHole(world);
        first.r.setSeed(0);
        second.r.setSeed(1);

        for (int turn = 0; turn < 30; turn++) {
            first.act(world);
            second.act(world);

            if (world.getEntities().keySet().stream()
                    .filter(Wolf.class::isInstance).count() > 2) {
                return;
            }
        }

        fail("Wolves with a common home produced no offspring in 30 turns");
    }

    // K2-3a
    @Test
    void wolfCanDefeatAWeakenedRivalFromAnotherBurrow() {
        World world = new World(2);
        Wolf wolf = new Wolf();
        Wolf rival = new Wolf();

        world.setTile(new Location(0, 0), wolf);
        world.setTile(new Location(1, 0), rival);

        wolf.digHole(world);
        rival.digHole(world);
        rival.gainEnergy(-39);

        wolf.act(world);

        assertFalse(world.contains(rival),
                "A wolf must attack the neighboring rival");
    }

    @Test
    void wolfMovesTowardAnotherWolfFromItsPack() {
        World world = new World(7);
        Location start = new Location(0, 0);
        Location packMateTile = new Location(0, 5);
        Wolf.Pack pack = new Wolf.Pack();
        Wolf wolf = new Wolf(pack);
        Wolf packMate = new Wolf(pack);

        world.setTile(start, wolf);
        world.setTile(packMateTile, packMate);

        wolf.act(world);

        Location destination = world.getLocation(wolf);

        assertTrue(wolf.tileDistance(destination, packMateTile)
                < wolf.tileDistance(start, packMateTile));
    }

    @Test
    void wolfMovesWithItsPackAfterDiggingADenEvenWithoutPrey() {
        World world = new World(4);
        Location den = new Location(1, 1);
        Location packMateTile = new Location(2, 1);
        Wolf.Pack pack = new Wolf.Pack();
        Wolf wolf = new Wolf(pack);

        world.setTile(den, wolf);
        world.setTile(packMateTile, new Wolf(pack));

        wolf.digHole(world);
        world.setNight();
        wolf.r.setSeed(0);

        wolf.act(world);

        assertNotEquals(den, world.getLocation(wolf));
        assertTrue(wolf.tileDistance(world.getLocation(wolf), packMateTile) <= 4);
    }

    @Test
    void packKeepsItsDenAfterTheWolfThatDugItDies() {
        World world = new World(4);
        Location entrance = new Location(0, 0);
        Wolf.Pack pack = new Wolf.Pack();
        Wolf digger = new Wolf(pack);
        Wolf packMate = new Wolf(pack);

        world.setTile(entrance, digger);
        world.setTile(new Location(0, 1), packMate);

        digger.digHole(world);
        Burrow den = digger.getHomeBurrow();

        world.move(digger, new Location(1, 0));
        digger.kill(world);

        packMate.digHole(world);

        assertFalse(world.contains(digger));
        assertSame(den, packMate.getHomeBurrow());
        assertSame(den, world.getNonBlocking(entrance));
    }

    @Test
    void wolfDeathAtTheDenLeavesTheDenAndPlacesACarcassNearby() {
        World world = new World(3);
        Location entrance = new Location(0, 0);
        Location otherTile = new Location(1, 0);
        Wolf.Pack pack = new Wolf.Pack();
        Wolf digger = new Wolf(pack);
        Wolf packMate = new Wolf(pack);

        world.setTile(entrance, digger);
        world.setTile(otherTile, packMate);

        digger.digHole(world);
        Burrow originalDen = digger.getHomeBurrow();

        digger.kill(world);
        packMate.digHole(world);

        assertFalse(world.contains(digger));
        assertSame(originalDen, world.getNonBlocking(entrance));
        assertSame(originalDen, packMate.getHomeBurrow());
        assertTrue(world.getSurroundingTiles(entrance).stream()
                .anyMatch(tile -> world.getNonBlocking(tile) instanceof Carcass));
    }

    @Test
    void wolfEatsTheCarcassOnTheTurnAfterTheKill() {
        World world = new World(2);
        Location preyTile = new Location(1, 0);
        Wolf wolf = new Wolf();

        world.setTile(new Location(0, 0), wolf);
        Rabbit rabbit = new Rabbit();
        rabbit.gainEnergy(5 - Rabbit.STARTING_ENERGY);
        world.setTile(preyTile, rabbit);

        wolf.act(world);

        Carcass carcass = assertInstanceOf(
                Carcass.class, world.getNonBlocking(preyTile));
        int meatBeforeMeal = carcass.getEnergy();

        wolf.act(world);

        assertEquals(preyTile, world.getLocation(wolf));
        assertTrue(carcass.getEnergy() < meatBeforeMeal);
    }

    @Test
    void wolvesCanReproduceAtTheirDen() {
        World world = new World(3);
        Location denTile = new Location(1, 1);
        Location packMateTile = new Location(2, 1);

        Wolf.Pack pack = new Wolf.Pack();
        Wolf wolf = new Wolf(pack);
        Wolf packMate = new Wolf(pack);

        world.setTile(denTile, wolf);
        world.setTile(packMateTile, packMate);

        wolf.digHole(world);
        wolf.r.setSeed(0);

        wolf.act(world);

        Set<Location> locations = world.getSurroundingTiles(denTile, 3);
        locations.add(denTile);

        assertEquals(3, world.getAll(Wolf.class, locations).size(),
                "Wolves from the same pack should be able to reproduce at their den");
    }
}
