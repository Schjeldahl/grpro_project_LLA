package Life;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.NonBlocking;
import itumulator.world.World;

import java.awt.*;

public class Bush implements Actor, NonBlocking, DynamicDisplayInformationProvider {


   private boolean hasBerries = false;
   private int age = 0;


    @Override
    public void act(World w) {
    age();
    growBerries();
    }

    public void age() {
        age++;
    }

    public boolean hasBerries() {
        return hasBerries;
    }


    public void eatenBerries() {
        age = 0;
        hasBerries = false;
    }

    public void growBerries() {
        if (age >= 3) {
            hasBerries = true;
        }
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
