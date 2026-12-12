package monopoly;

public class Casa extends Edificio {

    public Casa(Solar solar) {
        super(solar, solar.getDuenho(), solar.getPrecioCasa());
    }

    @Override
    public String getTipo() {
        return "casa";
    }
}