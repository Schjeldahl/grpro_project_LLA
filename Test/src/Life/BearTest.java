package Life;

import itumulator.world.Location;
import itumulator.world.World;
import org.junit.jupiter.api.Test;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;


public class BearTest {

    /**
     * K2-4a. Bjørne kan placeres på kortet når input filerne beskriver dette.
     * - K2-4b. Bjørne jager3 ligesom ulve, og spiser også alt.
     * - K2-5a. Bjørnen er meget territoriel, og har som udgangspunkt ikke et bestemt sted den
     * ’bor’. Den knytter sig derimod til et bestemt område og bevæger sig sjældent ud herfra.
     * Dette territories centrum bestemmes ud fra bjørnens startplacering på kortet.
     * - K2-6a. Dertil spiser bjørne også bær fra buske (såsom blåbær og hindbær) når de gror i området. Bær er en god ekstra form for næring for bjørnen (om end det ikke giver samme mængde energi som når de spiser kød), men som det er med buske går der tid
     * før bær gror tilbage.
     */

    // K2-4b
    @Test
    void bearApproachesPreyAndDrainsItsEnergyOnAttack() {
        World world = new World(4);
        Location home = new Location(1, 1);
        Location preyTile = new Location(3, 1);
        Bear bear = new Bear(home);
        Rabbit rabbit = new Rabbit();
        world.setTile(home, bear);
        world.setTile(preyTile, rabbit);

        bear.act(world);
        assertEquals(1, bear.tileDistance(world.getLocation(bear), preyTile));
        bear.act(world);

        assertTrue(world.contains(rabbit), "A healthy rabbit should survive one attack");
        assertTrue(turnsUntilEnergyRunsOut(world, rabbit) < 20,
                "The attack should reduce the rabbit's energy");
    }

    // K2-4b, K2-5a
    @Test
    void bearGoesAfterAWolfInItsTerritoryEvenWhenARabbitIsCloser() {
        World world = new World(5);
        Location home = new Location(1, 1);
        Location wolfTile = new Location(3, 1);
        Bear bear = new Bear(home);
        Wolf wolf = new Wolf();
        Rabbit rabbit = new Rabbit();
        world.setTile(home, bear);
        world.setTile(wolfTile, wolf);
        world.setTile(new Location(0, 1), rabbit);
        wolf.gainEnergy(-97);

        bear.act(world);
        assertEquals(1, bear.tileDistance(world.getLocation(bear), wolfTile));
        bear.act(world);

        assertFalse(world.contains(wolf));
        assertTrue(world.contains(rabbit));
    }

    // K2-4b, K3-1b
    @Test
    void bearCanEatACarcass() {
        World world = new World(1);
        Location tile = new Location(0, 0);
        Bear bear = new Bear(tile);
        Carcass carcass = new Carcass(true, false);
        world.setTile(tile, bear);
        world.setTile(tile, carcass);
        int energyBeforeMeal = carcass.getEnergy();

        bear.eat(world);

        assertTrue(carcass.getEnergy() < energyBeforeMeal);
    }

    // K2-5a
    @Test
    void bearStaysWithinItsStartTerritoryWhenRoaming() {
        World world = new World(9);
        Location home = new Location(4, 4);
        Bear bear = new Bear(home);
        world.setTile(home, bear);
        bear.r.setSeed(0);

        for (int turn = 0; turn < 10; turn++) {
            bear.walk(world);

            assertTrue(bear.tileDistance(home, world.getLocation(bear)) <= 2,
                    "Bear left its starting territory on turn " + (turn + 1));
        }
    }

    // K2-6a
    @Test
    void bearMovesTowardAndEatsRipeBerriesInItsTerritory() {
        World world = new World(2);
        Location home = new Location(0, 0);
        Location bushTile = new Location(1, 0);
        Bear bear = new Bear(home);
        Bush bush = new Bush();
        world.setTile(home, bear);
        world.setTile(bushTile, bush);
        for (int turn = 0; turn < 3; turn++) {
            bush.act(world);
        }
        assertTrue(bush.hasBerries());

        bear.act(world);

        assertEquals(bushTile, world.getLocation(bear));
        assertFalse(bush.hasBerries());
        assertSame(bush, world.getNonBlocking(bushTile));
    }

    // K2-6a: A ripe bush gives the bear less energy than a fresh carcass.
    @Test
    void berriesGiveLessEnergyThanACarcass() {
        Bush bush = new Bush();
        World bushWorld = new World(1);
        for (int turn = 0; turn < 3; turn++) {
            bush.act(bushWorld);
        }
        Bear berryEater = feedBearWith(bushWorld, bush);

        World carcassWorld = new World(1);
        Bear carcassEater = feedBearWith(carcassWorld, new Carcass(true, false));

        int berryEnergy = turnsUntilEnergyRunsOut(bushWorld, berryEater);
        int carcassEnergy = turnsUntilEnergyRunsOut(carcassWorld, carcassEater);

        assertTrue(berryEnergy < carcassEnergy);
    }

    private Bear feedBearWith(World world, Object food) {
        Location tile = new Location(0, 0);
        Bear bear = new Bear(tile);
        world.setTile(tile, bear);
        world.setTile(tile, food);
        bear.eat(world);
        return bear;
    }

    private int turnsUntilEnergyRunsOut(World world, Animals animal) {
        int turns = 0;
        while (world.contains(animal) && turns < 100) {
            animal.gainEnergy(-1);
            animal.die(world);
            turns++;
        }
        assertFalse(world.contains(animal), "Expected the animal's energy to run out");
        return turns;
    }

    @Test
    void bearCanMateWhenAgeFive() {
        World world = new World(3);
        Location firstTile = new Location(1, 1);
        Location secondTile = new Location(2, 1);

        Bear bear1 = new Bear(firstTile);
        Bear bear2 = new Bear(secondTile);

        world.setTile(firstTile, bear1);
        world.setTile(secondTile,bear2);

        for (int i = 0; i < 5; i++) {
            bear1.age();
            bear2.age();
        }

        bear1.r.setSeed(0);
        bear1.mate(world);

        Set<Location> locations = world.getSurroundingTiles(firstTile, 3);
        locations.add(firstTile);

        assertEquals(3, world.getAll(Bear.class, locations).size(),
                "Two bears aged five should be able to produce an offspring");
    }
}
