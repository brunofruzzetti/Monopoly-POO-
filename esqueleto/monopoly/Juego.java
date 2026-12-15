package monopoly;


import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.Normalizer;
import java.util.ArrayList;


import partida.*;

public class Juego implements Comando {

    //Atributos
    public static ConsolaNormal consola = new ConsolaNormal(); //Consola compartida: todas las clases muestran y piden datos a través de ella.
    private ArrayList<Jugador> jugadores; //Jugadores de la partida.
    private ArrayList<Avatar> avatares; //Avatares en la partida.
    private int turno = 0; //Índice correspondiente a la posición en el arrayList del jugador (y el avatar) que tienen el turno
    private int lanzamientos; //Variable para contar el número de lanzamientos de un jugador en un turno.
    private Tablero tablero; //Tablero en el que se juega.
    private Dado dado1; //Dos dados para lanzar y avanzar casillas.
    private Dado dado2;
    private Jugador banca; //El jugador banca.
    private boolean tirado; //Booleano para comprobar si el jugador que tiene el turno ha tirado o no.
    private boolean solvente; //Booleano para comprobar si el jugador que tiene el turno es solvente, es decir, si ha pagado sus deudas.
    private boolean terminar = false; //decide cuando acabar un bucle interno
    private ArrayList<Trato> tratos = new ArrayList<>(); //Tratos propuestos y aún no aceptados ni eliminados.

    //geters
    public ArrayList<Jugador> getJugadores() {
        return jugadores;
    }
    public ArrayList<Avatar> getAvatares() {
        return avatares;
    }
    public int getTurno() {
        return turno;
    }
    public int getLanzamientos() {
        return lanzamientos;
    }
    public Tablero getTablero() {
        return tablero;
    }
    public Dado getDado1() {
        return dado1;
    }
    public Dado getDado2() {
        return dado2;
    }
    public Jugador getBanca() {
        return banca;
    }
    public boolean isTirado() {
        return tirado;
    }   
    public boolean isSolvente() {
        return solvente;
    }

    //seters
    public void setJugadores(ArrayList<Jugador> jugadores) {
        this.jugadores = jugadores;
    }
    public void setAvatares(ArrayList<Avatar> avatares) {
        this.avatares = avatares;
    }
    public void setTurno(int turno) {
        this.turno = turno;
    }
    public void setLanzamientos(int lanzamientos) {
        this.lanzamientos = lanzamientos;
    }
    public void setTablero(Tablero tablero) {
        this.tablero = tablero;
    }
    public void setDado1(Dado dado1) {
        this.dado1 = dado1;
    }
    public void setDado2(Dado dado2) {
        this.dado2 = dado2;
    }
    public void setBanca(Jugador banca) {
        this.banca = banca;
    }
    public void setTirado(boolean tirado) {
        this.tirado = tirado;
    }
    public void setSolvente(boolean solvente) {
        this.solvente = solvente;
    }

    //Constructor vacío.
    public Juego() {
        iniciarPartida();
    }

    // Método para inciar una partida: crea los jugadores y avatares.
    private void iniciarPartida() {
        this.jugadores = new ArrayList<>();
        this.avatares = new ArrayList<>();
        this.turno = 0;
        this.lanzamientos = 0;
        this.dado1 = new Dado();
        this.dado2 = new Dado();
        this.banca = new Jugador();
        this.tablero = new Tablero(banca);
        this.tirado = false;
        this.solvente = true;

        repintar(null, "");   //imprimir tablero vacio

        String linea;
        while (!terminar && (linea = consola.leer("$> ")) != null) { //leer devuelve null cuando se acaba la entrada
            linea = linea.trim(); //el metodo .trim() elimina los espacios iniciales y finales de un String
            if (!linea.isEmpty()){
                String salida = ejecutarCapturando(linea); //analizarComando decide que ejecutar; lo que imprime se captura
                if (!terminar){
                    repintar(linea, salida); //Se repinta un único tablero con el resultado del comando debajo
                }
            }
        }
    }

    //Ejecuta un comando guardando lo que imprime, para mostrarlo después debajo del tablero.
    private String ejecutarCapturando(String linea) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
        try {
            procesarComando(linea);
        } finally {
            System.setOut(original);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }

