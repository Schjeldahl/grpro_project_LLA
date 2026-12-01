package Life;
import itumulator.world.World;
import itumulator.world.Location;


public class Wolf extends Animals{
    public Wolf(){

        super(0, 100, null);
    }

    @Override
    public void act(World w){
        digHole(w);
        walk(w);
        eat(w);
        die(w);
    }

// Ulvene graver et hul når de bliver sat på kortet. Det bliver deres hjem.
public void digHole(World w) {
        if (hasHomeBurrow(w)) {
            return;
        }

        Location location = w.getLocation(this);
        Burrow burrow = new Burrow(true); // true giver ulvehullets udseende

        w.setTile(location, burrow);
        super.setHomeBurrow(burrow);
    }

    public void eat(World w) {
        if (w.getNonBlocking(w.getLocation(this)) instanceof Carcass carcass) {

            int maxMeal = 0;


            if (getAge() <= 6) {
                maxMeal = 3;
            } else if (getAge() <= 10) {
                maxMeal = 2;
            }

            // Ulven kan ikke spise mere energi end ådslet har. Herefter får ulven energi og ådslet mister energi.
            int foodEnergy = Math.min(maxMeal, carcass.getEnergy());

            if (foodEnergy > 0) {
                carcass.eatenCarcass(foodEnergy);
                gainEnergy(foodEnergy);
            }

        }
    }

}

