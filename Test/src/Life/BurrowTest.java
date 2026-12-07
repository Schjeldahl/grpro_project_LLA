package Life;

import itumulator.world.Location;
import itumulator.world.World;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


public class BurrowTest {

    /**
     *- K1-3a. Huller kan enten blive indsat når input filerne beskriver dette, eller graves af
     * kaniner. Huller bliver tilfældigt placeret når de indgår i en input fil.
     * - K1-3b. Dyr kan stå på et kaninhul uden der sker noget.
     * K2-3a. Ulve og deres flok, tilhører en ulvehule, det er også her de formerer sig. Ulve
     * ’bygger’ selv deres huler. Møder en ulv en ulv fra en anden flok, kæmper de mod
     * hinanden.(se også WolfTest)
     */

    // K1-3b
    @Test
    void anAnimalCanStandOnAnUndamagedRabbitBurrow() {
        World world = new World(1);
        Location tile = new Location(0, 0);
        Burrow burrow = new Burrow(false);
        Rabbit rabbit = new Rabbit(0, 10, null);
        world.setTile(tile, burrow);

        world.setTile(tile, rabbit);

        assertSame(rabbit, world.getTile(tile));
        assertSame(burrow, world.getNonBlocking(tile));
    }
}