    //Limpia la terminal y pinta el tablero, seguido del último comando y su resultado.
    private void repintar(String comando, String salida) {
        consola.imprimir("\u001B[H\u001B[2J\u001B[3J" + tablero);
        consola.imprimir("");
        if (comando != null) {
            consola.imprimir("$> " + comando);
            if (!salida.isEmpty()) {
                //La salida capturada ya termina en salto de línea; se quita para que imprimir no deje una línea en blanco de más.
                String sep = System.lineSeparator();
                consola.imprimir(salida.endsWith(sep) ? salida.substring(0, salida.length() - sep.length()) : salida);
            }
        }
    }
    /*Método que interpreta el comando introducido y toma la accion correspondiente.
    * Parámetro: cadena de caracteres (el comando).
    */
    private void analizarComando(String comando) throws MonopolyException {
        String[] partes = comando.trim().split("\\s+");
        switch(normalizar(partes[0])){
            case "comandos":
                if(partes.length > 2){
                    throw new ComandoInvalidoException("Argumentos incorrectos, uso: $> comandos [fichero]");
                }
                ejecutarFichero(partes.length == 2 ? partes[1] : "comandos.txt");
                break;
            /*
            $> comandos || comandos <fichero>
            lanza un archivo con comandos
            */
            case "crear":
                if(partes.length != 4 || !partes[1].equalsIgnoreCase("jugador")){
                    throw new ComandoInvalidoException("Argumentos incorrectos, uso: $> crear jugador nombreJugador tipoAvatar");
                }
                crearJugador(partes[2], partes[3]);
                break;
            /*
            $> crear jugador Maria pelota
            crea jugadores
            */
            case "jugador":
                indicarTurno();
                break;
            /*
            $> jugador
            indica el jugador que tiene el turno
            */
            case "listar":
                if(partes.length < 2 || partes.length > 3 || (partes.length == 3 && !normalizar(partes[1]).equals("edificios"))){
                    throw new ComandoInvalidoException(USO_LISTAR);
                }
                switch(normalizar(partes[1])){
                    case "jugadores": listarJugadores(); break;
                    case "avatares": listarAvatares(); break;
                    case "enventa": listarVenta(); break;
                    case "tratos": listarTratos(); break;
                    case "edificios":
                        if(partes.length == 3) listarEdificios(partes[2]);
                        else listarEdificios();
                        break;
                    default: throw new ComandoInvalidoException(USO_LISTAR);
                }
                break;
            /*
            $> listar jugadores
            lista los jugadores que juegan

            $> listar enventa
            lista las propiedades que quedan en venta (se mostra el tablero en pantalla)

            $> listar edificios
            lista los edificios construidos

            $> listar edificios Rojo
            lista los edificios construidos en un grupo y lo que aún se puede construir

            $> listar tratos   (o $> tratos)
            lista los tratos propuestos al jugador con el turno
            */
            case "lanzar":
                if(partes.length < 2 || partes.length > 3 || !partes[1].equalsIgnoreCase("dados")){
                    throw new ComandoInvalidoException("Error en el formato. Formato: lanzar dados [2+4]");
                }
                if(partes.length == 2){
                    lanzarDados();
                    break;
                }
                String[] v = partes[2].split("\\+");
                if(v.length != 2){
                    throw new ComandoInvalidoException("Error en el formato. Formato: lanzar dados 2+4");
                }
                int d1, d2;
                try{
                    d1 = Integer.parseInt(v[0]);
                    d2 = Integer.parseInt(v[1]);
                }catch(NumberFormatException e){
                    throw new ComandoInvalidoException("Error en el formato. Los dados deben ser números: lanzar dados 2+4");
                }
                if(d1 < 1 || d1 > 6 || d2 < 1 || d2 > 6){
                    throw new ComandoInvalidoException("El valor de cada dado debe estar entre 1 y 6.");
                }
                lanzarDados(d1, d2);
                break;
            /*
            $> lanzar dados
            lanza los dos dados de forma aleatorio moviendo al jugador esas posiciones (se repinta el tablero)

            $> lanzar dados 2+4
            los dos dados tienen un valor frozoso moviendo al jugador esas posiciones (se repinta el tablero)
            */
            case "acabar":
                if (partes.length != 2 || !partes[1].equalsIgnoreCase("turno")) {
                    throw new ComandoInvalidoException("Argumentos incorrectos, uso: $> acabar turno");
                }
                acabarTurno();
                break;
            /*
            $> acabar turno
            el jugador actual decide que su turno ha acabado y el turno pasa al siguiente
            */
            case "salir":
                if(partes.length != 2 || !normalizar(partes[1]).equals("carcel")){
                    throw new ComandoInvalidoException("Argumentos incorrectos, uso: $> salir carcel");
                }
                salirCarcel();
                break;
            /*
            $> salir cárcel
            el jugador sale de la carcel pagando si esta en ella
            */
            case "describir":
                if(partes.length < 2){
                    throw new ComandoInvalidoException("Argumentos incorrectos, uso: $> describir nombreCasilla | jugador nombre | avatar ID");
                }
                if(normalizar(partes[1]).equals("jugador")){
                    if(partes.length != 3){
                        throw new ComandoInvalidoException("Argumentos incorrectos, uso: $> describir jugador nombreJugador");
                    }
                    descJugador(partes);
                }
                else if(normalizar(partes[1]).equals("avatar")){
                    if(partes.length != 3){
                        throw new ComandoInvalidoException("Argumentos incorrectos, uso: $> describir avatar ID");
                    }
                    descAvatar(partes[2]);
                }
                else{
                    if(partes.length != 2){
                        throw new ComandoInvalidoException("Argumentos incorrectos, uso: $> describir nombreCasilla");
                    }
                    descCasilla(partes[1]);
                }
                break;
            /*
            $> describir Solar8
            se indicaran todas las caracteristicas de una casilla

            $> describir jugador Maria
            se indacaran todas las caracteristicas de un jugador
            */
            case "comprar":
                if(partes.length != 2){
                    throw new ComandoInvalidoException("Argumentos incorrectos, uso: $> comprar nombreCasilla");
                }
                comprar(partes[1]);
                break;
            /*
            $> comprar Solar12
            el jugador compra la casilla por su nombre o numero de solar
            */
            case "hipotecar":
                if(partes.length != 2){
                    throw new ComandoInvalidoException("Argumentos incorrectos, uso: $> hipotecar nombreCasilla");
                }
                hipotecar(partes[1]);
                break;
            /*
            $> hipotecar Solar12
            el jugador hipoteca la casilla por su nombre
            */
            case "deshipotecar":
                if(partes.length != 2){
                    throw new ComandoInvalidoException("Argumentos incorrectos, uso: $> deshipotecar nombreCasilla");
                }
                deshipotecar(partes[1]);
                break;
            /*
            $> deshipotecar Solar12
            el jugador deshipoteca la casilla por su nombre
            */
            case "edificar":
                if(partes.length != 2){
                    throw new ComandoInvalidoException("Argumentos incorrectos, uso: $> edificar casa|hotel|piscina|pista_deporte");
                }
                edificar(partes[1]);
                break;
            /*
            $> edificar casa
            el jugador edifica en la casilla en la que se encuentra su avatar
            */
            case "vender":
                if (partes.length != 4) {
                    throw new ComandoInvalidoException("Argumentos incorrectos, uso: $> vender casa|hotel|piscina|pista_deporte nombreCasilla cantidad");
                }
                int cantidad;
                try {
                    cantidad = Integer.parseInt(partes[3]);
                } catch (NumberFormatException e) {
                    throw new ComandoInvalidoException("La cantidad debe ser un número entero.");
                }
                vender(partes[1], partes[2], cantidad);
                break;
            /*
            $> vender casas Solar5 3
            el jugador vende edificios de una casilla por su precio de compra
            */
            case "ver":
                if(partes.length != 2 || !normalizar(partes[1]).equals("tablero")){
                    throw new ComandoInvalidoException("Argumentos incorrectos, uso: $> ver tablero");
                }
                verTablero();
                break;
            /*
            $> ver tablero
            se muestra el tablero en pantalla
            */
            case "estadisticas":
                if (partes.length == 1){
                    estadisticas();
                }
                else if (partes.length == 2){
                    estadisticasJugador(partes[1]);
                }
                else{
                    throw new ComandoInvalidoException("Argumentos incorrectos, uso: $> estadisticas <jugador>");
                }
                break;
            /*
            $> estadisticas
            Se muestran las estadísticas que están relacionadas con la evolución del juego

            $> estadisticas <jugador>
            Se muestran las estadísticas que están relacionadas con la evolución de un jugador
            */
            case "trato":
                proponerTrato(comando);
                break;
            /*
            $> trato Luis: cambiar (Solar14, Solar10)
            $> trato Pedro: cambiar (Solar1, 2500000)
            $> trato Maria: cambiar (Solar1, Solar14 y 300000)
            $> trato Maria: cambiar (Solar1 y 300000, Solar14)
            el jugador con el turno propone un trato a otro jugador
            */
            case "aceptar":
                if (partes.length != 2) {
                    throw new ComandoInvalidoException("Argumentos incorrectos, uso: $> aceptar idTrato");
                }
                aceptarTrato(partes[1]);
                break;
            /*
            $> aceptar trato20
            el jugador con el turno acepta un trato que le han propuesto
            */
            case "tratos":
                if (partes.length != 1) {
                    throw new ComandoInvalidoException("Argumentos incorrectos, uso: $> tratos");
                }
                listarTratos();
                break;
            /*
            $> tratos
            lista los tratos propuestos al jugador con el turno
            */
            case "eliminar":
                if (partes.length != 2) {
                    throw new ComandoInvalidoException("Argumentos incorrectos, uso: $> eliminar idTrato");
                }
                eliminarTrato(partes[1]);
                break;
            /*
            $> eliminar trato20
            el jugador con el turno elimina un trato que ha propuesto y que no se ha aceptado
            */
            case "exit":
                salirDelJuego();
                break;
            /*
            $> exit
            acabar la partida
            */
            default:
                throw new ComandoInvalidoException("Caso incorrecto");
        }
    }

