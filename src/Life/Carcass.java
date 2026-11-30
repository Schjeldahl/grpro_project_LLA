package Life;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;

import java.awt.*;

public class Carcass implements Actor, NonBlocking, DynamicDisplayInformationProvider {


    private final boolean isABigAnimal;
    int age;

    public Carcass (boolean isABigAnimal) {
        this.isABigAnimal = isABigAnimal;
    }

    @Override
    public void act(World w) {
    age();
    decompose(w);
    }


    public void age() {
        age++;
    }

    // Decomposed carcass grows fungi. true / false decides the size of the fungi
    public void decompose(World w) {
        if(age >= 5) {
            Location location = w.getLocation(this);
            w.delete(this);
            if (isABigAnimal) {
                w.setTile(location, new Fungi(true));
            } else {
                w.setTile(location, new Fungi(false));
            }
        }
    }

    public boolean isABigAnimal() {
        return isABigAnimal;
    }

    // Ændrer billedet(størrelsen) af odslet afhængigt af størrelsen på dyret der er dødt.
    @Override
    public DisplayInformation getInformation() {
        if (isABigAnimal) {
            return new DisplayInformation(Color.blue, "carcass");
        } else {
            return new DisplayInformation(Color.blue, "carcass-small");
        }
    }
}
