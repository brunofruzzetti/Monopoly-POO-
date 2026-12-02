package monopoly;

import java.util.ArrayList;

import partida.*;

public class Solar extends Propiedad{

    //Precios y alquileres de los edificios de un solar (Apéndice I).
    private float precioCasa;
    private float precioHotel;
    private float precioPiscina;
    private float precioPista;

    private float alquilerCasa;
    private float alquilerHotel;
    private float alquilerPiscina;
    private float alquilerPista;

    private ArrayList<Edificio> edificios; //Edificios construidos en la casilla (si es solar).

    public Solar(String nombre, int posicion, float valor, Jugador duenho,
             float impuesto, float hipoteca,
             float precioCasa, float precioHotel, float precioPiscina, float precioPista,
             float alquilerCasa, float alquilerHotel, float alquilerPiscina, float alquilerPista) {
    super(nombre, posicion, valor, duenho);
    setImpuesto(impuesto);
    setHipoteca(hipoteca);
    this.precioCasa = precioCasa;
    this.precioHotel = precioHotel;
    this.precioPiscina = precioPiscina;
    this.precioPista = precioPista;
    this.alquilerCasa = alquilerCasa;
    this.alquilerHotel = alquilerHotel;
    this.alquilerPiscina = alquilerPiscina;
    this.alquilerPista = alquilerPista;
    this.edificios = new ArrayList<>();
}

  /*  public void setDatosSolar(float hipoteca, float alquiler,
                              float precioCasa, float precioHotel, float precioPiscina, float precioPista,
                              float alquilerCasa, float alquilerHotel, float alquilerPiscina, float alquilerPista) {
        setHipoteca(hipoteca);
        setImpuesto(alquiler);
        this.precioCasa = precioCasa;
        this.precioHotel = precioHotel;
        this.precioPiscina = precioPiscina;
        this.precioPista = precioPista;
        this.alquilerCasa = alquilerCasa;
        this.alquilerHotel = alquilerHotel;
        this.alquilerPiscina = alquilerPiscina;
        this.alquilerPista = alquilerPista;
    }
*/

