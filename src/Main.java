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

    /** Starter simuleringen med standardfilen eller filen angivet i første programargument.
     *
     * @param args
     * @throws FileNotFoundException
     */
    public static void main(String[] args) throws FileNotFoundException{

        int delay = 1000;
        int display_size = 1000;
        Program p;
        String inputPath = args.length == 0 ? "inputs/week-3/tf3-3ab.txt" : args[0];
        try (Scanner scanner = new Scanner(new File(inputPath))) {
            int size = Integer.parseInt(scanner.nextLine().trim());
            p = new Program(size, display_size, delay);
            loadEntities(scanner, p.getWorld());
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
        p.simulate();

    }

    /** Læser linjerne efter kortstørrelsen og placerer objekterne i verdenen.
     * Typenavne kan skrives med store og små bogstaver. Bjørne med faste
     * koordinater placeres først, så tilfældige placeringer ikke optager deres felter.
     * Hver ulvelinje opretter sin egen flok. Linjer med {@code cordyceps}
     * angiver værtsdyret før antallet.
     *
     * @param scanner
     * @param w
     */

    static void loadEntities(Scanner scanner, World w) {
        Placement placement = new Placement(w, w.getSize());
        Random r = new Random();

        List<String[]> fixedBears = new ArrayList<>();
        List<String[]> randomPlacements = new ArrayList<>();
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();

            if (line.isEmpty()) {
                continue;
            }
            String[] parts = line.split("\\s+", 3);
            if (parts.length == 3 && parts[0].equalsIgnoreCase("bear")) {
                fixedBears.add(parts);
            } else {
                randomPlacements.add(parts);
            }
        }

        fixedBears.addAll(randomPlacements);
        for (String[] parts : fixedBears) {
            String type = parts[0].toLowerCase(Locale.ROOT);
            boolean hasCordyceps = type.equals("cordyceps");
            if (hasCordyceps) {
                type = parts[1].toLowerCase(Locale.ROOT);
                if (!type.equals("rabbit") && !type.equals("wolf")) {
                    throw new IllegalArgumentException("Ukendt værtsdyr: " + type);
                }
            }
            boolean hasFungi = type.equals("carcass") && parts[1].equalsIgnoreCase("fungi");
            String amountText = parts[hasFungi || hasCordyceps ? 2 : 1];

            int amount;

            if (amountText.contains("-")) {
                String[] bounds = amountText.split("-");
                int min = Integer.parseInt(bounds[0]);
                int max = Integer.parseInt(bounds[1]);
                amount = min + r.nextInt(max - min + 1);
            } else {
                amount = Integer.parseInt(amountText);
            }
            Wolf.Pack pack = type.equals("wolf") ? new Wolf.Pack() : null;
            for (int i = 0; i < amount; i++) {
                switch (type) {
                    case "grass":
                        placement.placeNonBlocking(new Grass());
                        break;
                    case "rabbit":
                        Rabbit rabbit = new Rabbit();
                        if (hasCordyceps) {
                            rabbit.infectWithCordyceps();
                        }
                        placement.placeBlocking(rabbit);
                        break;
                    case "burrow":
                        placement.placeNonBlocking(new Burrow(false));
                        break;
                    case "wolf":
                        Wolf wolf = new Wolf(pack);
                        if (hasCordyceps) {
                            wolf.infectWithCordyceps();
                        }
                        placement.placeBlocking(wolf);
                        break;
                    case "berry":
                        placement.placeNonBlocking(new Bush());
                        break;
                    case "carcass":
                        placement.placeNonBlocking(new Carcass(true, hasFungi));
                        break;
                    case "bear":
                        if(parts.length >= 3) {
                            String coordinates = parts[2].replace("(", "").replace(")", "");
                            String[] xy = coordinates.split(",");
                            Location homeLocation = new Location(
                                    Integer.parseInt(xy[0].trim()),
                                    Integer.parseInt(xy[1].trim())
                            );
                            w.setTile(homeLocation, new Bear(homeLocation));
                        } else {
                            placement.placeBlocking(Bear::new);
                        }
                        break;
                    default:
                        throw new IllegalArgumentException("Ukendt type: " + type);
                }}
        }
    }
}
