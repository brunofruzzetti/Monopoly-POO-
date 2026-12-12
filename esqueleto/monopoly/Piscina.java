package monopoly;

public class Piscina extends Edificio {

    public Piscina(Solar solar) {
        super(solar, solar.getDuenho(), solar.getPrecioPiscina());
    }

    @Override
    public String getTipo() {
        return "piscina";
    }
}