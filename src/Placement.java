import itumulator.world.Location;
import itumulator.world.NonBlocking;


import java.util.Map;
import java.util.Random;
import java.util.function.Function;

import itumulator.world.World;

public class Placement {

    private World w;
    private int size;
    Random r = new Random();

    public Placement(World w, int size){
        this.w = w;
        this.size = size;
    }

    /** Generel metode som placerer ét NonBlocking objekt - kræver derfor er for-loop for
     * for flere objekter
     * @param object fortæller metoden hvilket objekt den skal placerer
     */

    public void placeNonBlocking(NonBlocking object) {

        Location l;

        do {
            int x = r.nextInt(size);
            int y = r.nextInt(size);
            l = new Location(x, y);
        } while (w.containsNonBlocking(l));

        this.w.setTile(l, object);
    }

    /** Generel metode som placerer ét Blocking objekt - kræver derfor er for-loop for
     * flere objekter
     * @param object fortæller metoden hvilket objekt den skal placerer
     */

    public void placeBlocking(Object object) {

        Location l;

        do {
            int x = r.nextInt(size);
            int y = r.nextInt(size);
            l = new Location(x, y);
        } while (!w.isTileEmpty(l));

        this.w.setTile(l, object);
    }

    /** Placér et blocking objekt, hvor dets startplacering også gives til konstruktøren.
     *
     * @param objectFactory
     */
    public void placeBlocking(Function<Location, ?> objectFactory) {
        Location l;

        do {
            int x = r.nextInt(size);
            int y = r.nextInt(size);
            l = new Location(x, y);
        } while (!w.isTileEmpty(l));

        w.setTile(l, objectFactory.apply(l));
    }

    /** Placér et blocking objekt på en fast placering og giv placeringen til konstruktøren.
     *
     * @param l locationen der skal placeres på
     * @param objectFactory
     */
    public void placeBlocking(Location l, Function<Location, ?> objectFactory) {
        if (!w.isTileEmpty(l)) {
            throw new IllegalArgumentException("Placeringen er allerede optaget: " + l);
        }
        w.setTile(l, objectFactory.apply(l));
    }


}
