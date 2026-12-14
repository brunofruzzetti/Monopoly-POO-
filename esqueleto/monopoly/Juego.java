package monopoly;


import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Scanner;


import partida.*;

public class Juego {

    //Atributos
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

        Scanner sc = new Scanner(System.in); //Objeto que lee la entrada de la termina, System.in equivale a stdin en C
        System.out.print("$> "); 
        while (!terminar && sc.hasNextLine()) { 
            String linea = sc.nextLine().trim(); //el metodo .trim() elimina el espacio inicial de un String
            if (!linea.isEmpty()){
                String salida = ejecutarCapturando(linea); //El metodo comandos analizara la entrada del usuario y decidira que ejecutar
                if (!terminar){
                    repintar(linea, salida); //Se repinta un único tablero con el resultado del comando debajo
                }
            } 
            if (!terminar){
                System.out.print("$> ");
            }
        }
        sc.close();
    }

    //Ejecuta un comando guardando lo que imprime, para mostrarlo después debajo del tablero.
    private String ejecutarCapturando(String linea) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
        try {
            analizarComando(linea);
        } finally {
            System.setOut(original);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }

    //Limpia la terminal y pinta el tablero, seguido del último comando y su resultado.
    private void repintar(String comando, String salida) {
        System.out.print("\u001B[H\u001B[2J\u001B[3J");
        System.out.println(tablero);
        System.out.println();
        if (comando != null) {
            System.out.println("$> " + comando);
            System.out.print(salida);
        }
    }
    /*Método que interpreta el comando introducido y toma la accion correspondiente.
    * Parámetro: cadena de caracteres (el comando).
    */
    private void analizarComando(String comando){
        String[] partes = comando.trim().split("\\s+");
        switch(normalizar(partes[0])){
            case "comandos":
                if(partes.length > 2){
                    System.out.println("Argumentos incorrectos, uso: $> comandos [fichero]");
                    break;
                }
                ejecutarFichero(partes.length == 2 ? partes[1] : "comandos.txt");
                break;
            /*
            $> comandos || comandos <fichero>
            lanza un archivo con comandos
            */
            case "crear":{
                //comprobaciones 
                if(partes.length != 4 || !partes[1].equalsIgnoreCase("jugador")){
                    System.out.println("Argumentos incorrectos, uso: $> crear jugador nombreJugador tipoAvatar");
                    break;
                } //comprobacion argumentos
                if(jugadores.size() >= 4){
                    System.out.println("Ya hay 4 jugadores registrados");
                    break;
                } //comprobacion sobre cuantos jugadores hay registrados
                if(!partes[3].equalsIgnoreCase("coche") && !partes[3].equalsIgnoreCase("esfinge") //comprobacion del tipo de avatar
                        && !partes[3].equalsIgnoreCase("sombrero") && !partes[3].equalsIgnoreCase("pelota")){
                    System.out.println("El avatar introducido no es valido. Avatares validos: coche, esfinge, sombrero, pelota");
                    break;
                }
                boolean nombreRepetido = false, avatarRepetido = false;
                for(Jugador a : jugadores){
                    if(a.getNombre().equalsIgnoreCase(partes[2])) nombreRepetido = true;
                    if(a.getAvatar().getTipo().equalsIgnoreCase(partes[3])) avatarRepetido = true;
                }
                if(nombreRepetido){ //comprobacion del nombre en uso
                    System.out.println("Nombre ya en uso.");
                    break;
                }
                if(avatarRepetido){ //comprobacion del avatar en uso
                    System.out.println("Avatar ya en uso.");
                    break;
                }

                //crear jugador y añadirlo
                Jugador j = new Jugador(partes[2], partes[3], tablero.encontrar_casilla("salida"), avatares);
                jugadores.add(j);
                System.out.println(j);
                break;
            }
            /*
            $> crear jugador Maria pelota
            crea jugadores
            */
            case "jugador":
                if(jugadores.size() == 0){
                    System.out.println("No hay jugadores registrados");
                    break;
                }
                System.out.println(jugadores.get(turno));
                break;
            /*
            $> jugador
            indica el jugador que tiene el turno
            */
            case "listar":
                if(partes.length < 2 || partes.length > 3 || (partes.length == 3 && !normalizar(partes[1]).equals("edificios"))){
                    System.out.println("Argumentos incorrectos, uso: $> listar jugadores | enventa | edificios [grupo]");
                    break;
                }
                switch(normalizar(partes[1])){
                    case "jugadores": listarJugadores(); break;
                    case "avatares": listarAvatares(); break;
                    case "enventa": listarVenta(); break;
                    case "edificios":
                        if(partes.length == 3) listarEdificios(partes[2]);
                        else listarEdificios();
                        break;
                    default: System.out.println("Argumentos incorrectos, uso: $> listar jugadores | enventa | edificios [grupo]");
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
            */
            case "lanzar":{
                if(partes.length < 2 || partes.length > 3 || !partes[1].equalsIgnoreCase("dados")){
                    System.out.println("Error en el formato. Formato: lanzar dados [2+4]");
                    break;
                }
                if(partes.length == 2){
                    lanzarDados();
                    break;
                }
                String[] v = partes[2].split("\\+");
                if(v.length != 2){
                    System.out.println("Error en el formato. Formato: lanzar dados 2+4");
                    break;
                }
                try{
                    int d1 = Integer.parseInt(v[0]);
                    int d2 = Integer.parseInt(v[1]);
                    if(d1 < 1 || d1 > 6 || d2 < 1 || d2 > 6){
                        System.out.println("El valor de cada dado debe estar entre 1 y 6.");
                        break;
                    }
                    lanzarDados(d1, d2);
                }catch(NumberFormatException e){
                    System.out.println("Error en el formato. Los dados deben ser números: lanzar dados 2+4");
                }
                break;
            }
            /*
            $> lanzar dados
            lanza los dos dados de forma aleatorio moviendo al jugador esas posiciones (se repinta el tablero)

            $> lanzar dados 2+4
            los dos dados tienen un valor frozoso moviendo al jugador esas posiciones (se repinta el tablero)
            */
            case "acabar":
                if (partes.length != 2 || !partes[1].equalsIgnoreCase("turno")) {
                    System.out.println("Argumentos incorrectos, uso: $> acabar turno");
                    break;
                }
                acabarTurno();
                break;
            /*
            $> acabar turno
            el jugador actual decide que su turno ha acabado y el turno pasa al siguiente
            */
            case "salir":
                if(partes.length != 2 || !normalizar(partes[1]).equals("carcel")){
                    System.out.println("Argumentos incorrectos, uso: $> salir carcel");
                    break;
                }
                salirCarcel();
                break;
            /*
            $> salir cárcel
            el jugador sale de la carcel pagando si esta en ella
            */
            case "describir":
                if(partes.length < 2){
                    System.out.println("Argumentos incorrectos, uso: $> describir nombreCasilla | jugador nombre | avatar ID");
                    break;
                }
                if(normalizar(partes[1]).equals("jugador")){
                    if(partes.length != 3){
                        System.out.println("Argumentos incorrectos, uso: $> describir jugador nombreJugador");
                        break;
                    }
                    descJugador(partes);
                }
                else if(normalizar(partes[1]).equals("avatar")){
                    if(partes.length != 3){
                        System.out.println("Argumentos incorrectos, uso: $> describir avatar ID");
                        break;
                    }
                    descAvatar(partes[2]);
                }
                else{
                    if(partes.length != 2){
                        System.out.println("Argumentos incorrectos, uso: $> describir nombreCasilla");
                        break;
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
                    System.out.println("Argumentos incorrectos, uso: $> comprar nombreCasilla");
                    break;
                }
                comprar(partes[1]);
                break;
            /*
            $> comprar Solar12
            el jugador compra la casilla por su nombre o numero de solar
            */
            case "hipotecar":
                if(partes.length != 2){
                    System.out.println("Argumentos incorrectos, uso: $> hipotecar nombreCasilla");
                    break;
                }
                hipotecar(partes[1]);
                break;
            /* 
            $> hipotecar Solar12
            el jugador hipoteca la casilla por su nombre
            */
            case "deshipotecar":
                if(partes.length != 2){
                    System.out.println("Argumentos incorrectos, uso: $> deshipotecar nombreCasilla");
                    break;
                }
                deshipotecar(partes[1]);
                break;

            case "edificar":
                if(partes.length != 2){
                    System.out.println("Argumentos incorrectos, uso: $> edificar casa|hotel|piscina|pista_deporte");
                    break;
                }
                edificar(partes[1]);
                break;
            /*
            $> edificar casa
            el jugador edifica en la casilla en la que se encuentra su avatar
            */
            case "vender":
                if (partes.length != 4) {
                    System.out.println("Argumentos incorrectos, uso: $> vender casa|hotel|piscina|pista_deporte nombreCasilla cantidad");
                    break;
                }
                vender(partes[1], partes[2], partes[3]);
                break;
            
            case "ver":
                if(partes.length != 2 || !normalizar(partes[1]).equals("tablero")){
                    System.out.println("Argumentos incorrectos, uso: $> ver tablero");
                }
                break; //El tablero se repinta después de cada comando, por lo que ya queda en pantalla.
            /*
            $> ver tablero
            se muestra el tablero en pantalla
            */
            case "estadisticas":
                if (partes.length == 1){
                    estadisticas();
                    break;
                }
                else if (partes.length == 2){
                    estadisticasJugador(partes);
                    break;
                }
                System.out.println("Argumentos incorrectos, uso: $> estadisticas <jugador>");
                break;
            /*
            $> estadisticas
            Se muestran las estadísticas que están relacionadas con la evolución del juego

            $> estadisticas <jugador>
            Se muestran las estadísticas que están relacionadas con la evolución de un jugador
            */
            case "trato":
                try {
                    proponerTrato(comando);
                } catch (TratoException e) {
                    System.out.println("No se puede proponer el trato: " + e.getMessage());
                }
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
                    System.out.println("Argumentos incorrectos, uso: $> aceptar idTrato");
                    break;
                }
                try {
                    aceptarTrato(partes[1]);
                } catch (TratoException e) {
                    System.out.println("El trato no puede ser aceptado: " + e.getMessage());
                }
                break;
            /*
            $> aceptar trato20
            el jugador con el turno acepta un trato que le han propuesto
            */
            case "tratos":
                if (partes.length != 1) {
                    System.out.println("Argumentos incorrectos, uso: $> tratos");
                    break;
                }
                listarTratos();
                break;
            /*
            $> tratos
            lista los tratos propuestos al jugador con el turno
            */
            case "eliminar":
                if (partes.length != 2) {
                    System.out.println("Argumentos incorrectos, uso: $> eliminar idTrato");
                    break;
                }
                try {
                    eliminarTrato(partes[1]);
                } catch (TratoException e) {
                    System.out.println("No se puede eliminar el trato: " + e.getMessage());
                }
                break;
            /*
            $> eliminar trato20
            el jugador con el turno elimina un trato que ha propuesto y que no se ha aceptado
            */
            case "exit":
                terminar = true;
                break;
            /*
            $> exit
            acabar la partida
            */
            default:
                System.out.println("Caso incorrecto");
                break;
        }
    }
    /*
    Método que realiza las acciones asociadas al comando 'describir jugador'.
    Parámetro: comando introducido
    */
    private void descJugador(String[] partes) {
        if (partes.length < 2) {
            System.out.println("Argumentos incorrectos. Debes indicar el nombre del jugador.");
            return;
        }
        String nombre = partes[2];
        for (Jugador a : jugadores) {
            if (a.getNombre().equalsIgnoreCase(nombre)) {
                System.out.println(a.infoJugador());
                return;
            }
        }
        System.out.println("Jugador no registrado");
    }

    /*Método que realiza las acciones asociadas al comando 'describir avatar'.
    * Parámetro: id del avatar a describir.
    */
    private void descAvatar(String ID) {
        for(Avatar a : avatares){
            if(a.getId().equalsIgnoreCase(ID)){
                System.out.println("{\n\ttipo: " + a.getTipo()
                        + ",\n\tjugador: " + a.getJugador().getNombre()
                        + ",\n\tcasilla: " + a.getLugar().getNombre()
                        + "\n}");
                return;
            }
        }
        System.out.println("No existe ningún avatar con el ID " + ID + ".");
    }

    /* Método que realiza las acciones asociadas al comando 'describir nombre_casilla'.
    * Parámetros: nombre de la casilla a describir.
    */
    private void descCasilla(String nombre) {
        Casilla encontrar = tablero.encontrar_casilla(nombre);
        if(encontrar == null){
            System.out.println("Casilla no encontrada");
            return;
        }
        System.out.println(encontrar.infoCasilla());
    }

    //Método que ejecuta todas las acciones relacionadas con el comando 'lanzar dados'.
    private void lanzarDados() { //de forma aleatoria
        int d1 = dado1.hacerTirada();
        int d2 = dado2.hacerTirada();
        lanzarDados(d1, d2);
    }
    
        private void lanzarDados(int d1, int d2){ //de forma forzosa
        //comprobaciones
        if(jugadores.size() < 2){
            System.out.println("Se necesitan al menos 2 jugadores para jugar");
            return;
        }
        Jugador jugadorActual = jugadores.get(turno);
        if(tirado){
            System.out.println(jugadorActual.getNombre() + " ya ha tirado los dados");
            return;
        }
        if(!solvente){
            System.out.println(jugadorActual.getNombre() + " tiene deudas pendientes, no puede lanzar los dados");
            return;
        }
        tirado = true;
        //el jugador esta en la carcel
        if(jugadorActual.getEnCarcel()){
            if(d1 == d2){
                //el jugador saca dobles y sale de la carcel
                jugadorActual.setEnCarcel(false);
                jugadorActual.setTiradasCarcel(0);
                System.out.println(jugadorActual.getNombre() + " saca dobles y sale de la carcel");
            }
            else{
                //el jugador no saca dobles y sigue en la carcel o completo su tercera tirada y paga para salir de la carcel
                jugadorActual.setTiradasCarcel(jugadorActual.getTiradasCarcel() + 1);
                if(jugadorActual.getTiradasCarcel() == 3){
                    if(jugadorActual.getFortuna() < Valor.PRECIO_SALIR_CARCEL){
                        solvente = false; //debe declararse en bancarrota (no implementado)
                        System.out.println(jugadorActual.getNombre() + " no puede pagar y debe declararse en bancarrota.");
                        return;
                    }
                    jugadorActual.sumarGastos(Valor.PRECIO_SALIR_CARCEL);
                    jugadorActual.getEstadisticas().sumarPagoTasasImpuestos(Valor.PRECIO_SALIR_CARCEL);
                    jugadorActual.setEnCarcel(false);
                    jugadorActual.setTiradasCarcel(0);
                    System.out.println(jugadorActual.getNombre() + " paga 500.000€ y sale de la carcel.");
                }
                else{
                    System.out.println(jugadorActual.getNombre() + " sigue en la carcel.");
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
                    System.out.println(jugadorActual.getNombre() + " saca dobles por tercera vez y va a la carcel.");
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
            System.out.println(jugadorActual.getNombre() + " debe hipotecar alguna propiedad o declararse en bancarrota.");
        }
        if(destino.getNombre().equalsIgnoreCase("IrCarcel")){ //cae en la casilla IrCarcel
            jugadorActual.encarcelar(tablero.getPosiciones());
            System.out.println("El avatar se coloca en la casilla de Cárcel.");
        }
        if(jugadorActual.getEnCarcel()){ //encarcelado por la casilla IrCarcel o por una carta
            tirado = true;
            lanzamientos = 0;
        }
    }

    /*Método que ejecuta todas las acciones realizadas con el comando 'comprar nombre_casilla'.
    * Parámetro: cadena de caracteres con el nombre de la casilla.
     */
    private void comprar(String nombre) {
        if(jugadores.isEmpty()){
            System.out.println("No hay jugadores registrados");
            return;
        }
        Jugador jugadorActual = jugadores.get(turno);
        Casilla casilla = tablero.encontrar_casilla(nombre);
        if(casilla == null){
            System.out.println("No existe la casilla " + nombre);
            return;
        }
        if (casilla instanceof Propiedad){
            ((Propiedad) casilla).comprar(jugadorActual);
        } else {
            System.out.println("La casilla " + nombre + " no se puede comprar.");
        }
    }

    //Si el jugador tiene una deuda y ya puede pagarla, la salda y vuelve a ser solvente.
    private void intentarSaldarDeuda(Jugador j) {
        if (solvente || j.getDeuda() <= 0) return;
        if (j.getFortuna() < j.getDeuda()) {
            System.out.println(j.getNombre() + " aún debe " + (long) j.getDeuda() + "€. Debe hipotecar o vender más.");
            return;
        }
        float d = j.getDeuda();
        j.sumarGastos(d);
        if (j.getAcreedor() != null) {
            j.getAcreedor().sumarFortuna(d);
            j.getEstadisticas().sumarPagoAlquileres(d);
            j.getAcreedor().getEstadisticas().sumarCobroAlquileres(d);
            System.out.println(j.getNombre() + " salda su deuda de " + (long) d + "€ con " + j.getAcreedor().getNombre() + ".");
        } else {
            Casilla parking = tablero.encontrar_casilla("Parking");
            if (parking instanceof Parking) {
                ((Parking) parking).sumarValor(d);
            }
            j.getEstadisticas().sumarPagoTasasImpuestos(d);
            System.out.println(j.getNombre() + " salda su deuda de " + (long) d + "€ con el Parking.");
        }
        j.limpiarDeuda();
        solvente = true;
    }
    /*Método que ejecuta todas las acciones realizadas con el comando 'hipotecar nombre_casilla'.
    * Parámetro: cadena de caracteres con el nombre de la casilla.
     */
     private void hipotecar(String nombreCasilla) {
        if (jugadores.isEmpty()) {
            System.out.println("No hay jugadores registrados");
            return;
        }
        Jugador jugadorActual = jugadores.get(turno);
        Casilla casilla = this.tablero.encontrar_casilla(nombreCasilla);
        if (casilla == null) {
            System.out.println("La casilla " + nombreCasilla + " no existe.");
            return;
        }
        if (casilla instanceof Propiedad){
            ((Propiedad) casilla).hipotecarCasilla(jugadorActual);
            intentarSaldarDeuda(jugadorActual);
        } else {
            System.out.println("La casilla " + nombreCasilla + " no se puede hipotecar.");
        }
    }
    /*Método que ejecuta todas las acciones realizadas con el comando 'deshipotecar nombre_casilla'.
    * Parámetro: cadena de caracteres con el nombre de la casilla.
     */
    private void deshipotecar(String nombreCasilla) {
        if (jugadores.isEmpty()) {
            System.out.println("No hay jugadores registrados");
            return;
        }
        Jugador jugadorActual = jugadores.get(turno);
        Casilla casilla = this.tablero.encontrar_casilla(nombreCasilla);
        if (casilla == null) {
            System.out.println("La casilla " + nombreCasilla + " no existe.");
            return;
        }
        if (casilla instanceof Propiedad) {
            ((Propiedad) casilla).deshipotecarCasilla(jugadorActual);
        } else {
            System.out.println("La casilla " + nombreCasilla + " no se puede deshipotecar.");
        }
    }

    /*Método que ejecuta todas las acciones realizadas con el comando 'edificar tipo_edificio'.
    * Se edifica en la casilla en la que se encuentra el avatar del jugador que tiene el turno.
     */
    private void edificar(String tipoEdificio) {
        if(jugadores.isEmpty()){
            System.out.println("No hay jugadores registrados");
            return;
        }
        String tipo = tipoEdificioNormalizado(tipoEdificio);
        if(tipo == null){
            System.out.println("Tipo de edificio incorrecto. Tipos: casa, hotel, piscina, pista_deporte.");
            return;
        }
        Jugador jugadorActual = jugadores.get(turno);
        Casilla lugar = jugadorActual.getAvatar().getLugar();
        if (lugar instanceof Solar) {
            ((Solar) lugar). edificar(tipo, jugadorActual);
        } else {
            System.out.println("No se puede edificar en " + lugar.getNombre() + " porque no es un solar.");
        }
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


    private void vender(String tipoEdificio, String nombreCasilla, String cantidadStr) {
        if (jugadores.isEmpty()) {
            System.out.println("No hay jugadores registrados");
            return;
        }
        String tipo = tipoEdificioNormalizado(tipoEdificio);
        if (tipo == null) {
            System.out.println("Tipo de edificio incorrecto. Tipos: casa, hotel, piscina, pista_deporte.");
            return;
        }
        int cantidad;
        try {
            cantidad = Integer.parseInt(cantidadStr);
        } catch (NumberFormatException e) {
            System.out.println("La cantidad debe ser un número entero.");
            return;
        }
        Jugador jugadorActual = jugadores.get(turno);
        Casilla casilla = tablero.encontrar_casilla(nombreCasilla);
        if (casilla == null) {
            System.out.println("No existe la casilla " + nombreCasilla);
            return;
        }
        if (casilla instanceof Solar) {
            ((Solar) casilla).venderEdificios(tipoEdificio, cantidad, jugadorActual);
            intentarSaldarDeuda(jugadorActual);
        } else {
            System.out.println("No se pueden vender edificios en " + nombreCasilla + " porque no es un solar.");
        }
    }

    //Método que ejecuta todas las acciones relacionadas con el comando 'salir carcel' pagando la cantidad de 500.000€. 
    private void salirCarcel() {
        if(jugadores.size() < 2){
            System.out.println("Se necesitan al menos dos jugadores para jugar");
            return;
        }
        Jugador jugadorActual = jugadores.get(turno);
        if(!jugadorActual.getEnCarcel()){
            System.out.println(jugadorActual.getNombre() + " no se encuentra en la carcel");
            return;
        }
        if(tirado){
            System.out.println(jugadorActual.getNombre() + " ya ha lanzado los dados en este turno");
            return;
        }
        if(jugadorActual.getFortuna() < Valor.PRECIO_SALIR_CARCEL){
            System.out.println(jugadorActual.getNombre() + " no posee el dinero suficiente para salir de la carcel");
            return;
        }
        jugadorActual.sumarGastos(Valor.PRECIO_SALIR_CARCEL);
        jugadorActual.setEnCarcel(false);
        jugadorActual.setTiradasCarcel(0);
        System.out.println(jugadorActual.getNombre() + " paga 500.000€ y sale de la cárcel. Puede lanzar los dados.");
    }

    // Método que realiza las acciones asociadas al comando 'listar enventa'.

    //Método que realiza las acciones asociadas al comando 'listar edificios'.
    // Con argumentos
    private void listarEdificios(String color) {
        for (Grupo g : tablero.getGrupos().values()) {
            if (normalizar(g.getColorGrupo()).equals(normalizar(color))) {
                System.out.println(g.infoEdificios());
                return;
            }
        }
        System.out.println("No existe el grupo " + color + ".");
    }

    // Sin argumentos
    private void listarEdificios() {
        ArrayList<Edificio> edificios = new ArrayList<>();
        for (Jugador j : jugadores) {
            edificios.addAll(j.getEdificios());
        }
        if (edificios.isEmpty()) {
            System.out.println("No hay edificios construidos.");
            return;
        }
        for (int i = 0; i < edificios.size(); i++) {
            System.out.println(edificios.get(i).infoEdificio() + (i < edificios.size() - 1 ? "," : ""));
        }
    }

    //Método que realiza las acciones asociadas al comando 'listar edificios grupo'.
    private void listarVenta() {
    if (banca.getPropiedades().isEmpty()) {
        System.out.println("No hay propiedades en venta.");
        return;
    }
    ArrayList<Casilla> enVenta = banca.getPropiedades();
    for (int i = 0; i < enVenta.size(); i++) {
        Casilla c = enVenta.get(i);
        if (c instanceof Propiedad) {
            System.out.println(((Propiedad) c).casEnVenta() + (i < enVenta.size() - 1 ? "," : ""));
        }
    }
}

    // Método que realiza las acciones asociadas al comando 'listar jugadores'.
    private void listarJugadores() {
        if(jugadores.size() == 0){
            System.out.println("No hay jugadores registrados");
            return;
        }
        for(int i = 0; i < jugadores.size(); i++){
            System.out.println(jugadores.get(i).infoJugador() + (i < jugadores.size() - 1 ? "," : ""));
        }
    }

    //Método que ejecuta los comandos de un fichero (uno por línea), mostrando cada comando antes de ejecutarlo.
    private void ejecutarFichero(String ruta) {
        try{
            for(String linea : Files.readAllLines(Paths.get(ruta))){
                linea = linea.trim();
                if(linea.isEmpty()) continue;
                System.out.println(linea);
                analizarComando(linea);
                if(terminar) return;
            }
        }catch(IOException e){
            System.out.println("No se puede leer el fichero " + ruta);
        }
    }

    // Método que realiza las acciones asociadas al comando 'listar avatares'.
    private void listarAvatares() {
        if (avatares.isEmpty()) {
            System.out.println("No hay avatares registrados.");
            return;
        }
        for (int i = 0; i < avatares.size(); i++) {
            Avatar a = avatares.get(i);
            System.out.println("{\n"
                    + "\tid: " + a.getId() + ",\n"
                    + "\ttipo: " + a.getTipo() + ",\n"
                    + "\tjugador: " + a.getJugador().getNombre() + ",\n"
                    + "\tcasilla: " + a.getLugar().getNombre() + "\n"
                    + "}" + (i < avatares.size() - 1 ? "," : ""));
        }
    }

    // Método que realiza las acciones asociadas al comando 'acabar turno'.
    

    private void acabarTurno() {
        // Comprobar que hay jugadores registrados.
        if (jugadores.isEmpty()) {
            System.out.println("No hay jugadores registrados");
            return;
        }

        // Comprobar si el jugador actual tiene deudas pendientes.
        if (!solvente) {
            System.out.println("El jugador actual tiene deudas pendientes y no puede acabar el turno.");
            return;
        }

        // Comprobar si el jugador actual ha tirado los dados.
        if (!tirado) {
            System.out.println("Debes lanzar los dados antes de acabar el turno.");
            return;
        }

        // Pasar el turno al siguiente jugador.
        turno = (turno + 1) % jugadores.size();

        // Reiniciar las variables para el nuevo turno.
        tirado = false;
        lanzamientos = 0;
        solvente = true;

        // Mostrar el jugador que tiene el turno.
        System.out.println("El jugador actual es " + jugadores.get(turno).getNombre() + ".");

        // Mostrar automáticamente los tratos que le han propuesto.
        if (!tratosPropuestosA(jugadores.get(turno)).isEmpty()) {
            System.out.println("Tienes tratos pendientes:");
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
    private void proponerTrato(String comando) throws TratoException {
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
        System.out.println(t.pregunta() + " (" + t.getId() + ")");
    }

    // $> aceptar <idTrato>: solo lo puede aceptar el jugador al que se le propuso, en su turno.
    private void aceptarTrato(String id) throws TratoException {
        if (jugadores.isEmpty()) throw new TratoException("no hay jugadores registrados.");
        Jugador actual = jugadores.get(turno);
        Trato t = buscarTrato(id);
        if (t == null || t.getRecibe() != actual) {
            throw new TratoException("no tienes ningún trato propuesto con id " + id + ".");
        }
        t.comprobar(); //Si falla, el trato sigue pendiente.
        t.ejecutar();
        tratos.remove(t);
        System.out.println("Se ha aceptado el siguiente trato con " + t.getPropone().getNombre() + ": le doy "
                + t.loQueDaQuienRecibe() + " y " + t.getPropone().getNombre() + " me da " + t.loQueDaQuienPropone() + ".");
    }

    // $> tratos: lista los tratos propuestos al jugador con el turno.
    private void listarTratos() {
        if (jugadores.isEmpty()) {
            System.out.println("No hay jugadores registrados");
            return;
        }
        ArrayList<Trato> lista = tratosPropuestosA(jugadores.get(turno));
        if (lista.isEmpty()) {
            System.out.println("No tienes tratos propuestos.");
            return;
        }
        for (int i = 0; i < lista.size(); i++) {
            System.out.println(lista.get(i) + (i < lista.size() - 1 ? "," : ""));
        }
    }

    // $> eliminar <idTrato>: solo el jugador que lo propuso puede eliminarlo.
    private void eliminarTrato(String id) throws TratoException {
        if (jugadores.isEmpty()) throw new TratoException("no hay jugadores registrados.");
        Trato t = buscarTrato(id);
        if (t == null) throw new TratoException("no existe el trato " + id + ".");
        if (t.getPropone() != jugadores.get(turno)) {
            throw new TratoException("solo " + t.getPropone().getNombre() + " puede eliminar el " + t.getId() + ".");
        }
        tratos.remove(t);
        System.out.println("Se ha eliminado el " + t.getId() + ".");
    }



    private static String normalizar(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase();
    }

    // Método que realiza las acciones de 'estadisticas'
    private void estadisticas(){
        if(jugadores.isEmpty()){
            System.out.println("No hay jugadores registrados");
            return;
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

        System.out.println("{\n\tcasillaMasRentable: " + nombreRentable
                + ",\n\tgrupoMasRentable: " + nombreGrupo
                + ",\n\tcasillaMasFrecuentada: " + nombreFrecuentado
                + ",\n\tjugadorMasVueltas: " + vueltas.getNombre()
                + ",\n\tjugadorEnCabeza: " + cabeza.getNombre()
                + "\n}");
    }

    // Método que realiza las acciones de 'estadisticas <jugador>'
    private void estadisticasJugador(String[] partes){
        if(partes.length != 2){
            System.out.println("Argumentos incorrectos, uso: $> estadistidas <jugador>");
            return;
        }
        for(Jugador j : jugadores){
            if(j.getNombre().equalsIgnoreCase(partes[1])){
                System.out.println(j.getEstadisticas());
                return;
            }
        }
        System.out.println("El jugador no esta registrado");
    }
}