    //Mensaje de uso del comando 'listar'.
    private static final String USO_LISTAR = "Argumentos incorrectos, uso: $> listar jugadores | avatares | enventa | tratos | edificios [grupo]";

    /*Ejecuta una línea y trata cualquier excepción del juego. Cada tipo de error se trata de forma distinta:
     * - SaldoInsuficienteException obligatoria: el jugador deja de ser solvente.
     * - TratoException: el mensaje se completa según la operación (proponer, aceptar o eliminar).
     * - El resto de errores muestran su mensaje; se capturan por separado para poder tratarlos distinto.
     * Se usa tanto desde el bucle principal como al ejecutar un fichero, para que un error
     * en una línea no interrumpa las siguientes.
     */
    private void procesarComando(String linea) {
        try {
            analizarComando(linea);
        } catch (ComandoInvalidoException e) {
            consola.imprimir(e.getMessage());
        } catch (NoExisteException e) {
            consola.imprimir(e.getMessage());
        } catch (SaldoInsuficienteException e) {
            if (e.esObligatorio()) {
                solvente = false; //no podrá acabar turno ni lanzar hasta que pueda pagar
            }
            consola.imprimir(e.getMessage());
        } catch (TratoException e) {
            consola.imprimir(prefijoTrato(e) + e.getMessage());
        } catch (AccionNoPermitidaException e) {
            consola.imprimir(e.getMessage());
        } catch (MonopolyException e) {
            consola.imprimir(e.getMessage());
        }
    }

    private String prefijoTrato(TratoException e) {
        switch (e.getOperacion()) {
            case ACEPTAR: return "El trato no puede ser aceptado: ";
            case ELIMINAR: return "No se puede eliminar el trato: ";
            default: return "No se puede proponer el trato: ";
        }
    }

    //Método que realiza las acciones asociadas al comando 'crear jugador'.
    @Override
    public void crearJugador(String nombre, String tipoAvatar) throws MonopolyException {
        if(jugadores.size() >= 4){
            throw new EstadoPartidaException("Ya hay 4 jugadores registrados");
        }
        if(!tipoAvatar.equalsIgnoreCase("coche") && !tipoAvatar.equalsIgnoreCase("esfinge")
                && !tipoAvatar.equalsIgnoreCase("sombrero") && !tipoAvatar.equalsIgnoreCase("pelota")){
            throw new ComandoInvalidoException("El avatar introducido no es valido. Avatares validos: coche, esfinge, sombrero, pelota");
        }
        boolean nombreRepetido = false, avatarRepetido = false;
        for(Jugador a : jugadores){
            if(a.getNombre().equalsIgnoreCase(nombre)) nombreRepetido = true;
            if(a.getAvatar().getTipo().equalsIgnoreCase(tipoAvatar)) avatarRepetido = true;
        }
        if(nombreRepetido){
            throw new EstadoPartidaException("Nombre ya en uso.");
        }
        if(avatarRepetido){
            throw new EstadoPartidaException("Avatar ya en uso.");
        }
        Jugador j = new Jugador(nombre, tipoAvatar, tablero.encontrar_casilla("salida"), avatares);
        jugadores.add(j);
        consola.imprimir(String.valueOf(j));
    }

