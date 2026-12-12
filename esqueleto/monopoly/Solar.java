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

    public float getPrecioCasa() { 
        return precioCasa;
    }
    public float getPrecioHotel() { 
        return precioHotel;
    }
    public float getPrecioPiscina() { 
        return precioPiscina;
    }
    public float getPrecioPista() { 
        return precioPista;
    }
    public ArrayList<Edificio> getEdificios() { 
        return edificios;
    }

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

    @Override
    public String infoCasilla() {
        String propietario = (getDuenho() == null) ? "-" : getDuenho().getNombre();
        return "{\n"
                + "  tipo: solar,\n"
                + "  grupo: " + (getGrupo() != null ? getGrupo().getColorGrupo() : "-") + ",\n"
                + "  propietario: " + propietario + ",\n"
                + "  valor: " + formato(getValor()) + ",\n"
                + "  alquiler: " + formato(getImpuesto()) + ",\n"
                + "  valor hotel: " + formato(this.precioHotel) + ",\n"
                + "  valor casa: " + formato(this.precioCasa) + ",\n"
                + "  valor piscina: " + formato(this.precioPiscina) + ",\n"
                + "  valor pista de deporte: " + formato(this.precioPista) + ",\n"
                + "  alquiler casa: " + formato(this.alquilerCasa) + ",\n"
                + "  alquiler hotel: " + formato(this.alquilerHotel) + ",\n"
                + "  alquiler piscina: " + formato(this.alquilerPiscina) + ",\n"
                + "  alquiler pista de deporte: " + formato(this.alquilerPista) + "\n"
                + "}";
    }

    /*Método para construir un edificio en la casilla. Parámetros:
     * - Tipo de edificio (casa, hotel, piscina o pista_deporte).
     * - Jugador que solicita la construcción (su avatar debe estar en la casilla).
     * Reglas: el jugador debe ser dueño de todo el grupo; hotel requiere 4 casas (que se sustituyen),
     * piscina un hotel y dos casas, pista de deporte dos hoteles. En un grupo de N solares
     * no puede haber más de N edificios de cada tipo (las casas solo se limitan a N cuando ya hay N hoteles).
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

    public void venderEdificios(String tipoEdificio, int cantidad, Jugador solicitante) {
        if (!perteneceAJugador(solicitante)) {
            System.out.println("No se puede vender " + tipoEdificio + " en " + getNombre() + ". No pertenece a " + solicitante.getNombre() + ".");
            return;
        }
        String tipo = tipoEdificio.toLowerCase().trim();
        int disponibles = contarEdificios(tipo);
        if (disponibles == 0) {
            System.out.println("No se puede vender " + tipo + " en " + getNombre() + ". No hay ningún edificio de ese tipo.");
            return;
        }
        if (disponibles < cantidad) {
            System.out.println("Solamente se pueden vender " + disponibles + " " + tipo + "(s) en " + getNombre() + ".");
            return;
        }

        int vendidos = 0;
        float dineroRecibido = 0;
        for (int i = this.edificios.size() - 1; i >= 0 && vendidos < cantidad; i--) {
            Edificio e = this.edificios.get(i);
            if (e.getTipo().equals(tipo)) {
                dineroRecibido += e.getValorVenta();
                this.edificios.remove(i);
                solicitante.eliminarEdificio(e);
                vendidos++;
            }
        }

        solicitante.sumarFortuna(dineroRecibido);
        System.out.println(solicitante.getNombre() + " ha vendido " + vendidos + " " + tipo + "(s) en " + getNombre()
                + ", recibiendo " + formato(dineroRecibido) + "€. En la propiedad queda(n) "
                + contarEdificios(tipo) + " " + tipo + "(s).");
    }
    
    //Devuelve el número de edificios de un tipo (casa, hotel, piscina o pista_deporte) construidos en la casilla.
    public int contarEdificios(String tipo) {
        int contador = 0;
        for (Edificio e : this.edificios) {
            if (e.getTipo().equalsIgnoreCase(tipo)) {
                contador++;
            }
        }
        return contador;
    }

    public String infoEdificios() {
        String lista = "[";
        for (int i = 0; i < edificios.size(); i++) {
            lista += edificios.get(i).getId() + (i < edificios.size() - 1 ? ", " : "");
        }
        lista += "]";
        return "{\n"
                + "  propiedad: " + getNombre() + ",\n"
                + "  edificios: " + lista + "\n"
                + "}";
    }

    @Override
    public String casEnVenta() {
        return "{\n"
                + "  tipo: solar,\n"
                + "  grupo: " + (getGrupo() != null ? getGrupo().getColorGrupo() : "-") + ",\n"
                + "  valor: " + formato(getValor()) + "\n"
                + "}";
    }





}
