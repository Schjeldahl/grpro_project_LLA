package Life;

import itumulator.world.Location;
import itumulator.world.World;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


public class BushTest {

    /**
     *
     */

    // K2-6a
    @Test
    void berriesTakeTimeToGrowBackAfterBeingEaten() {
        World world = new World(1);
        Bush bush = new Bush();
        world.setTile(new Location(0, 0), bush);
        for (int turn = 0; turn < 3; turn++) {
            bush.act(world);
        }
        assertTrue(bush.hasBerries());

        bush.eatenBerries();
        bush.act(world);

        assertFalse(bush.hasBerries(), "Berries should not grow back immediately");
        bush.act(world);
        bush.act(world);
        assertTrue(bush.hasBerries());
    }
}
