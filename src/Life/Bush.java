package Life;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.NonBlocking;
import itumulator.world.World;

import java.awt.*;

public class Bush implements Actor, NonBlocking, DynamicDisplayInformationProvider {


    private final boolean hasBerries;

    public Bush(boolean hasBerries) {
        this.hasBerries = hasBerries;
    }

    @Override
    public void act(World w) {

    }

    // Ændrer billedet af hullet afhængigt af om der er bær på eller ikke.
    @Override
    public DisplayInformation getInformation() {
        if (hasBerries) {
            return new DisplayInformation(Color.magenta, "bush-berries");
        } else {
            return new DisplayInformation(Color.magenta, "bush");
        }
    }
}
