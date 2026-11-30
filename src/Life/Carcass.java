package Life;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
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
