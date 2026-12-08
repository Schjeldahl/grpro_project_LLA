package Life;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.NonBlocking;
import itumulator.world.World;

import java.awt.*;

public class Burrow implements Actor, NonBlocking, DynamicDisplayInformationProvider {


    private final boolean madeByBigAnimal;

    public Burrow(boolean madeByBigAnimal) {
        this.madeByBigAnimal = madeByBigAnimal;
    }

    @Override
    public void act(World w) {

    }

    // Ændrer billedet(størrelsen) af hullet afhængigt af hvem der har lavet det.
    @Override
    public DisplayInformation getInformation() {
        if (madeByBigAnimal) {
            return new DisplayInformation(Color.blue, "hole");
        } else {
            return new DisplayInformation(Color.blue, "hole-small");
        }
    }

    public boolean isMadeByBigAnimal() {
        return madeByBigAnimal;
    }
}


