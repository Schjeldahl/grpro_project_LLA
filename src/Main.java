import java.awt.Color;
import java.util.*;

import Life.*;
import itumulator.executable.DisplayInformation;
import itumulator.executable.Program;
import itumulator.world.World;
import itumulator.world.Location;
import java.util.Scanner;
import java.io.File;
import java.io.FileNotFoundException;

public class Main {

    public static void main(String[] args) throws FileNotFoundException{

        // Aflæsning af fil og oprettelse af verden med størrelse bestet af fil.
        Scanner scanner = new Scanner(new File("inputs/week-2/tf2-2.txt"));

        int size = Integer.parseInt(scanner.nextLine().trim());
        int delay = 1000;
        int display_size = 1000;
        Random r = new Random();
        Program p = new Program(size, display_size, delay);
        World w = p.getWorld();
        Placement placement = new Placement(w, size);

        //Indlæsning og placering af objekter (se evt. Placement.java)
        //Scanneren læser næste linje i filen og opdeler den i typen af dyr/organisme og hvor mange der er, og om der følger koordinater med
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();

            if (line.isEmpty()) {
                continue;
            }

            String[] parts = line.trim().split("\\s+");
            String type = parts[0];
            String amountText = parts[1];
            int amount;

            if (amountText.contains("-")) {
                String[] bounds = amountText.split("-");
                int min = Integer.parseInt(bounds[0]);
                int max = Integer.parseInt(bounds[1]);
                amount = min + r.nextInt(max - min + 1);
            } else {
                amount = Integer.parseInt(amountText);
            }

            Location bearHomeLocation = null;
            if (type.equals("bear") && parts.length >= 3) {
                String coordinates = parts[2].replace("(", "").replace(")", "");
                String[] xy = coordinates.split(",");
                if (xy.length != 2) {
                    throw new IllegalArgumentException("Ugyldige bjørnekoordinater: " + parts[2]);
                }
                bearHomeLocation = new Location(
                        Integer.parseInt(xy[0]),
                        Integer.parseInt(xy[1])
                );
            }


            for (int i = 0; i < amount; i++) {
                switch (type) {
                    case "grass":
                        placement.placeNonBlocking(new Grass());
                        break;
                    case "rabbit":
                        placement.placeBlocking(new Rabbit(0, 6, null));
                        break;
                    case "burrow":
                        placement.placeNonBlocking(new Burrow(false));
                        break;
                    case "wolf":
                        placement.placeBlocking(new Wolf());
                        break;
                    case "berry":
                        placement.placeNonBlocking(new Bush());
                        break;
                    case "bear":
                        if (parts.length >= 3 && i == 0) {
                            String coordinates = parts[2].replace("(", "").replace(")", "");
                            String[] xy = coordinates.split(",");
                            Location homeLocation = new Location(
                                    Integer.parseInt(xy[0]),
                                    Integer.parseInt(xy[1])
                            );
                            placement.placeBlocking(homeLocation, Bear::new);
                        } else {
                            placement.placeBlocking(Bear::new);
                        }
                        break;
                    default:
                        throw new IllegalArgumentException("Ukendt type: " + type);
                }}
        }

        // Her bestemmes der hvordan de forskellige dyr og planter skal se ud. De skal vises med billede eller med back-up-farve
        DisplayInformation grass = new DisplayInformation(Color.green, "grass");
        p.setDisplayInformation(Grass.class, grass);
        DisplayInformation rabbit = new DisplayInformation(Color.black, "rabbit-small");
        p.setDisplayInformation(Rabbit.class, rabbit);
        DisplayInformation wolf = new DisplayInformation(Color.gray, "wolf");
        p.setDisplayInformation(Wolf.class, wolf);
        DisplayInformation bear = new DisplayInformation(Color.yellow, "bear");
        p.setDisplayInformation(Bear.class, bear);



        p.show();
        for (int i = 0; i < 200; i++) {
            p.simulate();
        }

    }
}
