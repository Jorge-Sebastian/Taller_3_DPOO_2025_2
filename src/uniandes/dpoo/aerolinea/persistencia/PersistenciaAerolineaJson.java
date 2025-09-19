package uniandes.dpoo.aerolinea.persistencia;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.LinkedHashMap;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import uniandes.dpoo.aerolinea.exceptions.InformacionInconsistenteException;
import uniandes.dpoo.aerolinea.modelo.Aerolinea;
import uniandes.dpoo.aerolinea.modelo.Aeropuerto;
import uniandes.dpoo.aerolinea.modelo.Avion;
import uniandes.dpoo.aerolinea.modelo.Ruta;
import uniandes.dpoo.aerolinea.modelo.Vuelo;

/**
 * Persistencia de la estructura de Aerolínea en JSON (SIN clientes ni tiquetes).
 *
 * Estructura del archivo:
 * {
 *   "aeropuertos": [{ "codigo": "...", "nombre": "...", "nombreCiudad": "...", "latitud": 0.0, "longitud": 0.0 }, ...],
 *   "aviones":     [{ "nombre": "...", "capacidad": 180 }, ...],
 *   "rutas":       [{ "codigoRuta": "...", "origen": "BOG", "destino": "MDE", "horaSalida": "0900", "horaLlegada": "1015" }, ...],
 *   "vuelos":      [{ "fecha": "2025-09-20", "codigoRuta": "...", "nombreAvion": "Airbus A320" }, ...]
 * }
 */
public class PersistenciaAerolineaJson implements IPersistenciaAerolinea {
    // ---------- Llaves JSON (estilo similar a PersistenciaTiquetesJson) ----------
    private static final String AEROPUERTOS = "aeropuertos";
    private static final String AVIONES     = "aviones";
    private static final String RUTAS       = "rutas";
    private static final String VUELOS      = "vuelos";

    // Aeropuerto
    private static final String CODIGO       = "codigo";
    private static final String NOMBRE       = "nombre";
    private static final String NOMBRE_CIUDAD= "nombreCiudad";
    private static final String LATITUD      = "latitud";
    private static final String LONGITUD     = "longitud";

    // Avion
    private static final String NOMBRE_AVION = "nombre";
    private static final String CAPACIDAD    = "capacidad";

    // Ruta
    private static final String CODIGO_RUTA  = "codigoRuta";
    private static final String ORIGEN       = "origen";   // código IATA
    private static final String DESTINO      = "destino";  // código IATA
    private static final String HORA_SALIDA  = "horaSalida";
    private static final String HORA_LLEGADA = "horaLlegada";

    // Vuelo
    private static final String FECHA        = "fecha";
    private static final String NOMBRE_AVION_VUELO = "nombreAvion";

    @Override
    public void cargarAerolinea(String archivo, Aerolinea aerolinea)
        throws IOException, InformacionInconsistenteException {
        String jsonCompleto = new String(java.nio.file.Files.readAllBytes(new File(archivo).toPath()));
        JSONObject raiz = new JSONObject(jsonCompleto);

        // -------- aeropuertos: indexar por código para armar rutas ----------
        Map<String, Aeropuerto> aeropPorCodigo = new LinkedHashMap<String, Aeropuerto>();
        JSONArray jAeropuertos = raiz.optJSONArray(AEROPUERTOS);
        if (jAeropuertos != null) {
            for (int i = 0; i < jAeropuertos.length(); i++) {
                JSONObject jA = jAeropuertos.getJSONObject(i);
                Aeropuerto ap = new Aeropuerto(
                    jA.getString(NOMBRE),
                    jA.getString(CODIGO),
                    jA.getString(NOMBRE_CIUDAD),
                    jA.getDouble(LATITUD),
                    jA.getDouble(LONGITUD)
                );
                aeropPorCodigo.put(ap.getCodigo(), ap);
            }
        }

        // -------- aviones ----------
        JSONArray jAviones = raiz.optJSONArray(AVIONES);
        if (jAviones != null) {
            for (int i = 0; i < jAviones.length(); i++) {
                JSONObject jAv = jAviones.getJSONObject(i);
                aerolinea.agregarAvion(new Avion(
                    jAv.getString(NOMBRE_AVION),
                    jAv.getInt(CAPACIDAD)
                ));
            }
        }

        // -------- rutas ----------
        Map<String, Ruta> rutasPorCodigo = new LinkedHashMap<String, Ruta>();
        JSONArray jRutas = raiz.optJSONArray(RUTAS);
        if (jRutas != null) {
            for (int i = 0; i < jRutas.length(); i++) {
                JSONObject jR = jRutas.getJSONObject(i);
                String codRuta = jR.getString(CODIGO_RUTA);
                Aeropuerto origen = aeropPorCodigo.get(jR.getString(ORIGEN));
                Aeropuerto destino = aeropPorCodigo.get(jR.getString(DESTINO));
                if (origen == null || destino == null) {
                    throw new InformacionInconsistenteException("Ruta " + codRuta + " referencia aeropuertos inexistentes");
                }
                Ruta r = new Ruta(origen, destino, jR.getString(HORA_SALIDA), jR.getString(HORA_LLEGADA), codRuta);
                aerolinea.agregarRuta(r);
                rutasPorCodigo.put(codRuta, r);
            }
        }

        // -------- vuelos ----------
        JSONArray jVuelos = raiz.optJSONArray(VUELOS);
        if (jVuelos != null) {
            for (int i = 0; i < jVuelos.length(); i++) {
                JSONObject jV = jVuelos.getJSONObject(i);
                String fecha = jV.getString(FECHA);
                String codigoRuta = jV.getString(CODIGO_RUTA);
                String nombreAvion = jV.getString(NOMBRE_AVION_VUELO);

                try {
                    // mejor usar programarVuelo para validar solapes
                    aerolinea.programarVuelo(fecha, codigoRuta, nombreAvion);
                } catch (Exception e) {
                    throw new InformacionInconsistenteException(
                        "No se pudo programar vuelo " + codigoRuta + " en " + fecha + ": " + e.getMessage()
                    );
                }
            }
        }
    }

