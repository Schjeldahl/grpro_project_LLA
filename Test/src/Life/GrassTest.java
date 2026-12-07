package Life;

import itumulator.world.Location;
import itumulator.world.World;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


public class GrassTest {

    /** - K1-1a. Græs kan blive plantet når input filerne beskriver dette. Græs skal blot tilfældigt
     placeres.
     - K1-1b. Græs kan sprede sig.
     - k1-1c. Dyr kan stå på græs uden der sker noget med græsset (Her kan interfacet
     NonBlocking udnyttes).

     *
     */

    // K1-1b
    @Test
    void grassSpreadsToAnEmptyNeighborAtNight() {
        World world = new World(2);
        Location start = new Location(0, 0);
        Location neighbor = new Location(1, 0);
        Grass grass = new Grass();
        world.setTile(start, grass);
        world.setCurrentLocation(start);
        world.setNight();

        grass.act(world);

        assertInstanceOf(Grass.class, world.getNonBlocking(neighbor));
    }

    @Test
    void grassDoesNotSpreadOnEveryDaytimeTurn() {
        World world = new World(2);
        Location start = new Location(0, 0);
        Grass grass = new Grass();
        world.setTile(start, grass);
        world.setCurrentLocation(start);
        world.setDay();

        grass.act(world);

        assertNull(world.getNonBlocking(new Location(1, 0)));
    }

    @Test
    void grassCanSpreadDuringTheDay() {
        World world = new World(2);
        Grass grass = new Grass();
        world.setTile(new Location(0, 0), grass);
        world.setDay();
        for (int turn = 0; turn < 3; turn++) {
            world.step();
        }
        assertTrue(world.isDay());

        grass.act(world);

        assertInstanceOf(Grass.class, world.getNonBlocking(new Location(1, 0)));
    }
}
