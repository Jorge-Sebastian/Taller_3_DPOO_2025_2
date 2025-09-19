package uniandes.dpoo.aerolinea.modelo.tarifas;

import uniandes.dpoo.aerolinea.modelo.Aeropuerto;
import uniandes.dpoo.aerolinea.modelo.Vuelo;
import uniandes.dpoo.aerolinea.modelo.cliente.Cliente;
import uniandes.dpoo.aerolinea.modelo.cliente.ClienteCorporativo;

/** Política de precios para temporada ALTA. */
public class CalculadoraTarifasTemporadaAlta extends CalculadoraTarifas {
    protected int COSTO_POR_KM = 1000;

    @Override
    protected int calcularCostoBase(Vuelo vuelo, Cliente cliente) {
        int distancia = Aeropuerto.calcularDistancia(vuelo.getRuta().getOrigen(), vuelo.getRuta().getDestino());
        return distancia * COSTO_POR_KM;
    }

    @Override
    protected double calcularPorcentajeDescuento(Vuelo vuelo, Cliente cliente) {
        if (cliente instanceof ClienteCorporativo) {
            int tam = ((ClienteCorporativo) cliente).getTamanoEmpresa();
            if (tam == ClienteCorporativo.GRANDE) return 0.20;
            if (tam == ClienteCorporativo.MEDIANA) return 0.10;
            return 0.05;
        }
        return 0.0;
    }

    @Override
    protected int calcularValorImpuestos(int costoBase) {
        return (int)Math.round(costoBase * 0.28); // IVA + tasa aeroportuaria (ejemplo)
    }
}