    //Método que realiza las acciones asociadas al comando 'jugador'.
    @Override
    public void indicarTurno() throws MonopolyException {
        if(jugadores.isEmpty()){
            throw new EstadoPartidaException("No hay jugadores registrados");
        }
        consola.imprimir(String.valueOf(jugadores.get(turno)));
    }

    //Método que realiza las acciones asociadas al comando 'ver tablero'.
    @Override
    public void verTablero() {
        //No hace falta imprimir nada: el tablero se repinta después de cada comando.
    }

    //Método que realiza las acciones asociadas al comando 'exit'.
    @Override
    public void salirDelJuego() {
        terminar = true;
    }

    /*
    Método que realiza las acciones asociadas al comando 'describir jugador'.
    Parámetro: comando introducido
    */
    @Override
    public void descJugador(String[] partes) throws MonopolyException {
        if (partes.length < 3) {
            throw new ComandoInvalidoException("Argumentos incorrectos. Debes indicar el nombre del jugador.");
        }
        String nombre = partes[2];
        for (Jugador a : jugadores) {
            if (a.getNombre().equalsIgnoreCase(nombre)) {
                consola.imprimir(a.infoJugador());
                return;
            }
        }
        throw new NoExisteException("Jugador no registrado");
    }

    /*Método que realiza las acciones asociadas al comando 'describir avatar'.
    * Parámetro: id del avatar a describir.
    */
    @Override
    public void descAvatar(String ID) throws MonopolyException {
        for(Avatar a : avatares){
            if(a.getId().equalsIgnoreCase(ID)){
                consola.imprimir("{\n\ttipo: " + a.getTipo()
                        + ",\n\tjugador: " + a.getJugador().getNombre()
                        + ",\n\tcasilla: " + a.getLugar().getNombre()
                        + "\n}");
                return;
            }
        }
        throw new NoExisteException("No existe ningún avatar con el ID " + ID + ".");
    }

    /* Método que realiza las acciones asociadas al comando 'describir nombre_casilla'.
    * Parámetros: nombre de la casilla a describir.
    */
    @Override
    public void descCasilla(String nombre) throws MonopolyException {
        Casilla encontrar = tablero.encontrar_casilla(nombre);
        if(encontrar == null){
            throw new NoExisteException("Casilla no encontrada");
        }
        consola.imprimir(encontrar.infoCasilla());
    }

    //Método que ejecuta todas las acciones relacionadas con el comando 'lanzar dados'.
    @Override
    public void lanzarDados() throws MonopolyException { //de forma aleatoria
        int d1 = dado1.hacerTirada();
        int d2 = dado2.hacerTirada();
        lanzarDados(d1, d2);
    }
    
        @Override
    public void lanzarDados(int d1, int d2) throws MonopolyException { //de forma forzosa
        //comprobaciones
        if(jugadores.size() < 2){
            throw new EstadoPartidaException("Se necesitan al menos 2 jugadores para jugar");
        }
        Jugador jugadorActual = jugadores.get(turno);
        if(tirado){
            throw new EstadoPartidaException(jugadorActual.getNombre() + " ya ha tirado los dados");
        }
        if(!solvente){
            throw new EstadoPartidaException(jugadorActual.getNombre() + " tiene deudas pendientes, no puede lanzar los dados");
        }
        tirado = true;
        //el jugador esta en la carcel
        if(jugadorActual.getEnCarcel()){
            if(d1 == d2){
                //el jugador saca dobles y sale de la carcel
                jugadorActual.setEnCarcel(false);
                jugadorActual.setTiradasCarcel(0);
                consola.imprimir(jugadorActual.getNombre() + " saca dobles y sale de la carcel");
            }
            else{
                //el jugador no saca dobles y sigue en la carcel o completo su tercera tirada y paga para salir de la carcel
                jugadorActual.setTiradasCarcel(jugadorActual.getTiradasCarcel() + 1);
                if(jugadorActual.getTiradasCarcel() == 3){
                    if(jugadorActual.getFortuna() < Valor.PRECIO_SALIR_CARCEL){
                        //pago obligatorio: el bucle principal marcará al jugador como no solvente (la bancarrota no está implementada)
                        throw new SaldoInsuficienteException(jugadorActual.getNombre() + " no puede pagar y debe declararse en bancarrota.", true);
                    }
                    jugadorActual.sumarGastos(Valor.PRECIO_SALIR_CARCEL);
                    jugadorActual.getEstadisticas().sumarPagoTasasImpuestos(Valor.PRECIO_SALIR_CARCEL);
                    jugadorActual.setEnCarcel(false);
                    jugadorActual.setTiradasCarcel(0);
                    consola.imprimir(jugadorActual.getNombre() + " paga 500.000€ y sale de la carcel.");
                }
                else{
                    consola.imprimir(jugadorActual.getNombre() + " sigue en la carcel.");
                    return;
                }
            }
        }
        //el jugador no esta en la carcel
        else{
            //el jugador ha sacado dobles
            if(d1 == d2){
                lanzamientos++;
                //son sus terceros dobles consecutivos, el jugador es encarcelado
                if(lanzamientos == 3){
                    jugadorActual.encarcelar(tablero.getPosiciones());
                    lanzamientos = 0;
                    tirado = true;
                    consola.imprimir(jugadorActual.getNombre() + " saca dobles por tercera vez y va a la carcel.");
                    return;
                }
                //no son sus terceros dobles consecutivos
                else{
                    tirado = false;
                }
            }
            //el jugador no ha sacado dobles
            else{
                lanzamientos = 0;
            }
        }
        jugadorActual.getAvatar().moverAvatar(tablero.getPosiciones(), d1 + d2); //se mueve el jugador las posiciones de los dados
        Casilla destino = jugadorActual.getAvatar().getLugar();
        solvente = destino.evaluarCasilla(jugadorActual, banca, d1 + d2, this.tablero, this.jugadores); //evaluar la casilla de destino
        if(!solvente){
            consola.imprimir(jugadorActual.getNombre() + " debe hipotecar alguna propiedad o declararse en bancarrota.");
        }
        if(destino.getNombre().equalsIgnoreCase("IrCarcel")){ //cae en la casilla IrCarcel
            jugadorActual.encarcelar(tablero.getPosiciones());
            consola.imprimir("El avatar se coloca en la casilla de Cárcel.");
        }
        if(jugadorActual.getEnCarcel()){ //encarcelado por la casilla IrCarcel o por una carta
            tirado = true;
            lanzamientos = 0;
        }
    }

