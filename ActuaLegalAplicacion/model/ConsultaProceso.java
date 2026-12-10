package model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Modelo de la consulta CPNU. Los mapas preservan todas las propiedades de la API. */
public class ConsultaProceso {
    private List<Proceso> procesos = new ArrayList<>();
    private List<Map<String, Object>> paginasBusqueda = new ArrayList<>();

    public List<Proceso> getProcesos() {
        return procesos;
    }

    public void setProcesos(List<Proceso> procesos) {
        this.procesos = procesos == null ? new ArrayList<>() : procesos;
    }

    public List<Map<String, Object>> getPaginasBusqueda() {
        return paginasBusqueda;
    }

    public void setPaginasBusqueda(List<Map<String, Object>> paginasBusqueda) {
        this.paginasBusqueda = paginasBusqueda == null ? new ArrayList<>() : paginasBusqueda;
    }

    public static class Proceso {
        private Map<String, Object> datosConsulta = new LinkedHashMap<>();
        private Map<String, Object> detalle = new LinkedHashMap<>();
        private List<Map<String, Object>> paginasSujetosRespuesta = new ArrayList<>();
        private List<Map<String, Object>> sujetos = new ArrayList<>();
        private List<Map<String, Object>> paginasActuacionesRespuesta = new ArrayList<>();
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

        public List<Map<String, Object>> getPaginasSujetosRespuesta() {
            return paginasSujetosRespuesta;
        }

        public void setPaginasSujetosRespuesta(List<Map<String, Object>> paginasSujetosRespuesta) {
            this.paginasSujetosRespuesta = paginasSujetosRespuesta == null
                    ? new ArrayList<>() : paginasSujetosRespuesta;
        }

        public List<Map<String, Object>> getSujetos() {
            return sujetos;
        }

        public void setSujetos(List<Map<String, Object>> sujetos) {
            this.sujetos = sujetos == null ? new ArrayList<>() : sujetos;
        }

        public List<Map<String, Object>> getPaginasActuacionesRespuesta() {
            return paginasActuacionesRespuesta;
        }

        public void setPaginasActuacionesRespuesta(
                List<Map<String, Object>> paginasActuacionesRespuesta) {
            this.paginasActuacionesRespuesta = paginasActuacionesRespuesta == null
                    ? new ArrayList<>() : paginasActuacionesRespuesta;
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
        private List<Map<String, Object>> documentos = new ArrayList<>();
        private String documentosError;

        public Map<String, Object> getDatos() {
            return datos;
        }

        public void setDatos(Map<String, Object> datos) {
            this.datos = copia(datos);
        }

        public List<Map<String, Object>> getDocumentos() {
            return documentos;
        }

        public void setDocumentos(List<Map<String, Object>> documentos) {
            this.documentos = documentos == null ? new ArrayList<>() : documentos;
        }

        public String getDocumentosError() {
            return documentosError;
        }

        public void setDocumentosError(String documentosError) {
            this.documentosError = documentosError;
        }
    }

    private static Map<String, Object> copia(Map<String, Object> origen) {
        return origen == null ? new LinkedHashMap<>() : new LinkedHashMap<>(origen);
    }
}
