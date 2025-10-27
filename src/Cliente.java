import java.io.Serializable;


public class Cliente implements Serializable {

    // DNI del cliente (identificador)
    private String dni;
    // Nombre completo del cliente
    private String nombre;

    private int numCuenta;

    // Constructor que inicializa los datos mínimos del cliente
    public Cliente(String dni, String nombre,  int numCuenta) {
        this.dni = dni;
        this.nombre = nombre;
        this.numCuenta = numCuenta;

    }

    // Devuelve el DNI del cliente
    public String getDni() {
        return dni;
    }

    // Establece el DNI del cliente
    public void setDni(String dni) {
        this.dni = dni;
    }

    // Devuelve el nombre del cliente
    public String getNombre() {
        return nombre;
    }

    // Establece el nombre del cliente
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    public int getNumCuenta() {
        return numCuenta;
    }
    public void setNumCuenta(int numCuenta) {
        this.numCuenta = numCuenta;
    }

    @Override
    public String toString() {
        return "Cliente{dni='" + dni + "', nombre='" + nombre + "'}";
    }
}
