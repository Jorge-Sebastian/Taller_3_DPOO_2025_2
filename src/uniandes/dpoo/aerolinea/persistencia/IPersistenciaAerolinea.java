package uniandes.dpoo.aerolinea.persistencia;

import java.io.IOException;

import uniandes.dpoo.aerolinea.exceptions.InformacionInconsistenteException;
import uniandes.dpoo.aerolinea.modelo.Aerolinea;

/**
 * Interfaz para cargar/salvar la información estructural de una aerolínea
 * (aeropuertos, rutas, aviones, vuelos, clientes).
 * No maneja tiquetes (eso va por IPersistenciaTiquetes).
 */
public interface IPersistenciaAerolinea {
    /**
     * Carga los datos de una aerolínea desde archivo y los agrega al objeto dado.
     * @param archivo Ruta del archivo
     * @param aerolinea Instancia a poblar
     */
    void cargarAerolinea(String archivo, Aerolinea aerolinea)
        throws IOException, InformacionInconsistenteException;

    /**
     * Salva los datos de la aerolínea al archivo dado.
     * @param archivo Ruta del archivo
     * @param aerolinea Instancia a serializar
     */
    void salvarAerolinea(String archivo, Aerolinea aerolinea)
        throws IOException;
}