    /*Método que ejecuta todas las acciones realizadas con el comando 'comprar nombre_casilla'.
    * Parámetro: cadena de caracteres con el nombre de la casilla.
     */
    @Override
    public void comprar(String nombre) throws MonopolyException {
        if(jugadores.isEmpty()){
            throw new EstadoPartidaException("No hay jugadores registrados");
        }
        Jugador jugadorActual = jugadores.get(turno);
        Casilla casilla = tablero.encontrar_casilla(nombre);
        if(casilla == null){
            throw new NoExisteException("No existe la casilla " + nombre);
        }
        if (!(casilla instanceof Propiedad)){
            throw new PropiedadNoDisponibleException("La casilla " + nombre + " no se puede comprar.");
        }
        ((Propiedad) casilla).comprar(jugadorActual);
    }

    //Si el jugador tiene una deuda y ya puede pagarla, la salda y vuelve a ser solvente.
    private void intentarSaldarDeuda(Jugador j) {
        if (solvente || j.getDeuda() <= 0) return;
        if (j.getFortuna() < j.getDeuda()) {
            consola.imprimir(j.getNombre() + " aún debe " + (long) j.getDeuda() + "€. Debe hipotecar o vender más.");
            return;
        }
        float d = j.getDeuda();
        j.sumarGastos(d);
        if (j.getAcreedor() != null) {
            j.getAcreedor().sumarFortuna(d);
            j.getEstadisticas().sumarPagoAlquileres(d);
            j.getAcreedor().getEstadisticas().sumarCobroAlquileres(d);
            consola.imprimir(j.getNombre() + " salda su deuda de " + (long) d + "€ con " + j.getAcreedor().getNombre() + ".");
        } else {
            Casilla parking = tablero.encontrar_casilla("Parking");
            if (parking instanceof Parking) {
                ((Parking) parking).sumarValor(d);
            }
            j.getEstadisticas().sumarPagoTasasImpuestos(d);
            consola.imprimir(j.getNombre() + " salda su deuda de " + (long) d + "€ con el Parking.");
        }
        j.limpiarDeuda();
        solvente = true;
    }
    /*Método que ejecuta todas las acciones realizadas con el comando 'hipotecar nombre_casilla'.
    * Parámetro: cadena de caracteres con el nombre de la casilla.
     */
    @Override
    public void hipotecar(String nombreCasilla) throws MonopolyException {
        if (jugadores.isEmpty()) {
            throw new EstadoPartidaException("No hay jugadores registrados");
        }
        Jugador jugadorActual = jugadores.get(turno);
        Casilla casilla = this.tablero.encontrar_casilla(nombreCasilla);
        if (casilla == null) {
            throw new NoExisteException("La casilla " + nombreCasilla + " no existe.");
        }
        if (!(casilla instanceof Propiedad)) {
            throw new HipotecaException("La casilla " + nombreCasilla + " no se puede hipotecar.");
        }
        ((Propiedad) casilla).hipotecarCasilla(jugadorActual);
        intentarSaldarDeuda(jugadorActual);
    }
    /*Método que ejecuta todas las acciones realizadas con el comando 'deshipotecar nombre_casilla'.
    * Parámetro: cadena de caracteres con el nombre de la casilla.
     */
    @Override
    public void deshipotecar(String nombreCasilla) throws MonopolyException {
        if (jugadores.isEmpty()) {
            throw new EstadoPartidaException("No hay jugadores registrados");
        }
        Jugador jugadorActual = jugadores.get(turno);
        Casilla casilla = this.tablero.encontrar_casilla(nombreCasilla);
        if (casilla == null) {
            throw new NoExisteException("La casilla " + nombreCasilla + " no existe.");
        }
        if (!(casilla instanceof Propiedad)) {
            throw new HipotecaException("La casilla " + nombreCasilla + " no se puede deshipotecar.");
        }
        ((Propiedad) casilla).deshipotecarCasilla(jugadorActual);
    }

    /*Método que ejecuta todas las acciones realizadas con el comando 'edificar tipo_edificio'.
    * Se edifica en la casilla en la que se encuentra el avatar del jugador que tiene el turno.
     */
    @Override
    public void edificar(String tipoEdificio) throws MonopolyException {
        if(jugadores.isEmpty()){
            throw new EstadoPartidaException("No hay jugadores registrados");
        }
        String tipo = tipoEdificioNormalizado(tipoEdificio);
        if(tipo == null){
            throw new ComandoInvalidoException("Tipo de edificio incorrecto. Tipos: casa, hotel, piscina, pista_deporte.");
        }
        Jugador jugadorActual = jugadores.get(turno);
        Casilla lugar = jugadorActual.getAvatar().getLugar();
        if (!(lugar instanceof Solar)) {
            throw new EdificacionException("No se puede edificar en " + lugar.getNombre() + " porque no es un solar.");
        }
        ((Solar) lugar).edificar(tipo, jugadorActual);
    }

