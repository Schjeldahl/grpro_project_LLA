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

    /** Ændrer billedet(størrelsen) af hullet afhængigt af hvem der har lavet det.
     *
     * @return om det er et lille eller stort hul
     */
    @Override
    public DisplayInformation getInformation() {
        if (madeByBigAnimal) {
            return new DisplayInformation(Color.blue, "hole");
        } else {
            return new DisplayInformation(Color.blue, "hole-small");
        }
    }

    /** En metode der fortæller om hullet er lavet af et stort dyr
     *
     * @return madeByBigAnimal
     */
    public boolean isMadeByBigAnimal() {
        return madeByBigAnimal;
    }
}


