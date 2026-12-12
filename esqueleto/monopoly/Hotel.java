package monopoly;

public class Hotel extends Edificio {

    public Hotel(Solar solar) {
        super(solar, solar.getDuenho(), solar.getPrecioHotel());
    }

    @Override
    public String getTipo() {
        return "hotel";
    }
}