    //Convierte "casa", "casas", "hoteles"... al tipo con el que se guardan los edificios. Devuelve null si no existe.
    private String tipoEdificioNormalizado(String t) {
        switch (normalizar(t)) {
            case "casa": case "casas": return "casa";
            case "hotel": case "hoteles": return "hotel";
            case "piscina": case "piscinas": return "piscina";
            case "pista_deporte": case "pistas_deporte": case "pista": case "pistas": return "pista_deporte";
            default: return null;
        }
    }


    @Override
    public void vender(String tipoEdificio, String nombreCasilla, int cantidad) throws MonopolyException {
        if (jugadores.isEmpty()) {
            throw new EstadoPartidaException("No hay jugadores registrados");
        }
        String tipo = tipoEdificioNormalizado(tipoEdificio);
        if (tipo == null) {
            throw new ComandoInvalidoException("Tipo de edificio incorrecto. Tipos: casa, hotel, piscina, pista_deporte.");
        }
        Jugador jugadorActual = jugadores.get(turno);
        Casilla casilla = tablero.encontrar_casilla(nombreCasilla);
        if (casilla == null) {
            throw new NoExisteException("No existe la casilla " + nombreCasilla);
        }
        if (!(casilla instanceof Solar)) {
            throw new EdificacionException("No se pueden vender edificios en " + nombreCasilla + " porque no es un solar.");
        }
        ((Solar) casilla).venderEdificios(tipoEdificio, cantidad, jugadorActual);
        intentarSaldarDeuda(jugadorActual);
    }

    //Método que ejecuta todas las acciones relacionadas con el comando 'salir carcel' pagando la cantidad de 500.000€. 
    @Override
    public void salirCarcel() throws MonopolyException {
        if(jugadores.size() < 2){
            throw new EstadoPartidaException("Se necesitan al menos dos jugadores para jugar");
        }
        Jugador jugadorActual = jugadores.get(turno);
        if(!jugadorActual.getEnCarcel()){
            throw new EstadoPartidaException(jugadorActual.getNombre() + " no se encuentra en la carcel");
        }
        if(tirado){
            throw new EstadoPartidaException(jugadorActual.getNombre() + " ya ha lanzado los dados en este turno");
        }
        if(jugadorActual.getFortuna() < Valor.PRECIO_SALIR_CARCEL){
            throw new SaldoInsuficienteException(jugadorActual.getNombre() + " no posee el dinero suficiente para salir de la carcel");
        }
        jugadorActual.sumarGastos(Valor.PRECIO_SALIR_CARCEL);
        jugadorActual.getEstadisticas().sumarPagoTasasImpuestos(Valor.PRECIO_SALIR_CARCEL);
        jugadorActual.setEnCarcel(false);
        jugadorActual.setTiradasCarcel(0);
        consola.imprimir(jugadorActual.getNombre() + " paga 500.000€ y sale de la cárcel. Puede lanzar los dados.");
    }

    // Método que realiza las acciones asociadas al comando 'listar enventa'.
    //Método que realiza las acciones asociadas al comando 'listar edificios'.
    // Sin color
    @Override
    public void listarEdificios() {
        ArrayList<Edificio> edificios = new ArrayList<>();
        for (Jugador j : jugadores) {
            edificios.addAll(j.getEdificios());
        }
        if (edificios.isEmpty()) {
            consola.imprimir("No hay edificios construidos.");
            return;
        }
        for (int i = 0; i < edificios.size(); i++) {
            consola.imprimir(edificios.get(i).infoEdificio() + (i < edificios.size() - 1 ? "," : ""));
        }
    }
    // Con color
    @Override
    public void listarEdificios(String color) throws MonopolyException {
        for (Grupo g : tablero.getGrupos().values()) {
            if (normalizar(g.getColorGrupo()).equals(normalizar(color))) {
                consola.imprimir(g.infoEdificios());
                return;
            }
        }
        throw new NoExisteException("No existe el grupo " + color + ".");
    }
    

    //Método que realiza las acciones asociadas al comando 'listar edificios grupo'.
    @Override
    public void listarVenta() {
    if (banca.getPropiedades().isEmpty()) {
        consola.imprimir("No hay propiedades en venta.");
        return;
    }
    ArrayList<Casilla> enVenta = banca.getPropiedades();
    for (int i = 0; i < enVenta.size(); i++) {
        Casilla c = enVenta.get(i);
        if (c instanceof Propiedad) {
            consola.imprimir(((Propiedad) c).casEnVenta() + (i < enVenta.size() - 1 ? "," : ""));
        }
    }
}

    // Método que realiza las acciones asociadas al comando 'listar jugadores'.
    @Override
    public void listarJugadores() {
        if(jugadores.size() == 0){
            consola.imprimir("No hay jugadores registrados");
            return;
        }
        for(int i = 0; i < jugadores.size(); i++){
            consola.imprimir(jugadores.get(i).infoJugador() + (i < jugadores.size() - 1 ? "," : ""));
        }
    }

    //Método que ejecuta los comandos de un fichero (uno por línea), mostrando cada comando antes de ejecutarlo.
    @Override
    public void ejecutarFichero(String ruta) throws MonopolyException {
        java.util.List<String> lineas;
        try{
            lineas = Files.readAllLines(Paths.get(ruta));
        }catch(IOException e){
            throw new NoExisteException("No se puede leer el fichero " + ruta);
        }
        for(String linea : lineas){
            linea = linea.trim();
            if(linea.isEmpty()) continue;
            consola.imprimir(linea);
            procesarComando(linea); //un error en una línea no interrumpe el resto del fichero
            if(terminar) return;
        }
    }

