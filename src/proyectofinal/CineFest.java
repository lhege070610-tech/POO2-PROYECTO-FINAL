package proyectofinal;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeSet;

// ==================== INTERFACES ====================
// Interfaz para calcular el costo de las actividades y calcular descuentos
interface Cobrable {
    double calcularCobro(int personas) throws DatosInvalidosException;
}
interface Descontable {
    double calcularDescuento(int personas) throws DatosInvalidosException;
}


// ==================== EXCEPCIONES ====================

//excepcion personalizada para datos incorrectos
class DatosInvalidosException extends Exception {
    public DatosInvalidosException(String mensaje) {
        super(mensaje);
    }
}

//Excepcion personalizada para codigos repetidos
class CodigoDuplicadoException extends Exception {
    public CodigoDuplicadoException(String codigo) {
        super("Ya existe una actividad con el codigo " + codigo);
    }
}


// ==================== CLASE PADRE ====================
// Clase abstracta que contiene los datos comunes de las actividades
// Implementa Cobrable, por lo que sus hijas deben calcular el cobro
abstract class Actividad implements Cobrable {

    //atributos privados 
    private String codigo;
    private String nombre;
    private double precio;

    // Constructor de la clase padre
    public Actividad(String codigo, String nombre, double precio) throws DatosInvalidosException {

        //validar que el codigo y el nombre no esten vacios
        if (codigo == null || codigo.trim().isEmpty() || nombre == null || nombre.trim().isEmpty()) {
            throw new DatosInvalidosException("El codigo y el nombre son obligatorios");
        }

        //Guardar los valores recibidos
        this.codigo = codigo.trim().toUpperCase();
        this.nombre = nombre.trim();
        this.precio = precio;
    }

    //getters 
    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public double getPrecio() {
        return precio;
    }

    //Cada clase hija debe indicar su tipo de actividad
    public abstract String getTipo();

    // Metodo heredado que valida la cantidad de personas
    protected void validarPersonas(int personas, int maximo) throws DatosInvalidosException {
        if (personas < 1 || personas > maximo) {
            throw new DatosInvalidosException("Se permiten de 1 a " + maximo + " personas.");
        }
    }
}


// ==================== CLASE PROYECCION ====================

//hereda de actividad e implementa Descontable
class Proyeccion extends Actividad implements Descontable {

    // Constructor que establece un precio de $120 por persona
    public Proyeccion(String codigo, String nombre) throws DatosInvalidosException {
        super(codigo, nombre, 120);
    }

    // Sobrescribe el metodo abstracto de Actividad
    @Override
    public String getTipo() {
        return "Proyeccion";
    }

    // Calcula el desc del 10% desde 4 boletos
    @Override
    public double calcularDescuento(int personas) throws DatosInvalidosException {
        validarPersonas(personas, 6);

        if (personas >= 4) {
            return personas * getPrecio() * 0.10;
        } else {
            return 0;
        }
    }

    //Calcula el cobro final de la proyeccion
    @Override
    public double calcularCobro(int personas) throws DatosInvalidosException {
        validarPersonas(personas, 6);

        double subtotal = personas * getPrecio();
        double descuento = calcularDescuento(personas);

        return subtotal - descuento;
    }
}


// ==================== CLASE TALLER ====================

//Hereda de Actividad e implementa Descontable
class Taller extends Actividad implements Descontable {

    // Constructor: establece un precio de $350 por persona
    public Taller(String codigo, String nombre) throws DatosInvalidosException {
        super(codigo, nombre, 350);
    }
    @Override
    public String getTipo() {
        return "Taller";
    }

    // Aplica un descuento del 5% cuando participan 3 personas
    @Override
    public double calcularDescuento(int personas) throws DatosInvalidosException {
        validarPersonas(personas, 3);

        if (personas == 3) {
            return personas * getPrecio() * 0.05;
        } else {
            return 0;
        }
    }

    // Calcula el cobro final del taller
    @Override
    public double calcularCobro(int personas) throws DatosInvalidosException {
        validarPersonas(personas, 3);

        double subtotal = personas * getPrecio();
        double descuento = calcularDescuento(personas);

        return subtotal - descuento;
    }
}


