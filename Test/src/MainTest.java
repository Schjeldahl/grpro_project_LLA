import Life.Animals;
import Life.Bear;
import Life.Burrow;
import Life.Carcass;
import Life.Wolf;
import itumulator.world.Location;
import itumulator.world.World;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MainTest {

    // K2-4a: En bjørn placeres på koordinaterne fra input.
    @Test
    void placesBearAtCoordinatesFromInput() {
        try (Scanner input = new Scanner("Bear 1 (3,5)\n")) {
            World w = new World(7);

            Main.loadEntities(input, w);

            assertInstanceOf(Bear.class, w.getTile(new Location(3, 5)));
        }
    }

    @Test
    void randomAnimalsLeaveRoomForABearWithFixedCoordinates() {
        World world = new World(2);

        loadLine(world, "Rabbit 3\nBear 1 (0, 0)");

        assertInstanceOf(Bear.class, world.getTile(new Location(0, 0)));
        assertEquals(4, world.getEntities().size());
    }

    // K1-1a, K1-2a, K1-3a, K2-1a, K3-1a
    @ParameterizedTest
    @CsvSource({
            "grass, Grass",
            "rabbit, Rabbit",
            "burrow, Burrow",
            "wolf, Wolf",
            "Carcass, Carcass",
            "carcass, Carcass"
    })
    void inputPlacesTheRequestedNumberOfObjects(String inputType, String expectedType) {
        World world = new World(4);

        loadLine(world, inputType + " 2");

        long placed = world.getEntities().entrySet().stream()
                .filter(entry -> entry.getValue() != null)
                .filter(entry -> entry.getKey().getClass().getSimpleName().equals(expectedType))
                .count();
        assertEquals(2L, placed);
    }

    // K2-4a: Some supplied input files omit the coordinates.
    @Test
    void inputCanPlaceABearWithoutExplicitCoordinates() {
        World world = new World(4);

        loadLine(world, "Bear 1");

        assertEquals(1L, world.getEntities().entrySet().stream()
                .filter(entry -> entry.getValue() != null && entry.getKey() instanceof Bear)
                .count());
    }

    // K2-2a, K2-3a
    @Test
    void wolvesFromTheSameInputLineShareOneDen() {
        World world = new World(3);
        loadLine(world, "wolf 2");
        List<Wolf> wolves = world.getEntities().keySet().stream()
                .filter(Wolf.class::isInstance)
                .map(Wolf.class::cast)
                .toList();
        assertEquals(2, wolves.size());

        for (Wolf wolf : wolves) {
            wolf.digHole(world);
        }

        assertEquals(1L, world.getEntities().keySet().stream()
                .filter(Burrow.class::isInstance).count());
    }
    @Test
    void wolvesFromDifferentInputLinesBuildSeparateDens() {
        World world = new World(3);
        loadLine(world, "wolf 1\nwolf 1");

        for (Object entity : world.getEntities().keySet()) {
            if (entity instanceof Wolf wolf) {
                wolf.digHole(world);
            }
        }

        assertEquals(2L, world.getEntities().keySet().stream()
                .filter(Burrow.class::isInstance).count());
    }

    // K3-2a: Format used in inputs/week-3/t3-2ab.txt.
    @Test
    void inputCanPlaceACarcassThatContainsFungus() {
        World world = new World(4);

        loadLine(world, "Carcass Fungi 1");

        List<Carcass> carcasses = world.getEntities().entrySet().stream()
                .filter(entry -> entry.getValue() != null)
                .map(entry -> entry.getKey())
                .filter(Carcass.class::isInstance)
                .map(Carcass.class::cast)
                .toList();
        assertEquals(1, carcasses.size());
        assertTrue(carcasses.get(0).hasFungi());
    }

    private void loadLine(World world, String line) {
        try (Scanner input = new Scanner(line)) {
            Main.loadEntities(input, world);
        }
    }
    @ParameterizedTest
    @CsvSource({"Rabbit, Rabbit", "WOLF, Wolf"})
    void inputPlacesAnimalsInfectedWithCordyceps(String inputType, String expectedType) {
        World world = new World(4);
        loadLine(world, inputType + " 1\nCordyceps " + inputType + " 2");

        List<Animals> animals = world.getEntities().keySet().stream()
                .filter(Animals.class::isInstance)
                .map(Animals.class::cast)
                .toList();

        assertEquals(3, animals.size());
        assertTrue(animals.stream().allMatch(animal -> animal.getClass().getSimpleName().equals(expectedType)));
        assertEquals(2L, animals.stream().filter(Animals::hasCordyceps).count());
    }
}
