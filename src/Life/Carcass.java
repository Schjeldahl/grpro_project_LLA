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
    private boolean hasFungi;
    private int age;
    private int energy;

    public Carcass (boolean isABigAnimal, boolean hasFungi) {
        this.isABigAnimal = isABigAnimal;
        this.hasFungi = hasFungi;

        if (isABigAnimal) {
            this.energy = 10;
        } else {
            this.energy = 6;
        }
    }

    @Override
    public void act(World w) {
    age();
    decompose(w);
    }
    /** Øger ådslets alder. Ådsler med svamp ældes dobbelt så hurtigt. */
    public void age() {
        age++;
        if (hasFungi) {
            age++;
        }
    }


    public int getEnergy() {
        return energy;
    }
    // The animal that eats the carcass decides how much of the energy it eats.
    public void eatenCarcass(int eaten) {
        energy = energy - eaten;
    }

    public void growFungi() {
        hasFungi = true;
    }

    public boolean hasFungi() {
        return hasFungi;
    }

    // Decomposed carcass can grow fungi if there already is fungus in the body. true / false decides the size of the fungi
    /**
     * Fjerner ådslet, når det er nedbrudt eller spist op.
     * Et nedbrudt, inficeret ådsel med kød tilbage efterlader en svamp.
     */
    public void decompose(World w) {
        if (age > 6 || energy <= 0) {
            Location location = w.getLocation(this);
            w.delete(this);
            if (hasFungi && energy > 0) {
                if (isABigAnimal) {
                    w.setTile(location, new Fungi(true));
                } else {
                    w.setTile(location, new Fungi(false));
                }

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
