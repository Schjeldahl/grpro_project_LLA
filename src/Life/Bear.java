package Life;
import itumulator.world.Location;
import itumulator.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Bear extends Animals{

    private Location homeLocation;

    public Bear(Location homeLocation){
        if (homeLocation == null) {
        throw new IllegalArgumentException("Bjørn mangler koordinater");
        }

        super(0, 100, null);
        this.homeLocation = homeLocation;
    }

    @Override
    public void act(World w){
        walk(w);
        age();
        mate(w);
        eat(w);
        die(w);
    }

    public void mate(World w) {
        for (Location neighbour : w.getSurroundingTiles(w.getLocation(this))) {
            Set<Location> empty = w.getEmptySurroundingTiles(w.getLocation(this));
            List<Location> list = new ArrayList<>(empty);
            if (w.getTile(neighbour) instanceof Bear) {
                if (!list.isEmpty() && super.getAge()>=5) {
                    Location l = list.get(r.nextInt(list.size()));
                    w.setTile(l, new Bear(l));
                }
            }
        }
    }

    // Bjørnen kan kun bevæge sig rundt indenfor sin hjemmebase.
   @Override
    public void walk(World w) {
        Set<Location> homeArea = w.getSurroundingTiles(homeLocation, 2);
        Set<Location> emptyNeighbours =
                w.getEmptySurroundingTiles(w.getLocation(this));

        homeArea.retainAll(emptyNeighbours);

        if (!homeArea.isEmpty()) {
            List<Location> possibleMoves = new ArrayList<>(homeArea);
            Location next = possibleMoves.get(r.nextInt(possibleMoves.size()));
            w.move(this, next);
        }

        super.gainEnergy(-1);
    }

    public void eat(World w) {
        if (w.getNonBlocking(w.getLocation(this)) instanceof Bush bush) {
            if (bush.hasBerries()) {
                bush.eatenBerries();
                gainEnergy(3);

            }
        }
        //if (w.getBlocking(w.getLocation(this)) instanceof Wolf || instanceof Rabbit) { }
    }
}
