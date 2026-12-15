package monopoly;

/*
 * Interfaz que representa los comandos que puede introducir el usuario.
 * La clase Juego la implementa: cuando el usuario escribe un comando, el intérprete solo puede
 * invocar a los métodos de esta interfaz. Los errores se comunican lanzando excepciones.
 */
public interface Comando {

    //$> comandos [fichero]
    void ejecutarFichero(String ruta) throws MonopolyException;

    //$> crear jugador nombre tipoAvatar
    void crearJugador(String nombre, String tipoAvatar) throws MonopolyException;

    //$> jugador
    void indicarTurno() throws MonopolyException;

    //$> listar jugadores | avatares | enventa | edificios [grupo]
    void listarJugadores();
    void listarAvatares();
    void listarVenta();
    void listarEdificios();
    void listarEdificios(String grupo) throws MonopolyException;

    //$> lanzar dados [X+Y]
    void lanzarDados() throws MonopolyException;
    void lanzarDados(int d1, int d2) throws MonopolyException;

    //$> acabar turno
    void acabarTurno() throws MonopolyException;

    //$> salir carcel
    void salirCarcel() throws MonopolyException;

    //$> describir jugador nombre | avatar id | nombreCasilla
    void descJugador(String[] partes) throws MonopolyException;
    void descAvatar(String id) throws MonopolyException;
    void descCasilla(String nombre) throws MonopolyException;

    //$> comprar casilla
    void comprar(String nombre) throws MonopolyException;

    //$> hipotecar casilla | deshipotecar casilla
    void hipotecar(String nombre) throws MonopolyException;
    void deshipotecar(String nombre) throws MonopolyException;

    //$> edificar tipo
    void edificar(String tipoEdificio) throws MonopolyException;

    //$> vender tipo casilla cantidad
    void vender(String tipoEdificio, String nombreCasilla, int cantidad) throws MonopolyException;

    //$> ver tablero
    void verTablero();

    //$> estadisticas [jugador]
    void estadisticas() throws MonopolyException;
    void estadisticasJugador(String nombre) throws MonopolyException;

    //$> trato jugador: cambiar (...) | aceptar idTrato | tratos | eliminar idTrato
    void proponerTrato(String comando) throws MonopolyException;
    void aceptarTrato(String id) throws MonopolyException;
    void listarTratos();
    void eliminarTrato(String id) throws MonopolyException;

    //$> exit
    void salirDelJuego();
}
