package Life;

import itumulator.world.World;
import itumulator.world.Location;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RabbitTest {
    private static final int DEFAULT_ENERGY = Rabbit.STARTING_ENERGY;

    private Rabbit rabbitWithAgeAndEnergy(int age, int energy) {
        Rabbit rabbit = new Rabbit();
        for (int turn = 0; turn < age; turn++) {
            rabbit.age();
        }
        rabbit.gainEnergy(energy - DEFAULT_ENERGY);
        return rabbit;
    }

    /**
     * K1-2a. Kaniner kan placeres på kortet når input filerne beskriver dette. Kaniner skal
     * blot tilfældigt placeres.
     * - k1-2b. Kaniner kan dø, hvilket resulterer I at de fjernes fra verdenen.
     * - K1-2c. Kaniner lever af græs som de spiser i løbet af dagen, uden mad dør en kanin.
     * - k1-2d. Kaniners alder bestemmer hvor meget energi de har.
     * - K1-2e. Kaniner kan reproducere.
     * - k1-2f. Kaniner kan grave huller, eller dele eksisterende huller med andre kaniner.
     * Kaniner kan kun være knyttet til et hul.
     * - K1-2g. Kaniner søger mod deres huller2 når det bliver aften, hvor de sover. Det er ikke
     * et krav at kaniner når hen til deres huller.
     */

    // K1-2f, K1-2g
    @Test
    void homelessRabbitFindsBurrowAtNightAndLeavesAtDay() {
        World w = new World(5);
        Rabbit rabbit = new Rabbit();
        Location entrance = new Location(2,2);

        w.setTile(new Location(0, 0), rabbit);
        w.setTile(entrance, new Burrow(false));

        w.setNight();
        rabbit.act(w);

        assertTrue(w.contains(rabbit));
        assertFalse(w.isOnTile(rabbit));

        w.setDay();
        rabbit.act(w);

        assertTrue(w.isOnTile(rabbit));
        assertTrue(w.getSurroundingTiles(entrance).contains(w.getLocation(rabbit)));
    }

    // K1-2c
    @Test
    void rabbitSurvivesByEatingGrass() {
        World w = new World(1);
        Rabbit rabbit = rabbitWithAgeAndEnergy(0, 1);
        Grass grass = new Grass();

        w.setTile(new Location(0, 0), rabbit);
        w.setTile(new Location(0,0), grass);
        w.setDay();
        rabbit.act(w);

        assertFalse(w.contains(grass));
        assertTrue(w.contains(rabbit));

    }

    // K1-2b, K1-2c
    @Test
    void rabbitWithoutFoodDisappearsWhenItRunsOutOfEnergy() {
        World world = new World(1);
        Rabbit rabbit = rabbitWithAgeAndEnergy(0, 1);
        world.setTile(new Location(0, 0), rabbit);
        world.setDay();

        rabbit.act(world);

        assertFalse(world.contains(rabbit));
    }

    // K1-2d: Compare remaining walking turns after equal meals.
    @Test
    void youngRabbitGetsMoreEnergyFromTheSameMealThanAnOlderRabbit() {
        assertTrue(turnsSurvivedAfterEatingGrass(0) > turnsSurvivedAfterEatingGrass(7));
    }

    private int turnsSurvivedAfterEatingGrass(int age) {
        World world = new World(1);
        Location tile = new Location(0, 0);
        Rabbit rabbit = rabbitWithAgeAndEnergy(age, 1);
        world.setTile(tile, rabbit);
        world.setTile(tile, new Grass());
        rabbit.eatGrass(world);

        int turns = 0;
        while (world.contains(rabbit) && turns < 10) {
            rabbit.walk(world);
            rabbit.die(world);
            turns++;
        }
        assertFalse(world.contains(rabbit), "Rabbit must run out of energy after its meal");
        return turns;
    }

    // K1-2e
    @Test
    void neighboringRabbitsCanProduceOffspringOnAFreeTile() {
        World world = new World(2);
        Rabbit parent = rabbitWithAgeAndEnergy(3, DEFAULT_ENERGY);
        world.setTile(new Location(0, 0), parent);
        Rabbit partner = rabbitWithAgeAndEnergy(3, DEFAULT_ENERGY);
        world.setTile(new Location(1, 0), partner);
        parent.r.setSeed(2); // First nextInt(100) is 8, allowing reproduction.

        parent.mate(world);

        assertEquals(3L, world.getEntities().keySet().stream()
                .filter(Rabbit.class::isInstance).count());

        parent.r.setSeed(2);
        partner.r.setSeed(2);
        parent.mate(world);
        partner.mate(world);

        assertEquals(3L, world.getEntities().keySet().stream()
                .filter(Rabbit.class::isInstance).count());
    }

    @Test
    void youngRabbitCannotReproduceYet() {
        World world = new World(2);
        Rabbit young = new Rabbit();
        world.setTile(new Location(0, 0), young);
        world.setTile(new Location(1, 0), rabbitWithAgeAndEnergy(3, DEFAULT_ENERGY));
        young.r.setSeed(2);

        young.mate(world);

        assertEquals(2L, world.getEntities().keySet().stream()
                .filter(Rabbit.class::isInstance).count());
    }

    // K1-2f, K1-3a
    @Test
    void homelessRabbitCanDigAndAdoptABurrow() {
        World world = new World(1);
        Location tile = new Location(0, 0);
        Rabbit rabbit = new Rabbit();
        world.setTile(tile, rabbit);
        world.setDay();
        rabbit.r.setSeed(0); // First nextInt(10) is 0, allowing digging.

        rabbit.act(world);

        Burrow burrow = assertInstanceOf(Burrow.class, world.getNonBlocking(tile));
        assertSame(burrow, rabbit.getHomeBurrow());
    }

    @Test
    void rabbitGoesDirectlyToGrassOnAFreeNeighboringTile() {
        World world = new World(3);
        Location foodTile = new Location(1, 0);
        Rabbit rabbit = rabbitWithAgeAndEnergy(0, 1);
        Grass grass = new Grass();
        world.setTile(new Location(1, 1), rabbit);
        world.setTile(foodTile, grass);
        world.setDay();

        rabbit.act(world);

        assertTrue(world.contains(rabbit));
        assertEquals(foodTile, world.getLocation(rabbit));
        assertFalse(world.contains(grass));
    }

    // K1-2f, K1-2g
    @Test
    void twoRabbitsCanSleepInTheSameExistingBurrow() {
        World world = new World(2);
        Location entrance = new Location(0, 0);
        Burrow burrow = new Burrow(false);
        Rabbit first = new Rabbit();
        Rabbit second = new Rabbit();
        world.setTile(entrance, burrow);
        world.setTile(new Location(1, 0), first);
        world.setTile(new Location(0, 1), second);
        world.setNight();

        first.act(world);
        second.act(world);

        assertSame(burrow, first.getHomeBurrow());
        assertSame(burrow, second.getHomeBurrow());
        assertFalse(world.isOnTile(first));
        assertFalse(world.isOnTile(second));
        assertSame(burrow, world.getNonBlocking(entrance));
    }
}
