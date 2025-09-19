package uniandes.dpoo.aerolinea.modelo;

import java.util.ArrayList;
import java.util.Collection;

import uniandes.dpoo.aerolinea.exceptions.VueloSobrevendidoException;
import uniandes.dpoo.aerolinea.modelo.cliente.Cliente;
import uniandes.dpoo.aerolinea.modelo.tarifas.CalculadoraTarifas;
import uniandes.dpoo.aerolinea.tiquetes.GeneradorTiquetes;
import uniandes.dpoo.aerolinea.tiquetes.Tiquete;

/** Un vuelo: una ruta ejecutada por un avión en una fecha concreta (yyyy-MM-dd). */
public class Vuelo {
    private Ruta ruta;
    private String fecha;
    private Avion avion;
    private Collection<Tiquete> tiquetes = new ArrayList<>();

    public Vuelo(Ruta ruta, String fecha, Avion avion) {
        this.ruta = ruta;
        this.fecha = fecha;
        this.avion = avion;
    }

    public Ruta getRuta() { return ruta; }
    public String getFecha() { return fecha; }
    public Avion getAvion() { return avion; }
    public Collection<Tiquete> getTiquetes() { return tiquetes; }

    /**
     * Vende 'cantidad' de tiquetes para este vuelo usando la calculadora indicada y los registra.
     * @return El total a pagar por el cliente.
     */
    public int venderTiquetes(Cliente cliente, CalculadoraTarifas calculadora, int cantidad) throws VueloSobrevendidoException {
        if (cantidad <= 0) return 0;
        if (avion == null) throw new IllegalStateException("No hay avión asignado al vuelo.");

        int disponibles = avion.getCapacidad() - tiquetes.size();
        if (cantidad > disponibles) {
            throw new VueloSobrevendidoException(this);
        }

        int tarifaUnit = calculadora.calcularTarifa(this, cliente);
        int total = 0;

        for (int i = 0; i < cantidad; i++) {
            Tiquete t = GeneradorTiquetes.generarTiquete(this, cliente, tarifaUnit);
            GeneradorTiquetes.registrarTiquete(t);
            tiquetes.add(t);
            cliente.agregarTiquete(t);
            total += t.getTarifa();
        }
        return total;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Vuelo other = (Vuelo) obj;
        if (ruta == null ? other.ruta != null : !ruta.getCodigoRuta().equals(other.ruta.getCodigoRuta())) return false;
        if (fecha == null ? other.fecha != null : !fecha.equals(other.fecha)) return false;
        return true;
    }
}
