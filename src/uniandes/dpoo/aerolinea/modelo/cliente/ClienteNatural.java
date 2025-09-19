package uniandes.dpoo.aerolinea.modelo.cliente;

/** Cliente que es persona natural. */
public class ClienteNatural extends Cliente {
    public static String NATURAL = "Natural";
    private String nombre;

    public ClienteNatural(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public String getIdentificador() { 
    	return nombre; 
    }

    @Override
    public String getTipoCliente() { 
    	return NATURAL; 
    }
}
