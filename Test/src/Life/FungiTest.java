package Life;

import itumulator.world.Location;
import itumulator.world.World;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;


public class FungiTest {

    /**
     * K3-2b. Svampe kan kun overleve, hvis der er andre ådsler den kan sprede sig til i nærheden. Er dette ikke tilfældet, vil svampen også dø efter lidt tid. Desto større ådslet er, desto længere vil svampen leve efter ådslet er væk. Da svampen kan udsende sporer, kan den række lidt længere end kun de omkringliggende pladser.
     */

    // K3-2b
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void sporesReachACarcassTwoTilesAway(boolean occupiedByAnimal) {
        World world = new World(3);
        Location target = new Location(2, 0);
        Fungi fungus = new Fungi(false);
        Carcass carcass = new Carcass(false, false);
        world.setTile(new Location(0, 0), fungus);
        world.setTile(target, carcass);
        if (occupiedByAnimal) {
            world.setTile(target, new Wolf());
        }
        world.setNight();

        fungus.act(world);

        assertTrue(carcass.hasFungi());
    }
    @Test
    void fungusLivesLongerAfterSpreadingToANewCarcass() {
        World world = new World(3);
        Location target = new Location(2, 0);
        Fungi fungus = new Fungi(false);
        Carcass carcass = new Carcass(false, false);
        world.setTile(new Location(0, 0), fungus);
        world.setNight();
        for (int turn = 0; turn < 6; turn++) {
            fungus.act(world);
        }

        world.setTile(target, carcass);
        fungus.act(world);

        assertTrue(carcass.hasFungi());
        assertTrue(world.contains(fungus));
        for (int turn = 0; turn < 6; turn++) {
            fungus.act(world);
        }
        assertFalse(world.contains(fungus));
    }

    @Test
    void fungusDiesWithoutOtherCarcassesAndLargeFungusLastsLonger() {
        World world = new World(2);
        Fungi small = new Fungi(false);
        Fungi large = new Fungi(true);
        world.setTile(new Location(0, 0), small);
        world.setTile(new Location(1, 0), large);
        world.setNight();

        for (int turn = 0; turn < 7 && world.contains(small); turn++) {
            small.act(world);
            large.act(world);
        }

        assertFalse(world.contains(small));
        assertTrue(world.contains(large));

        for (int turn = 0; turn < 11 && world.contains(large); turn++) {
            large.act(world);
        }
        assertFalse(world.contains(large));
    }
}
