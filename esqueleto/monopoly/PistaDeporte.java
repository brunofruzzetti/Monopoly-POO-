package monopoly;

public class PistaDeporte extends Edificio {

    public PistaDeporte(Solar solar) {
        super(solar, solar.getDuenho(), solar.getPrecioPista());
    }

    @Override
    public String getTipo() {
        return "pista_deporte";
    }
}