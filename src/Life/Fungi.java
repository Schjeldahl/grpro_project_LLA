package Life;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;


public class Fungi implements Actor, NonBlocking, DynamicDisplayInformationProvider {


    private final boolean isABigAnimal;

    public Fungi (boolean isABigAnimal) {
        this.isABigAnimal = isABigAnimal;
    }

    @Override
    public void act(World w) {
        grow(w);
    }

    // Fungi spreads to tiles up to 2 radius away.
    public void grow(World w) {
        if(w.isNight()) {
            Set<Location> neighbours = w.getSurroundingTiles(2);
            List<Location> list = new ArrayList<>(neighbours);
            if(!list.isEmpty()) {
                for (Location l : list) {
                    if(!w.containsNonBlocking(l)) {
                        w.setTile(l, new Fungi(isABigAnimal()));
                    }

                }
            }
        }
    }

    public boolean isABigAnimal() {
        return isABigAnimal;
    }

    // Ændrer billedet(størrelsen) af svampen afhængigt af størrelsen på dyret der er dødt.
    @Override
    public DisplayInformation getInformation() {
        if (isABigAnimal) {
            return new DisplayInformation(Color.orange, "fungi");
        } else {
            return new DisplayInformation(Color.orange, "fungi-small");
        }
    }
}
