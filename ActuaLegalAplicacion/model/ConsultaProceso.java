package model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Modelo de la consulta CPNU. Los mapas preservan todas las propiedades de la API. */
/** Agrupa las coincidencias de una consulta y las actuaciones de cada proceso. */
public class ConsultaProceso {
    private List<Proceso> procesos = new ArrayList<>();

    public List<Proceso> getProcesos() {
        return procesos;
    }

    public void setProcesos(List<Proceso> procesos) {
        this.procesos = procesos == null ? new ArrayList<>() : procesos;
    }

    public static class Proceso {
        private Map<String, Object> datosConsulta = new LinkedHashMap<>();
        private Map<String, Object> detalle = new LinkedHashMap<>();
        private List<Map<String, Object>> sujetos = new ArrayList<>();
        private List<Actuacion> actuaciones = new ArrayList<>();
        private String detalleError;
        private String sujetosError;
        private String actuacionesError;

        public Map<String, Object> getDatosConsulta() {
            return datosConsulta;
        }

        public void setDatosConsulta(Map<String, Object> datosConsulta) {
            this.datosConsulta = copia(datosConsulta);
        }

        public Map<String, Object> getDetalle() {
            return detalle;
        }

        public void setDetalle(Map<String, Object> detalle) {
            this.detalle = copia(detalle);
        }

        public List<Map<String, Object>> getSujetos() {
            return sujetos;
        }

        public void setSujetos(List<Map<String, Object>> sujetos) {
            this.sujetos = sujetos == null ? new ArrayList<>() : sujetos;
        }

        public List<Actuacion> getActuaciones() {
            return actuaciones;
        }

        public void setActuaciones(List<Actuacion> actuaciones) {
            this.actuaciones = actuaciones == null ? new ArrayList<>() : actuaciones;
        }

        public String getDetalleError() {
            return detalleError;
        }

        public void setDetalleError(String detalleError) {
            this.detalleError = detalleError;
        }

        public String getSujetosError() {
            return sujetosError;
        }

        public void setSujetosError(String sujetosError) {
            this.sujetosError = sujetosError;
        }

        public String getActuacionesError() {
            return actuacionesError;
        }

        public void setActuacionesError(String actuacionesError) {
            this.actuacionesError = actuacionesError;
        }
    }

    public static class Actuacion {
        private Map<String, Object> datos = new LinkedHashMap<>();

        public Map<String, Object> getDatos() {
            return datos;
        }

        public void setDatos(Map<String, Object> datos) {
            this.datos = copia(datos);
        }

    }

    private static Map<String, Object> copia(Map<String, Object> origen) {
        return origen == null ? new LinkedHashMap<>() : new LinkedHashMap<>(origen);
    }
}

