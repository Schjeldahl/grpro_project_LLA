package Life;
import itumulator.world.World;
import itumulator.world.Location;


public class Wolf extends Animals{
    public Wolf(){

        super(0, 100, null);
    }

    @Override
    public void act(World w){
digHole(w);
        walk(w);
    }

// Ulvene graver et hul når de bliver sat på kortet. Det bliver deres hjem.
public void digHole(World w) {
        if (hasHomeBurrow(w)) {
            return;
        }

        Location location = w.getLocation(this);
        Burrow burrow = new Burrow(true); // true giver ulvehullets udseende

        w.setTile(location, burrow);
        super.setHomeBurrow(burrow);
    }
}

