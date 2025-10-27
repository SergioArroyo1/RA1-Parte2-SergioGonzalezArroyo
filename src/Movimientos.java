import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


public class Movimientos implements Serializable {

    // Fecha y hora en la que se registra el movimiento
    private LocalDateTime fecha;
    // Importe del movimiento (positivo)
    private double cantidad;
    // Tipo del movimiento: "Ingreso" o "Retirada"
    private String tipo;
    private String concepto;

    // Al crear el movimiento, se fija la fecha al momento actual
    public Movimientos(double cantidad, String tipo, String concepto) {
        this.fecha = LocalDateTime.now();
        this.cantidad = cantidad;
        this.tipo = tipo;
        this.concepto = concepto;
    }

    // Devuelve la fecha del movimiento
    public LocalDateTime getFecha() {
        return fecha;
    }

    // Devuelve la cantidad del movimiento
    public double getCantidad() {
        return cantidad;
    }

    // Permite actualizar la cantidad (si fuera necesario)
    public void setCantidad(double cantidad) {
        this.cantidad = cantidad;
    }

    // Devuelve el tipo de movimiento
    public String getTipo() {
        return tipo;
    }

    // Permite cambiar el tipo de movimiento
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
    public String getConcepto() {
        return concepto;
    }
    public void setConcepto(String concepto) {
        this.concepto = concepto;
    }

    @Override
    public String toString() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        return "Movimiento{tipo='" + tipo + "', cantidad=" + cantidad + ", fecha=" + fecha.format(dtf) + ", concepto=" + concepto + "}";
    }

}