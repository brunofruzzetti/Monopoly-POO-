package monopoly;

/*
 * Nivel 2. El jugador no tiene dinero suficiente para realizar la acción.
 * Si el pago es obligatorio (no es una acción voluntaria del jugador), el bucle principal
 * marca al jugador como no solvente: no podrá acabar el turno hasta que pueda pagar.
 */
public class SaldoInsuficienteException extends MonopolyException {
    private final boolean obligatorio;

    //Pago voluntario (comprar, edificar, deshipotecar...): solo se informa del error.
    public SaldoInsuficienteException(String mensaje) {
        this(mensaje, false);
    }

    public SaldoInsuficienteException(String mensaje, boolean obligatorio) {
        super(mensaje);
        this.obligatorio = obligatorio;
    }

    public boolean esObligatorio() {
        return obligatorio;
    }
}
