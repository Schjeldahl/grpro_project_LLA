package Life;

import itumulator.world.Location;
import itumulator.world.World;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


public class CarcassTest {

    /**
     * K3-1a. Opret ådsler, som placeres på kortet når input filerne beskriver dette.
     *
     *
     * - K3-1b. Når dyr dør nu, skal de efterlade et ådsel. Ådsler kan spises ligesom dyr kunne tidligere, dog afhænger mængden af ’kød’ af hvor stort dyret der døde er. Således spises dyr ikke direkte længere når det slås ihjel, i stedet spises ådslet. Alle dyr som er kødædende spiser ådsler.
     * - K3-1c. Ådsler bliver dårligere med tiden og nedbrydes helt – selvom det ikke er spist op (altså forsvinder det)! Det forsvinder naturligvis også hvis det hele er spist.
     * - K3-2a. Udover at ådsler nedbrydes, så hjælper svampene1 til. Således kan der opstå svampe I et ådsel2. Dette kan ikke ses på selve kortet, men svampen lever I selve ådslet. Når ådslet er nedbrudt (og forsvinder), kan den ses som en svamp placeret på kortet, der hvor ådslet lå3. For at læse inputfilerne skal du sikre dig, at et ådsel kan indlæses med svamp.
     */

    // K3-1b
    @Test
    void deadAnimalsLeaveCarcassesWithMeatDependingOnTheirSize() {
        World world = new World(2);
        Location rabbitTile = new Location(0, 0);
        Location wolfTile = new Location(1, 0);
        Rabbit rabbit = new Rabbit(0, 10, null);
        Wolf wolf = new Wolf();
        world.setTile(rabbitTile, rabbit);
        world.setTile(wolfTile, wolf);

        rabbit.kill(world);
        wolf.kill(world);

        assertFalse(world.contains(rabbit));
        assertFalse(world.contains(wolf));
        Carcass small = assertInstanceOf(Carcass.class, world.getNonBlocking(rabbitTile));
        Carcass large = assertInstanceOf(Carcass.class, world.getNonBlocking(wolfTile));
        assertTrue(large.getEnergy() > small.getEnergy());
    }

    // K3-1c
    @Test
    void uneatenCarcassEventuallyDecomposes() {
        World world = new World(1);
        Location tile = new Location(0, 0);
        Carcass carcass = new Carcass(true, false);
        world.setTile(tile, carcass);

        for (int turn = 0; turn < 7 && world.contains(carcass); turn++) {
            carcass.act(world);
        }

        assertFalse(world.contains(carcass));
        assertNull(world.getNonBlocking(tile));
    }

    @Test
    void fullyEatenCarcassDisappearsOnItsNextTurn() {
        World world = new World(1);
        Location tile = new Location(0, 0);
        Carcass carcass = new Carcass(false, false);
        world.setTile(tile, carcass);

        carcass.eatenCarcass(carcass.getEnergy());
        carcass.act(world);

        assertFalse(world.contains(carcass));
        assertNull(world.getNonBlocking(tile));
    }

    // K3-2a
    @Test
    void fungusBecomesVisibleWhenItsCarcassDecomposes() {
        World world = new World(1);
        Location tile = new Location(0, 0);
        Carcass carcass = new Carcass(true, true);
        world.setTile(tile, carcass);
        assertSame(carcass, world.getNonBlocking(tile));

        for (int turn = 0; turn < 7 && world.contains(carcass); turn++) {
            carcass.act(world);
        }

        assertFalse(world.contains(carcass));
        assertInstanceOf(Fungi.class, world.getNonBlocking(tile));
    }
    @Test
    void fungusSpeedsUpCarcassDecomposition() {
        World world = new World(2);
        Location infectedTile = new Location(0, 0);
        Carcass infected = new Carcass(false, true);
        Carcass plain = new Carcass(false, false);
        world.setTile(infectedTile, infected);
        world.setTile(new Location(1, 0), plain);

        for (int turn = 0; turn < 7 && world.contains(infected); turn++) {
            infected.act(world);
            plain.act(world);
        }

        assertFalse(world.contains(infected));
        assertTrue(world.contains(plain));
        assertInstanceOf(Fungi.class, world.getNonBlocking(infectedTile));
    }
}