    public void edificar(String tipoEdificio, Jugador solicitante) {
        if (!perteneceAJugador(solicitante)) {
            System.out.println("No se puede edificar en " + getNombre() + " porque no pertenece a " + solicitante.getNombre() + ".");
            return;
        }
       if (!estaAvatar(solicitante.getAvatar())) {
            System.out.println("El avatar de " + solicitante.getNombre() + " no está en la casilla " + getNombre() + ".");
            return;
        }
        Grupo grupo = getGrupo();
        if (grupo == null || !grupo.esDuenhoGrupo(solicitante)) {
            System.out.println("No se puede edificar en " + getNombre() + " porque " + solicitante.getNombre()
                    + " no es dueño de todo el grupo " + (grupo == null ? "" : grupo.getColorGrupo()) + ".");
            return;
        }
        if (grupo.tieneHipotecadas()) {
            System.out.println("No se puede edificar en " + getNombre() + " porque hay propiedades hipotecadas en su grupo.");
            return;
        }

        int maxGrupo = grupo.getNumCasillas();
        int casas = contarEdificios("casa");
        int hoteles = contarEdificios("hotel");
        Edificio nuevo;

        switch (tipoEdificio.toLowerCase().trim()) {
            case "casa":
                if (casas >= 4 || (grupo.contarEdificios("hotel") >= maxGrupo && grupo.contarEdificios("casa") >= maxGrupo)) {
                    System.out.println("No se puede edificar ningún edificio más en esta casilla ni en el grupo al que la casilla pertenece.");
                    return;
                }
                nuevo = new Casa(this);
                break;

            case "hotel":
                if (casas < 4) {
                    System.out.println("No se puede edificar un hotel, ya que no se dispone de cuatro casas.");
                    return;
                }
                if (grupo.contarEdificios("hotel") >= maxGrupo) {
                    System.out.println("No se puede edificar ningún hotel más en esta casilla ni en el grupo al que la casilla pertenece.");
                    return;
                }
                nuevo = new Hotel(this);
                break;

            case "piscina":
                if (hoteles < 1) {
                    System.out.println("No se puede edificar una piscina, ya que no se dispone de un hotel.");
                    return;
                }
                if (casas < 2) {
                    System.out.println("No se puede edificar una piscina, ya que no se dispone de dos casas.");
                    return;
                }
                if (grupo.contarEdificios("piscina") >= maxGrupo) {
                    System.out.println("No se puede edificar ninguna piscina más en esta casilla ni en el grupo al que la casilla pertenece.");
                    return;
                }
                nuevo = new Piscina(this);
                break;

            case "pista_deporte":
                if (hoteles < 2) {
                    System.out.println("No se puede edificar una pista de deporte, ya que no se dispone de dos hoteles.");
                    return;
                }
                if (grupo.contarEdificios("pista_deporte") >= maxGrupo) {
                    System.out.println("No se puede edificar ninguna pista de deporte más en esta casilla ni en el grupo al que la casilla pertenece.");
                    return;
                }
                nuevo = new PistaDeporte(this);
                break;

            default:
                System.out.println("Tipo de edificio incorrecto. Tipos: casa, hotel, piscina, pista_deporte.");
                return;
        }

        float precio = nuevo.getCoste();
        if (solicitante.getFortuna() < precio) {
            System.out.println("La fortuna de " + solicitante.getNombre() + " no es suficiente para edificar "
                    + Edificio.conArticulo(nuevo.getTipo()) + " en la casilla " + getNombre() + ".");
            return;
        }

        // Al construir un hotel, las cuatro casas del solar se sustituyen por él.
        if (nuevo instanceof Hotel) {
            ArrayList<Edificio> quitar = new ArrayList<>();
            for (Edificio e : edificios) {
                if (e.getTipo().equals("casa")) quitar.add(e);
            }
            for (Edificio e : quitar) {
                edificios.remove(e);
                solicitante.eliminarEdificio(e);
            }
        }

        edificios.add(nuevo);
        solicitante.anhadirEdificio(nuevo);
        solicitante.sumarGastos(precio);
        solicitante.getEstadisticas().sumarDineroInvertido(precio);
        System.out.println("Se ha edificado " + Edificio.conArticulo(nuevo.getTipo()) + " en " + getNombre()
                + ". La fortuna de " + solicitante.getNombre() + " se reduce en " + formato(precio) + "€.");
    }

@Override
    public float valor() {
        int nCasas = contarEdificios("casa");
        int nHoteles = contarEdificios("hotel");
        int nPiscinas = contarEdificios("piscina");
        int nPistas = contarEdificios("pista_deporte");

        if (nCasas == 0 && nHoteles == 0 && nPiscinas == 0 && nPistas == 0) {
            float base = getImpuesto();
            if (getGrupo() != null && getDuenho() != null && getGrupo().esDuenhoGrupo(getDuenho())) {
                return base * 2;
            }
            return base;
        }

        float total = 0;
        if (nCasas == 1) total += this.alquilerCasa;
        else if (nCasas == 2) total += this.alquilerCasa * 3;
        else if (nCasas == 3) total += this.alquilerCasa * 7.5f;
        else if (nCasas >= 4) total += this.alquilerCasa * 9;

        total += nHoteles * this.alquilerHotel;
        total += nPiscinas * this.alquilerPiscina;
        total += nPistas * this.alquilerPista;
        return total;
    }

    @Override 
    public boolean alquiler() {
        return cobrarAlquilerA((getJugadorActual()), valor());
    }

    @Override 
    public void hipotecarCasilla(Jugador jugador) {
        if (!this.edificios.isEmpty()){
            System.out.println(jugador.getNombre() + " no puede hipotecar " + getNombre() + "sin antes vender todos sus edificios");
            return;
        }
        super.hipotecarCasilla(jugador);
    }
}