    // Método que realiza las acciones asociadas al comando 'listar avatares'.
    @Override
    public void listarAvatares() {
        if (avatares.isEmpty()) {
            consola.imprimir("No hay avatares registrados.");
            return;
        }
        for (int i = 0; i < avatares.size(); i++) {
            Avatar a = avatares.get(i);
            consola.imprimir("{\n"
                    + "\tid: " + a.getId() + ",\n"
                    + "\ttipo: " + a.getTipo() + ",\n"
                    + "\tjugador: " + a.getJugador().getNombre() + ",\n"
                    + "\tcasilla: " + a.getLugar().getNombre() + "\n"
                    + "}" + (i < avatares.size() - 1 ? "," : ""));
        }
    }

    // Método que realiza las acciones asociadas al comando 'acabar turno'.
    

    @Override
    public void acabarTurno() throws MonopolyException {
        // Comprobar que hay jugadores registrados.
        if (jugadores.isEmpty()) {
            throw new EstadoPartidaException("No hay jugadores registrados");
        }

        // Comprobar si el jugador actual tiene deudas pendientes.
        if (!solvente) {
            throw new EstadoPartidaException("El jugador actual tiene deudas pendientes y no puede acabar el turno.");
        }

        // Comprobar si el jugador actual ha tirado los dados.
        if (!tirado) {
            throw new EstadoPartidaException("Debes lanzar los dados antes de acabar el turno.");
        }

        // Pasar el turno al siguiente jugador.
        turno = (turno + 1) % jugadores.size();

        // Reiniciar las variables para el nuevo turno.
        tirado = false;
        lanzamientos = 0;
        solvente = true;

        // Mostrar el jugador que tiene el turno.
        consola.imprimir("El jugador actual es " + jugadores.get(turno).getNombre() + ".");

        // Mostrar automáticamente los tratos que le han propuesto.
        if (!tratosPropuestosA(jugadores.get(turno)).isEmpty()) {
            consola.imprimir("Tienes tratos pendientes:");
            listarTratos();
        }
    }

    // ===================== TRATOS =====================

    //Devuelve los tratos pendientes propuestos a un jugador.
    private ArrayList<Trato> tratosPropuestosA(Jugador j) {
        ArrayList<Trato> lista = new ArrayList<>();
        for (Trato t : tratos) {
            if (t.getRecibe() == j) lista.add(t);
        }
        return lista;
    }

    private Trato buscarTrato(String id) {
        for (Trato t : tratos) {
            if (t.getId().equalsIgnoreCase(id)) return t;
        }
        return null;
    }

    private Jugador buscarJugador(String nombre) {
        for (Jugador j : jugadores) {
            if (normalizar(j.getNombre()).equals(normalizar(nombre))) return j;
        }
        return null;
    }

    /*
     * Interpreta una parte del trato ("Solar1", "300000", "Solar1 y 300000" o "300000 y Solar1").
     * Devuelve en resultado[0] la propiedad (o null) y en resultado[1] el dinero (o 0).
     */
    private Object[] interpretarParteTrato(String texto) throws TratoException {
        Propiedad propiedad = null;
        float dinero = 0;
        String[] elementos = texto.trim().split("\\s+y\\s+");
        if (elementos.length > 2) {
            throw new TratoException("cada parte del trato puede tener como mucho una propiedad y una cantidad de dinero.");
        }
        for (String e : elementos) {
            e = e.trim().replace("€", "");
            if (e.isEmpty()) throw new TratoException("formato incorrecto.");
            if (e.matches("\\d+(\\.\\d+)?")) {
                if (dinero > 0) throw new TratoException("solo se puede indicar una cantidad de dinero por parte.");
                dinero = Float.parseFloat(e);
                if (dinero <= 0) throw new TratoException("la cantidad de dinero debe ser positiva.");
            } else {
                if (propiedad != null) throw new TratoException("solo se puede indicar una propiedad por parte.");
                Casilla c = tablero.encontrar_casilla(e);
                if (c == null) throw new TratoException("no existe la casilla " + e + ".");
                if (!(c instanceof Propiedad)) throw new TratoException(c.getNombre() + " no es una propiedad.");
                propiedad = (Propiedad) c;
            }
        }
        return new Object[]{propiedad, dinero};
    }

    /*
     * $> trato <jugador>: cambiar (<lo que doy>, <lo que pido>)
     * Lanza TratoException si el formato no es correcto o el trato no se puede llevar a cabo.
     */
    private void proponerTratoInterno(String comando) throws TratoException {
        if (jugadores.isEmpty()) throw new TratoException("no hay jugadores registrados.");
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("^\\s*trato\\s+(.+?)\\s*:\\s*cambiar\\s*\\((.+),(.+)\\)\\s*$", java.util.regex.Pattern.CASE_INSENSITIVE)
                .matcher(comando);
        if (!m.matches()) {
            throw new TratoException("formato incorrecto, uso: $> trato jugador: cambiar (propiedad1 [y dinero], propiedad2 [y dinero])");
        }
        Jugador propone = jugadores.get(turno);
        Jugador recibe = buscarJugador(m.group(1));
        if (recibe == null) throw new TratoException("no existe el jugador " + m.group(1) + ".");
        if (recibe == propone) throw new TratoException("no puedes proponerte un trato a ti mismo.");

        Object[] doy = interpretarParteTrato(m.group(2));
        Object[] pido = interpretarParteTrato(m.group(3));
        Propiedad propDoy = (Propiedad) doy[0];
        float dineroDoy = (Float) doy[1];
        Propiedad propPido = (Propiedad) pido[0];
        float dineroPido = (Float) pido[1];

        if (dineroDoy > 0 && dineroPido > 0) {
            throw new TratoException("no se puede intercambiar dinero por dinero en el mismo trato.");
        }
        if (propDoy == null && propPido == null) {
            throw new TratoException("en el trato debe haber al menos una propiedad.");
        }
        if (propDoy != null && propDoy == propPido) {
            throw new TratoException("no se puede cambiar una propiedad por sí misma.");
        }

        Trato t = new Trato(propone, recibe, propDoy, dineroDoy, propPido, dineroPido);
        t.comprobar(); //lanza la excepción si alguna propiedad no es de su dueño o falta dinero
        t.asignarId();
        tratos.add(t);
        consola.imprimir(t.pregunta() + " (" + t.getId() + ")");
    }

