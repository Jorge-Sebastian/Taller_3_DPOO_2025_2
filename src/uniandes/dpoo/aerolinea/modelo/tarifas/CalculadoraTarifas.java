package uniandes.dpoo.aerolinea.modelo.tarifas;

import uniandes.dpoo.aerolinea.modelo.Vuelo;
import uniandes.dpoo.aerolinea.modelo.cliente.Cliente;

/**
 * Estrategia para calcular la tarifa total de un tiquete.
 * Define el algoritmo y delega variaciones (costo base, descuentos, impuestos) a subclases.
 */
public abstract class CalculadoraTarifas {
    protected abstract int calcularCostoBase(Vuelo vuelo, Cliente cliente);
    protected abstract double calcularPorcentajeDescuento(Vuelo vuelo, Cliente cliente);
    protected abstract int calcularValorImpuestos(int costoBase);

    /** Calcula la tarifa entera total aplicando descuento e impuestos. */
    public int calcularTarifa(Vuelo vuelo, Cliente cliente) {
        int base = calcularCostoBase(vuelo, cliente);
        double descuento = Math.round(base * calcularPorcentajeDescuento(vuelo, cliente));
        int impuestos = calcularValorImpuestos(base);
        int total = (int)Math.round(base - descuento + impuestos);
        return Math.max(total, 0);
    }
}