// ==================== CLASE CONFERENCIA ====================

//hereda de Actividad pero no implementa Descontable
class Conferencia extends Actividad {

    // Constructor: establece un precio de $200 por persona
    public Conferencia(String codigo, String nombre) throws DatosInvalidosException {
        super(codigo, nombre, 200);
    }

    @Override
    public String getTipo() {
        return "Conferencia";
    }

    // Calcula el cobro sin aplicar descuentos
    @Override
    public double calcularCobro(int personas) throws DatosInvalidosException {
        validarPersonas(personas, 5);
        return personas * getPrecio();
    }
}


// ==================== MAIN ====================
public class CineFest {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        //COLECCION 1: HashMap para guardar actividades por codigo
        Map<String, Actividad> catalogo = new HashMap<>();

        //COLECCION 2: ArrayList para guardar el historial de compras
        List<String> compras = new ArrayList<>();

        // COLECCION 3: TreeSet para clientes sin repetir y ordenados
        Set<String> clientes = new TreeSet<>();

        // Variable de total de ventas y de opcion para el menú
        double totalVentas = 0;
        int opcion = 0;

        // Repetir el menu hasta que el usuario elija salir
        while (opcion != 6) {
            mostrarMenu();
            try {
                opcion = leerEntero(sc);
                // Ejecutar una accion dependiendo de la opcion
                switch (opcion) {
                    case 1:
                        registrarActividad(sc, catalogo);
                        break;
                    case 2:
                        mostrarActividades(catalogo);
                        break;
                    case 3:
                        //sumar el total de la compra al total vendido
                        totalVentas += comprar(sc, catalogo, compras, clientes);
                        break;
                    case 4:
                        mostrarCompras(compras, totalVentas);
                        break;
                    case 5:
                        System.out.println("Clientes sin repetir: " + clientes);
                        break;

                    case 6:
                        System.out.println("Cerrando el progma...");
                        break;
                    default:
                        System.out.println("Opcion no valida");
                }

            //excepcion de Java si el usuario escribe texto en lugar de un numero
            } catch (NumberFormatException e) {
                System.out.println("Error: debes escribir un numero entero");

            //excepcion personalizada para datos incorrectos
            } catch (DatosInvalidosException e) {
                System.out.println("Error: " + e.getMessage());

            //Excepcion personalizada para codigos duplicados
            } catch (CodigoDuplicadoException e) {
                System.out.println("Error: " + e.getMessage());

            // Excepcion de Java para actividades inexistentes
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }


    // ==================== MOSTRAR MENU====================
    public static void mostrarMenu() {
        System.out.println("\n===== CINEFEST =====");
        System.out.println("1. Registrar actividad");
        System.out.println("2. Mostrar actividades");
        System.out.println("3. Comprar entradas");
        System.out.println("4. Mostrar compras y total vedido");
        System.out.println("5. Mostrar clientes sin repetir");
        System.out.println("6. Salir");
        System.out.print("Elige una opcion: ");
    }


    // ==================== LEER ENTEROS ====================

    // Lee un texto y lo convierte a numero entero
    // Si no es un numero, Java lanza NumberFormatException
    public static int leerEntero(Scanner sc) {
        return Integer.parseInt(sc.nextLine().trim());
    }


    // ==================== REGISTRAR ACTIVIDAD ====================

    // Registra nuevas actividades en el HashMap
    // throws indica que el metodo puede lanzar estas excepciones
    public static void registrarActividad(Scanner sc, Map<String, Actividad> catalogo) throws DatosInvalidosException, CodigoDuplicadoException {

        System.out.print("Tipo (1 = Proyeccion, 2 = Taller, 3 = Conferencia): ");
        int tipo = leerEntero(sc);

        // Validar el tipo seleccionado
        if (tipo < 1 || tipo > 3) {
            throw new DatosInvalidosException("Tipo de actividad no valido");
        }

        // Pedir los datos de la actividad
        System.out.print("Codigo: ");
        String codigo = sc.nextLine().trim().toUpperCase();

        System.out.print("Nombre de la actividad: ");
        String nombre = sc.nextLine();

        // containsKey Para verificar si el codigo ya existe en el HashMap
        if (catalogo.containsKey(codigo)) {
            throw new CodigoDuplicadoException(codigo);
        }

        // Variable de la clase padre: permite guardar cualquier clase hija
        Actividad actividad;

        //Crear el objeto segun el tipo seleccionado
        if (tipo == 1) {
            actividad = new Proyeccion(codigo, nombre);
        } else if (tipo == 2) {
            actividad = new Taller(codigo, nombre);
        } else {
            actividad = new Conferencia(codigo, nombre);
        }

        // put agrega el codigo y el objeto al HashMap
        catalogo.put(actividad.getCodigo(), actividad);

        System.out.println("actividad registrada: " + actividad.getNombre());
    }


    // ==================== MOSTRAR ACTIVIDADES ====================

    // Muestra todas las actividades registradas
    public static void mostrarActividades(Map<String, Actividad> catalogo) {

        // Comprobar si el HashMap esta vacio
        if (catalogo.isEmpty()) {
            System.out.println("No hay actividades registradas");
            return;
        }

        System.out.println("--- ACTIVIDADES ---");

        // values obtiene todos los objetos guardados en el HashMap
        for (Actividad actividad : catalogo.values()) {
            System.out.println(actividad.getCodigo() + " - " + actividad.getNombre() + " (" + actividad.getTipo() + ") -$" + actividad.getPrecio() + " por persona");
        }
    }


    // ==================== COMPRAR ENTRADAS ====================

    // Registra compras y devuelve el total pagado
    public static double comprar(Scanner sc, Map<String, Actividad> catalogo, List<String> compras, Set<String> clientes) throws DatosInvalidosException {

        // Solicitar y validar el nombre del cliente
        System.out.print("Nombre del cliente: ");
        String cliente = sc.nextLine().trim();

        if (cliente.isEmpty()) {
            throw new DatosInvalidosException("El nombre del cliente es obligatorio");
        }

        //Solicitar el codigo de la actividad
        System.out.print("Codigo de la actividad: ");
        String codigo = sc.nextLine().trim().toUpperCase();

        // get busca la actividad en el HashMap utilizando su codigo
        Actividad actividad = catalogo.get(codigo);

        //Si get devuelve null, significa que no encontro la actividad
        if (actividad == null) {
            throw new IllegalArgumentException("No existe el codigo " + codigo);
        }

        //Solicitar cantidad de entradas o participantes
        System.out.print("Cantidad de personas: ");
        int personas = leerEntero(sc);

        // POLIMORFISMO:
        // se ejecuta calcularCobro de Proyeccion, Taller o Conferenciasegun el tipo real del objeto encontrado
        double total = actividad.calcularCobro(personas);

        // Guardar la compra en el ArrayList solo se llega aqui si todos los datos fueron validos
        compras.add(cliente + " - " + actividad.getNombre() + " - " + personas + " persona(s) - $" + total);

        // Guardar al cliente en el TreeSet
        // Si el nombre exacto ya existe no se vuelve a agregar
        clientes.add(cliente);

        System.out.println("Compra registrada. Total: $" + total);

        // Devolver el importe para sumarlo a totalVentas
        return total;
    }

    // ==================== MOSTRAR COMPRAS ====================

    // Muestra el historial de compras y el total acumulado
    public static void mostrarCompras(List<String> compras, double totalVentas) {

        // Comprobar si el ArrayList esta vacio
        if (compras.isEmpty()) {
            System.out.println("Todavia no hay compras.");
        } else {

            System.out.println("\n--- HISTORIAL DE COMPRAS ---");

            // Recorrer todas las compras registradas
            for (String compra : compras) {
                System.out.println(compra);
            }
        }
        // Mostrar los ingresos acumulados
        System.out.println("Total vendido: $" + totalVentas);
    }
}
