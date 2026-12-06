package Life;

import itumulator.world.World;
import itumulator.world.Location;
import Life.Rabbit;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RabbitTest {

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

    @Test
    void homelessRabbitFindsBurrowAtNightAndLeavesAtDay() {
        World w = new World(5);
        Rabbit rabbit = new Rabbit(0, 10, null);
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

    @Test
    void rabbitSurvivesByEatingGrass() {
        World w = new World(1);
        Rabbit rabbit = new Rabbit(0, 1, null);
        Grass grass = new Grass();

        w.setTile(new Location(0, 0), rabbit);
        w.setTile(new Location(0,0), grass);
        rabbit.act(w);

        assertFalse(w.contains(grass));
        assertTrue(w.contains(rabbit));

    }
}
