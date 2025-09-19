package uniandes.dpoo.aerolinea.modelo.cliente;

import java.util.ArrayList;
import java.util.List;

import uniandes.dpoo.aerolinea.modelo.Vuelo;
import uniandes.dpoo.aerolinea.tiquetes.Tiquete;

/** Cliente genérico de la aerolínea. */
public abstract class Cliente {
    private List<Tiquete> tiquetesSinUsar = new ArrayList<>();
    private List<Tiquete> tiquetesUsados = new ArrayList<>();

    /** Retorna el tipo de cliente (por ejemplo, NATURAL o CORPORATIVO). */
    public abstract String getTipoCliente();

    /** Retorna el identificador del cliente. */
    public abstract String getIdentificador();

    /** Agrega un nuevo tiquete a la lista de tiquetes sin usar. */
    public void agregarTiquete(Tiquete tiquete) {
        tiquetesSinUsar.add(tiquete);
    }

    /** Calcula el valor total de los tiquetes que ha comprado el cliente (sin usar). */
    public int calcularValorTotalTiquetes() {
        int total = 0;
        for (Tiquete t : tiquetesSinUsar) {
            total += t.getTarifa();
        }
        return total;
    }

    /** Marca los tiquetes del cliente para un vuelo como usados. */
    public void usarTiquetes(Vuelo vuelo) {
        List<Tiquete> usados = new ArrayList<>();
        for (Tiquete t : tiquetesSinUsar) {
            if (t.getVuelo().equals(vuelo) && !t.esUsado()) {
                t.marcarComoUsado();
                usados.add(t);
            }
        }
        tiquetesSinUsar.removeAll(usados);
        tiquetesUsados.addAll(usados);
    }

    public List<Tiquete> getTiquetesSinUsar() { return tiquetesSinUsar; }
    public List<Tiquete> getTiquetesUsados() { return tiquetesUsados; }
}