    @Override
    public void salvarAerolinea(String archivo, Aerolinea aerolinea) throws IOException {
        JSONObject raiz = new JSONObject();

        // ------ aeropuertos (deducidos desde las rutas) ------
        Map<String, JSONObject> jAeropuertos = new LinkedHashMap<String, JSONObject>();
        for (Ruta r : aerolinea.getRutas()) {
            Aeropuerto o = r.getOrigen();
            Aeropuerto d = r.getDestino();
            if (!jAeropuertos.containsKey(o.getCodigo())) {
                jAeropuertos.put(o.getCodigo(), new JSONObject()
                    .put(NOMBRE, o.getNombre())
                    .put(CODIGO, o.getCodigo())
                    .put(NOMBRE_CIUDAD, o.getNombreCiudad())
                    .put(LATITUD, o.getLatitud())
                    .put(LONGITUD, o.getLongitud())
                );
            }
            if (!jAeropuertos.containsKey(d.getCodigo())) {
                jAeropuertos.put(d.getCodigo(), new JSONObject()
                    .put(NOMBRE, d.getNombre())
                    .put(CODIGO, d.getCodigo())
                    .put(NOMBRE_CIUDAD, d.getNombreCiudad())
                    .put(LATITUD, d.getLatitud())
                    .put(LONGITUD, d.getLongitud())
                );
            }
        }
        raiz.put(AEROPUERTOS, new JSONArray(jAeropuertos.values()));

        // ------ aviones ------
        JSONArray jAviones = new JSONArray();
        for (Avion a : aerolinea.getAviones()) {
            jAviones.put(new JSONObject()
                .put(NOMBRE_AVION, a.getNombre())
                .put(CAPACIDAD, a.getCapacidad())
            );
        }
        raiz.put(AVIONES, jAviones);

        // ------ rutas ------
        JSONArray jRutas = new JSONArray();
        for (Ruta r : aerolinea.getRutas()) {
            jRutas.put(new JSONObject()
                .put(CODIGO_RUTA, r.getCodigoRuta())
                .put(ORIGEN, r.getOrigen().getCodigo())
                .put(DESTINO, r.getDestino().getCodigo())
                .put(HORA_SALIDA, r.getHoraSalida())
                .put(HORA_LLEGADA, r.getHoraLlegada())
            );
        }
        raiz.put(RUTAS, jRutas);

        // ------ vuelos ------
        JSONArray jVuelos = new JSONArray();
        for (Vuelo v : aerolinea.getVuelos()) {
            jVuelos.put(new JSONObject()
                .put(FECHA, v.getFecha())
                .put(CODIGO_RUTA, v.getRuta().getCodigoRuta())
                .put(NOMBRE_AVION_VUELO, v.getAvion().getNombre())
            );
        }
        raiz.put(VUELOS, jVuelos);

        // escribir archivo (misma pinta que PersistenciaTiquetesJson)
        PrintWriter pw = new PrintWriter(archivo);
        raiz.write(pw, 2, 0);
        pw.close();
    }
}
