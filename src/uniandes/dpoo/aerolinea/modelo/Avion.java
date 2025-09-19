package uniandes.dpoo.aerolinea.modelo;

public class Avion {
    private String nombre;
    private int capacidad;

    public Avion(String nombre, int capacidad) {
        if (capacidad <= 0) {
            throw new IllegalArgumentException("La capacidad debe ser positiva");
        }
        this.nombre = nombre;
        this.capacidad = capacidad;
    }

    public String getNombre() { 
    	return nombre; 
    }
    
    public int getCapacidad() { 
    	return capacidad; 
    }
}
