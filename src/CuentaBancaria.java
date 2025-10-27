import java.io.*;
import java.util.Scanner;

// Controla la interacción por consola con el usuario para gestionar la cuenta bancaria.
public class CuentaBancaria implements Serializable {
    // Ruta donde se guarda/lee la cuenta serializada
    static final String RUTA_DATOS = "datos/cuenta.dat";

    // Instancia de la cuenta activa en la sesión
    private Cuenta cuenta;

    // Al crear la app, intenta cargar una cuenta previa; si no existe, pide datos y crea una nueva
    public CuentaBancaria() {
        Scanner sc = new Scanner(System.in);

        Cuenta cargada = cargarCuenta();
        if (cargada != null) {
            this.cuenta = cargada;
            System.out.println("Cuenta cargada correctamente.");
        } else {
            System.out.println("No se encontró una cuenta guardada. Se creará una nueva cuenta.");
            System.out.print("Ingrese el DNI del cliente: ");
            String dni = sc.nextLine().trim();
            System.out.print("Ingrese el nombre del cliente: ");
            String nombre = sc.nextLine().trim();
            System.out.print("Ingrese el numero de la cuenta: ");
            int numCuenta = sc.nextInt();
            this.cuenta = new Cuenta(new Cliente(dni, nombre, numCuenta ));
            System.out.println("Cuenta creada para " + nombre + " (" + dni + "). Y su numero de cuenta: " + numCuenta );
        }
    }

    // Bucle principal de la aplicación de consola con un menú de opciones
    public void ejecutar() {
        int opcion = 0;
        Scanner sc = new Scanner(System.in);

        do {
            System.out.println("\n--- Menú de la Cuenta Bancaria ---");
            System.out.println("1. Ingresar dinero");
            System.out.println("2. Retirar dinero");
            System.out.println("3. Ver saldo");
            System.out.println("4. Ver movimientos");
            System.out.println("5. Exportar a CSV");
            System.out.println("6. Exportar a XML");
            System.out.println("7. Exportar a JSON");
            System.out.println("8. Salir");
            System.out.print("Seleccione una opción: ");

            String linea = sc.nextLine();
            try {
                // Conversión de la opción introducida; si no es número, se captura la excepción
                opcion = Integer.parseInt(linea);
            } catch (NumberFormatException e) {
                System.out.println("Opción no válida. Intente de nuevo.");
                continue;
            }

            try {
                // Ejecuta la acción correspondiente a la opción elegida
                switch (opcion) {
                    case 1:
                        System.out.print("Ingrese la cantidad a ingresar: ");
                        String ing = sc.nextLine();
                        System.out.print("Ingrese el concepto: ");
                        String concepto = sc.nextLine();
                        try {
                            double ingreso = Double.parseDouble(ing);
                            cuenta.ingresarDinero(ingreso,concepto);
                            System.out.println("Ingreso realizado. Saldo actual: " + cuenta.getSaldo() + "€");
                        } catch (NumberFormatException ex) {
                            System.out.println("Cantidad no válida.");
                        }
                        break;
                    case 2:
                        System.out.print("Ingrese la cantidad a retirar: ");
                        String ret = sc.nextLine();
                        System.out.print("Ingrese el concepto del retiro: ");
                        String conceptoRet = sc.nextLine();
                        try {
                            double retiro = Double.parseDouble(ret);
                            cuenta.retirarDinero(retiro, conceptoRet);
                            System.out.println("Operación realizada. Saldo actual: " + cuenta.getSaldo() + "€");
                        } catch (NumberFormatException ex) {
                            System.out.println("Cantidad no válida.");
                        }
                        break;
                    case 3:
                        // Consulta rápida del saldo
                        System.out.println("Saldo actual: " + cuenta.getSaldo() + "€");
                        break;
                    case 4:
                        // Muestra todos los movimientos registrados
                        System.out.println("Movimientos:");
                        cuenta.getMovimientos().forEach(System.out::println);
                        break;
                    case 5:
                        // Exportación del historial a formato CSV
                        cuenta.exportarCSV("movimientos.csv");
                        System.out.println("Movimientos exportados a datos/movimientos.csv");
                        break;
                    case 6:
                        // Exportación a formato XML
                        cuenta.exportarXML("movimientos.xml");
                        System.out.println("Movimientos exportados a datos/movimientos.xml");
                        break;
                    case 7:
                        // Exportación a formato JSON
                        cuenta.exportarJSON("movimientos.json");
                        System.out.println("Movimientos exportados a datos/movimientos.json");
                        break;
                    case 8:
                        // Opción de salida del programa
                        System.out.println("Saliendo...");
                        break;
                    default:
                        System.out.println("Opción no válida. Intente de nuevo.");
                }
            } catch (Exception e) {
                // Captura genérica para evitar que la app termine por una excepción no controlada
                System.out.println("Error: " + e.getMessage());
            }
        } while (opcion != 8);

        // Al salir del bucle (opción 8), se intenta guardar la cuenta en disco
        try {
            guardarCuenta(cuenta);
            System.out.println("Cuenta guardada correctamente en " + RUTA_DATOS);
        } catch (Exception e) {
            System.out.println("Error al guardar la cuenta: " + e.getMessage());
        }
    }

    // Intenta cargar la cuenta previamente guardada desde 'datos/cuenta.dat'
    private Cuenta cargarCuenta() {
        File archivo = new File(RUTA_DATOS);
        if (!archivo.exists()) {
            // Si no hay archivo, no hay cuenta previa que cargar
            return null;
        }
        // Lee un objeto serializado desde el archivo
        try (ObjectInputStream input = new ObjectInputStream(new FileInputStream(archivo))) {
            Object obj = input.readObject();
            if (obj instanceof Cuenta) {
                return (Cuenta) obj;
            } else {
                System.out.println("El archivo no contiene una Cuenta válida.");
                return null;
            }
        } catch (Exception e) {
            System.out.println("Error al cargar la cuenta: " + e.getMessage());
            return null;
        }
    }

    // Guarda la cuenta actual en 'datos/cuenta.dat' usando serialización Java
    private void guardarCuenta(Cuenta cuenta) throws IOException {
        // Asegura que la carpeta existe
        File carpeta = new File("datos");
        if (!carpeta.exists()) carpeta.mkdirs();
        File archivo = new File(carpeta, "cuenta.dat");

        // Escribe el objeto 'cuenta' en el archivo
        try (ObjectOutputStream output = new ObjectOutputStream(new FileOutputStream(archivo))) {
            output.writeObject(cuenta);
        }
    }

    // Método estático de conveniencia para lanzar la app desde Main
    public static void ejecutarApp() {
        CuentaBancaria app = new CuentaBancaria();
        app.ejecutar();
    }
}