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
        Scanner scanner = new Scanner(new File("inputs/week-2/tf2-4.txt"));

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

            String[] parts = line.trim().split("\s+");
            String type = parts[0];
            String amountText = null;
            boolean hasFungi = false;

            if(type.equals("Carcass") && parts.length >= 3) {
                if(parts[1].equals("fungi")) {
                    amountText = parts[2];
                    hasFungi = true;
                }
            } else {
                amountText = parts[1];
            }

            int amount;

            if (amountText.contains("-")) {
                String[] bounds = amountText.split("-");
                int min = Integer.parseInt(bounds[0]);
                int max = Integer.parseInt(bounds[1]);
                amount = min + r.nextInt(max - min + 1);
            } else {
                amount = Integer.parseInt(amountText);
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
                    case "Carcass":
                        placement.placeNonBlocking(new Carcass(true, hasFungi));
                        break;
                    case "bear":
                        if(parts.length >= 3) {
                            String coordinates = parts[2].replace("(", "").replace(")", "");
                            String[] xy = coordinates.split(",");
                            Location homeLocation = new Location(
                                    Integer.parseInt(xy[0]),
                                    Integer.parseInt(xy[1])
                            );
                            w.setTile(homeLocation, new Bear(homeLocation));
                            break;
                        }
                    default:
                        throw new IllegalArgumentException("Ukendt type: " + type);
                }}
        }

        // Her bestemmes der hvordan de forskelloige dyr og planter skal se ud. De skal vises med billede eller med back-up-farve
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