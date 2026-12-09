package Life;
import itumulator.world.NonBlocking;
import itumulator.world.World;
import itumulator.simulator.Actor;
import itumulator.world.Location;

public class Grass  implements Actor, NonBlocking {
    private static final int DAY_GROWTH_INTERVAL = 3;

    @Override
    public void act(World w){
       grow(w);
    }

    /** Græs spreder sig om natten og med længere mellemrum om dagen.
     *
     * @param w Hvilken verden metoden arbejder i
     */
    public void grow(World w) {
        int time = w.getCurrentTime();
        if (w.isDay() && (time == 0 || time % DAY_GROWTH_INTERVAL != 0)) {
            return;
        }
        Location position = w.getLocation(this);
        for (Location tile : w.getSurroundingTiles(position)) {
            if (!w.containsNonBlocking(tile)) {
                w.setTile(tile, new Grass());
            }
        }
    }

}
