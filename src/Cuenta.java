import java.io.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale; // Para forzar el separador decimal con punto

// Modelo de una cuenta bancaria con operaciones de ingreso/retirada y exportaciones a CSV/XML/JSON.
public class Cuenta implements Serializable {

    // Saldo actual de la cuenta
    private double saldo;
    // Cliente titular de la cuenta
    private Cliente cliente;
    // Historial de movimientos asociados a la cuenta
    private List<Movimientos> movimientos;

    private String concepto;

    // Crea una cuenta para un cliente con saldo inicial 0 y lista de movimientos vacía
    public Cuenta(Cliente cliente) {
        this.saldo = 0.0;
        this.cliente = cliente;
        this.movimientos = new ArrayList<>();
    }

    // Métodos sincronizados para asegurar coherencia si hubiera acceso concurrente

    public synchronized double getSaldo() {
        return saldo;
    }

    public synchronized void setSaldo(double saldo) {
        this.saldo = saldo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public synchronized List<Movimientos> getMovimientos() {
        return movimientos;
    }

    public synchronized void setMovimientos(List<Movimientos> movimientos) {
        this.movimientos = movimientos;
    }

    public void setConcepto(String concepto) {
        this.concepto = concepto;
    }
    public String getConcepto() {
        return concepto;
    }

    // Representación legible de la cuenta con su cliente, saldo y movimientos
    @Override
    public String toString() {
        return "Cuenta{cliente=" + cliente + ", saldo=" + saldo + ", movimientos=" + movimientos + "}";
    }

    // Ingresar dinero incrementa el saldo y registra un movimiento de tipo "Ingreso"
    public synchronized void ingresarDinero(double cantidad, String concepto) {
        if (cantidad <= 0) {
            System.out.println("La cantidad debe ser mayor que 0.");
            return;
        }
        saldo += cantidad;
        movimientos.add(new Movimientos(cantidad, "Ingreso", concepto));
    }

    // Retirar dinero decrementa el saldo si hay fondos suficientes y registra un movimiento "Retirada" y su concepto
    public synchronized void retirarDinero(double cantidad, String concepto) {
        if (cantidad <= 0) {
            System.out.println("La cantidad debe ser mayor que 0.");
            return;
        }
        if (cantidad > saldo) {
            System.out.println("Saldo insuficiente para retirar " + cantidad + "€.");
            return;
        }
        saldo -= cantidad;
        movimientos.add(new Movimientos(cantidad, "Retirada", concepto));
    }

    // Exporta a CSV incluyendo en cada fila los datos del cliente y el movimiento.
    // Esto evita filas con distinto número de columnas (fuente de los "unset") y
    // fuerza el punto decimal para no chocar con el separador CSV (coma).
    public void exportarCSV(String nombreFichero) throws IOException {
        // Asegura que exista la carpeta 'datos'
        File carpeta = new File("datos");
        if (!carpeta.exists()) carpeta.mkdirs();
        File fichero = new File(carpeta, nombreFichero);

        // Estructura de columnas fija:
        // cliente_dni, cliente_nombre, fecha, tipo, cantidad
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fichero))) {
            // Cabecera
            bw.write("cliente_dni,cliente_nombre,fecha,tipo,cantidad,concepto");
            bw.newLine();

            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

            // Escribe una fila por cada movimiento, repitiendo datos del cliente
            for (Movimientos m : movimientos) {
                // Forzamos el punto como separador decimal usando Locale.US
                String cantidadStr = String.format(Locale.US, "%.2f", m.getCantidad());

                // Escapamos campos que puedan contener comas o comillas
                String dni = escapeCsv(cliente.getDni());
                String nombre = escapeCsv(cliente.getNombre());
                String fecha = escapeCsv(m.getFecha().format(dtf));
                String tipo = escapeCsv(m.getTipo());
                String concepto = escapeCsv(m.getConcepto());

                // Construcción de la línea CSV
                bw.write(dni + "," + nombre + "," + fecha + "," + tipo + "," + cantidadStr +  "," + concepto);
                bw.newLine();
            }
        }
    }

    // Exporta la cuenta a XML incluyendo la información del cliente y todos los movimientos.
    // Se usa una estructura con nodo raíz <cuenta> que contiene <cliente> y <movimientos>.
    public void exportarXML(String nombreFichero) throws IOException {
        // Asegura que exista la carpeta 'datos'
        File carpeta = new File("datos");
        if (!carpeta.exists()) carpeta.mkdirs();
        File fichero = new File(carpeta, nombreFichero);

        // Escritura manual del XML
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fichero))) {
            bw.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
            bw.newLine();

            // Nodo raíz de la cuenta
            bw.write("<cuenta>");
            bw.newLine();

            // Bloque de información del cliente
            bw.write("  <cliente>");
            bw.newLine();
            bw.write("    <dni>" + cliente.getDni() + "</dni>");
            bw.newLine();
            bw.write("    <nombre>" + cliente.getNombre() + "</nombre>");
            bw.newLine();
            bw.write("  </cliente>");
            bw.newLine();

            // Bloque de movimientos
            bw.write("  <movimientos>");
            bw.newLine();

            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

            for (Movimientos m : movimientos) {
                bw.write("    <movimiento>");
                bw.newLine();
                bw.write("      <fecha>" + m.getFecha().format(dtf) + "</fecha>");
                bw.newLine();
                bw.write("      <tipo>" + m.getTipo() + "</tipo>");
                bw.newLine();
                bw.write("      <cantidad>" + m.getCantidad() + "</cantidad>");
                bw.newLine();
                bw.write("      <concepto>" + m.getConcepto() + "</concepto>");
                bw.newLine();
                bw.write("    </movimiento>");
                bw.newLine();
            }

            bw.write("  </movimientos>");
            bw.newLine();
            bw.write("</cuenta>");
            bw.newLine();
        }
    }

    // Exporta a JSON
    // También se fuerza el punto como separador decimal para que el JSON sea válido en cualquier región.
    public void exportarJSON(String nombreFichero) throws IOException {
        // Asegura que exista la carpeta 'datos'
        File carpeta = new File("datos");
        if (!carpeta.exists()) carpeta.mkdirs();
        File fichero = new File(carpeta, nombreFichero);

        // Construcción manual del JSON con sangría para legibilidad
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fichero))) {
            bw.write("{");
            bw.newLine();
            bw.write("  \"cliente\": {");
            bw.newLine();
            bw.write("    \"dni\": \"" + cliente.getDni() + "\",");
            bw.newLine();
            bw.write("    \"nombre\": \"" + cliente.getNombre() + "\"");
            bw.newLine();
            bw.write("  },");
            bw.newLine();
            // Fuerza el punto decimal
            bw.write("  \"saldo\": " + String.format(Locale.US, "%.2f", saldo) + ",");
            bw.newLine();
            bw.write("  \"movimientos\": [");
            bw.newLine();

            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

            for (int i = 0; i < movimientos.size(); i++) {
                Movimientos m = movimientos.get(i);
                bw.write("    {");
                bw.newLine();
                bw.write("      \"fecha\": \"" + m.getFecha().format(dtf) + "\",");
                bw.newLine();
                bw.write("      \"tipo\": \"" + m.getTipo() + "\",");
                bw.newLine();
                bw.write("      \"cantidad\": " + String.format(Locale.US, "%.2f", m.getCantidad()));
                bw.newLine();
                bw.write("      \"concepto\": \"" + m.getConcepto() + "\"");
                bw.newLine();
                bw.write("    }");
                if (i < movimientos.size() - 1) {
                    bw.write(",");
                }
                bw.newLine();
            }
            bw.write("  ]");
            bw.newLine();
            bw.write("}");
            bw.newLine();
        }
    }

    // Duplica las comillas internas
    // Si contiene coma, comillas o saltos de línea, envuelve el campo entre comillas
    private static String escapeCsv(String s) {
        if (s == null) return "";
        String escaped = s.replace("\"", "\"\"");
        boolean needQuotes = escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n") || escaped.contains("\r");
        return needQuotes ? "\"" + escaped + "\"" : escaped;
    }
}