package Life;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.NonBlocking;
import itumulator.world.World;

import java.awt.*;


public class Fungi implements Actor, NonBlocking, DynamicDisplayInformationProvider {


    private final boolean isABigAnimal;

    public Fungi (boolean isABigAnimal) {
        this.isABigAnimal = isABigAnimal;
    }

    @Override
    public void act(World w) {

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
