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

    /** en metode der øger alderen på busken
     *
     */
    public void age() {
        age++;
    }

    /** en metode der checker om busken har bær
     *
     * @return om busken har bær
     */
    public boolean hasBerries() {
        return hasBerries;
    }

    /** en metode der resetter busken når bærrene er blevet spist
     *
     */
    public void eatenBerries() {
        age = 0;
        hasBerries = false;
    }

    /** en metode der gror bær efter den er nådet den rigtige alder
     *
     */
    public void growBerries() {
        if (age >= 3) {
            hasBerries = true;
        }
    }


    /** Ændrer billedet af hullet afhængigt af om der er bær på eller ikke.
     *
     * @return den rigtige display information
     */
    @Override
    public DisplayInformation getInformation() {
        if (hasBerries) {
            return new DisplayInformation(Color.magenta, "bush-berries");
        } else {
            return new DisplayInformation(Color.magenta, "bush");
        }
    }
}