    // $> aceptar <idTrato>: solo lo puede aceptar el jugador al que se le propuso, en su turno.
    private void aceptarTratoInterno(String id) throws TratoException {
        if (jugadores.isEmpty()) throw new TratoException("no hay jugadores registrados.");
        Jugador actual = jugadores.get(turno);
        Trato t = buscarTrato(id);
        if (t == null || t.getRecibe() != actual) {
            throw new TratoException("no tienes ningún trato propuesto con id " + id + ".");
        }
        t.comprobar(); //Si falla, el trato sigue pendiente.
        t.ejecutar();
        tratos.remove(t);
        consola.imprimir("Se ha aceptado el siguiente trato con " + t.getPropone().getNombre() + ": le doy "
                + t.loQueDaQuienRecibe() + " y " + t.getPropone().getNombre() + " me da " + t.loQueDaQuienPropone() + ".");
    }

    @Override
    public void proponerTrato(String comando) throws MonopolyException {
        try {
            proponerTratoInterno(comando);
        } catch (TratoException e) {
            e.setOperacion(TratoException.Operacion.PROPONER);
            throw e;
        }
    }

    @Override
    public void aceptarTrato(String id) throws MonopolyException {
        try {
            aceptarTratoInterno(id);
        } catch (TratoException e) {
            e.setOperacion(TratoException.Operacion.ACEPTAR);
            throw e;
        }
    }

    @Override
    public void eliminarTrato(String id) throws MonopolyException {
        try {
            eliminarTratoInterno(id);
        } catch (TratoException e) {
            e.setOperacion(TratoException.Operacion.ELIMINAR);
            throw e;
        }
    }

    // $> tratos: lista los tratos propuestos al jugador con el turno.
    @Override
    public void listarTratos() {
        if (jugadores.isEmpty()) {
            consola.imprimir("No hay jugadores registrados");
            return;
        }
        ArrayList<Trato> lista = tratosPropuestosA(jugadores.get(turno));
        if (lista.isEmpty()) {
            consola.imprimir("No tienes tratos propuestos.");
            return;
        }
        for (int i = 0; i < lista.size(); i++) {
            consola.imprimir(lista.get(i) + (i < lista.size() - 1 ? "," : ""));
        }
    }

    // $> eliminar <idTrato>: solo el jugador que lo propuso puede eliminarlo.
    private void eliminarTratoInterno(String id) throws TratoException {
        if (jugadores.isEmpty()) throw new TratoException("no hay jugadores registrados.");
        Trato t = buscarTrato(id);
        if (t == null) throw new TratoException("no existe el trato " + id + ".");
        if (t.getPropone() != jugadores.get(turno)) {
            throw new TratoException("solo " + t.getPropone().getNombre() + " puede eliminar el " + t.getId() + ".");
        }
        tratos.remove(t);
        consola.imprimir("Se ha eliminado el " + t.getId() + ".");
    }



    private static String normalizar(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase();
    }

    // Método que realiza las acciones de 'estadisticas'
    @Override
    public void estadisticas() throws MonopolyException {
        if(jugadores.isEmpty()){
            throw new EstadoPartidaException("No hay jugadores registrados");
        }
        Casilla rentable = tablero.casillaMasRentable();
        Casilla frecuentado = tablero.casillaMasFrecuentada();
        String grupoRentable = tablero.grupoMasRentable();   // método nuevo en Tablero: devuelve el nombre del grupo, o null

        Jugador vueltas = null;
        Jugador cabeza = null;
        float mayorPatrimonio = -1;
        for(Jugador a : jugadores){
            if(vueltas == null || a.getVueltas() > vueltas.getVueltas()){
                vueltas = a;
            }
            float patrimonio = a.getFortuna();
            for(Casilla c : a.getPropiedades()){
                patrimonio += ((Propiedad) c).getValor();
            }
            for(Edificio e : a.getEdificios()){
                patrimonio += e.getCoste();
            }
            if(patrimonio > mayorPatrimonio){
                mayorPatrimonio = patrimonio;
                cabeza = a;
            }
        }

        String nombreRentable = (rentable == null || rentable.getDineroAcumulado() == 0) ? "-" : rentable.getNombre();
        String nombreFrecuentado = (frecuentado == null || frecuentado.getFrecuentado() == 0) ? "-" : frecuentado.getNombre();
        String nombreGrupo = (grupoRentable == null) ? "-" : grupoRentable;

        consola.imprimir("{\n\tcasillaMasRentable: " + nombreRentable
                + ",\n\tgrupoMasRentable: " + nombreGrupo
                + ",\n\tcasillaMasFrecuentada: " + nombreFrecuentado
                + ",\n\tjugadorMasVueltas: " + vueltas.getNombre()
                + ",\n\tjugadorEnCabeza: " + cabeza.getNombre()
                + "\n}");
    }

    // Método que realiza las acciones de 'estadisticas <jugador>'
    @Override
    public void estadisticasJugador(String nombre) throws MonopolyException {
        for(Jugador j : jugadores){
            if(j.getNombre().equalsIgnoreCase(nombre)){
                consola.imprimir(String.valueOf(j.getEstadisticas()));
                return;
            }
        }
        throw new NoExisteException("El jugador no esta registrado");
    }
}