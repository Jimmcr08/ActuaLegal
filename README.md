# ActuaLegal ⚖️

[![Pruebas unitarias](https://github.com/Jimmcr08/ActuaLegal/actions/workflows/pruebas-java.yml/badge.svg)](https://github.com/Jimmcr08/ActuaLegal/actions/workflows/pruebas-java.yml)
![Java](https://img.shields.io/badge/Java-21-orange)
![Supabase](https://img.shields.io/badge/Supabase-PostgreSQL-green)
![Estado](https://img.shields.io/badge/Estado-En%20desarrollo-blue)

## Descripción del proyecto

ActuaLegal es una aplicación de escritorio desarrollada en Java para
facilitar la gestión, consulta y seguimiento de procesos judiciales
en Actúa Legal Grupo Jurídico.

El sistema permite centralizar la información de los casos, consultar
procesos publicados por la Rama Judicial de Colombia y mantener un
registro de las modificaciones realizadas por los usuarios.

La aplicación utiliza Supabase como plataforma de almacenamiento y
autenticación, permitiendo el acceso a una base de datos compartida.

## Objetivo general

Desarrollar una aplicación de escritorio que permita optimizar la
gestión de procesos judiciales mediante la organización de la
información, la automatización de consultas y el seguimiento de
las actuaciones procesales.

## Funcionalidades principales

### Gestión de usuarios

- Registro de usuarios.
- Inicio de sesión.
- Autenticación mediante Supabase Auth.
- Identificación de roles de usuario y administrador.

### Gestión de casos

- Registro de nuevos casos judiciales.
- Consulta de casos registrados.
- Edición y eliminación de casos.
- Búsqueda por número de radicado.
- Búsqueda por apoderado judicial.
- Registro de actuaciones y actividades pendientes.
- Vinculación de documentos mediante enlaces de Google Drive.

### Consulta de procesos judiciales

- Consulta de procesos mediante el número de radicado.
- Visualización de información del proceso.
- Consulta de sujetos procesales.
- Consulta de actuaciones judiciales.
- Comparación de información con los registros internos.
- Actualización de campos seleccionados por el usuario.
- Exportación de información de consultas.

### Administración

- Visualización del historial de movimientos desde la interfaz
  del administrador.
- Identificación del usuario que realiza una modificación.
- Consulta de fechas y acciones realizadas.
- Seguimiento de cambios en la información de los casos.

### Panel principal

- Visualización del total de casos registrados.
- Indicadores de información procesal.
- Acceso al listado de procesos.
- Acceso a enlaces de documentación asociados a los casos.

## Tecnologías utilizadas

| Tecnología | Función |
|------------|---------|
| Java 21 | Lenguaje de programación |
| Java Swing | Interfaz gráfica de escritorio |
| PostgreSQL | Base de datos relacional |
| Supabase | Servicios de base de datos y autenticación |
| JDBC | Conexión con PostgreSQL |
| HTTP Client | Consumo de servicios web |
| JSON | Intercambio de información |
| JUnit 5 | Pruebas unitarias |
| Git | Control de versiones |
| GitHub | Alojamiento del repositorio |
| GitHub Actions | Integración continua |
| Visual Studio Code | Entorno de desarrollo |

## Estructura del proyecto

```text
ActuaLegal/
│
├── .github/
│   └── workflows/
│       └── pruebas-java.yml
│
├── .vscode/
│   └── settings.json
│
├── ActuaLegalAplicacion/
│   ├── imagenes/
│   │   └── logo.png
│   │
│   ├── model/
│   │   ├── Caso.java
│   │   ├── CasoDAO.java
│   │   ├── ConfigAuth.java
│   │   ├── ConfiguracionWindows.java
│   │   ├── ConsultaProceso.java
│   │   ├── ConsultaProcesosService.java
│   │   ├── ExportadorConsulta.java
│   │   ├── FuenteDatos.java
│   │   ├── JsonParser.java
│   │   ├── ServicioAuth.java
│   │   └── SincronizadorCaso.java
│   │
│   ├── View/
│   │   ├── ConsultaRamaJudicialDialog.java
│   │   ├── LoginDialog.java
│   │   ├── PanelDashboard.java
│   │   ├── RegistroDialog.java
│   │   └── VentanaCaso.java
│   │
│   └── Main.java
│
├── lib/
│   └── postgresql.jar
│
├── tests/
│   ├── model/
│   └── View/
│
├── .gitignore
├── pruebas.ps1
└── README.md
```

## Arquitectura del sistema

El proyecto organiza sus componentes de acuerdo con sus
responsabilidades principales.

| Componente | Responsabilidad |
|------------|-----------------|
| model | Gestión de datos, consultas, autenticación y lógica de negocio |
| View | Interfaces gráficas e interacción con el usuario |
| Main | Inicialización y ejecución de la aplicación |
| lib | Dependencias externas |
| tests | Pruebas unitarias |
| .github | Automatización de pruebas |

## Requisitos de instalación

Para ejecutar el proyecto desde el código fuente se requiere:

- JDK 21.
- Git.
- Conexión a internet.
- Controlador JDBC de PostgreSQL incluido en el repositorio.
- Proyecto de Supabase configurado.
- Acceso autorizado a los servicios de autenticación y base de datos.

Se recomienda utilizar Visual Studio Code con la extensión
Extension Pack for Java.

## Instalación del proyecto

### 1. Clonar el repositorio

```bash
git clone https://github.com/Jimmcr08/ActuaLegal.git
```

### 2. Acceder al directorio

```bash
cd ActuaLegal
```

### 3. Comprobar la instalación de Java

```bash
java -version
javac -version
```

### 4. Configurar la conexión

La aplicación requiere dos archivos de configuración privados
ubicados en la raíz del proyecto.

- `auth.properties`
- `config.properties`

El primero contiene la configuración de autenticación de Supabase.
El segundo contiene los parámetros de conexión a PostgreSQL.

Estos archivos se encuentran excluidos del repositorio mediante
`.gitignore` para evitar la exposición de credenciales.

La ejecución completa requiere una base de datos configurada
con las tablas, funciones y permisos correspondientes.

### 5. Ejecutar la aplicación

1. Abrir el proyecto en Visual Studio Code.
2. Acceder a la carpeta ActuaLegalAplicacion.
3. Abrir el archivo Main.java.
4. Seleccionar la opción Run Java.
5. Iniciar sesión con una cuenta autorizada.

## Base de datos

El sistema utiliza PostgreSQL a través de Supabase para almacenar
la información de manera centralizada.

Las principales tablas del sistema son:

| Tabla | Descripción |
|-------|-------------|
| caso | Información de los procesos judiciales |
| perfiles | Información y roles de los usuarios |
| movimientos | Historial de operaciones realizadas |

La aplicación requiere conexión a internet para acceder a
la información centralizada.

## Seguridad y protección de datos

El proyecto incorpora las siguientes medidas:

- Autenticación de usuarios mediante Supabase Auth.
- Identificación de roles dentro de la aplicación.
- Separación de las credenciales del código fuente.
- Exclusión de archivos sensibles mediante .gitignore.
- Registro de movimientos realizados sobre los casos.

Los permisos de acceso a la información deben configurarse
y comprobarse también en la base de datos.

Las credenciales de producción y la información confidencial
de los clientes no deben publicarse en el repositorio.

## Pruebas unitarias

Se implementaron 19 pruebas unitarias utilizando JUnit 5 para
comprobar el comportamiento de diferentes componentes del sistema.

| Categoría | Cantidad |
|-----------|----------|
| Procesamiento de información y lógica de negocio | 11 |
| Validación de formularios y búsquedas | 4 |
| Configuración y clasificación de errores | 4 |
| **Total** | **19** |

### Ejecución de pruebas

Desde PowerShell, ubicado en la raíz del proyecto, ejecutar:

```powershell
.\pruebas.ps1
```

El script descarga las dependencias de JUnit, compila el código
fuente y ejecuta las pruebas automatizadas.

### Resultados de la ejecución inicial

- Pruebas ejecutadas: 19.
- Pruebas exitosas: 19.
- Pruebas fallidas: 0.
- Porcentaje de éxito: 100 %.

Las pruebas unitarias utilizan datos de prueba y no requieren
acceso a la base de datos de producción.

## Integración continua

El proyecto utiliza GitHub Actions para ejecutar automáticamente
las pruebas unitarias cuando se realizan cambios en la rama main
o se presentan solicitudes de integración hacia dicha rama.

Este proceso permite detectar errores durante el desarrollo
y comprobar que las funcionalidades cubiertas por las pruebas
continúen funcionando correctamente.

[Consultar resultados de GitHub Actions](https://github.com/Jimmcr08/ActuaLegal/actions)

## Documentación del proyecto

La documentación técnica prevista comprende los siguientes documentos:

- Documento técnico y especificación de requisitos.
- Diagrama de clases UML.
- Especificación de casos de uso.
- Manual de usuario.
- Manual de operación.

Estos documentos se encuentran en proceso de revisión y validación.

## Estado del proyecto

Actualmente se encuentran implementadas las siguientes funcionalidades:

- [x] Interfaz gráfica de usuario.
- [x] Autenticación mediante Supabase.
- [x] Gestión de casos judiciales.
- [x] Búsqueda por radicado y apoderado.
- [x] Consulta de procesos de la Rama Judicial.
- [x] Historial de movimientos.
- [x] Panel de administración.
- [x] Pruebas unitarias.
- [x] Integración continua con GitHub Actions.
- [ ] Validación final con los usuarios de la empresa.
- [ ] Revisión final de permisos y seguridad.
- [ ] Aprobación de la documentación técnica.

## English Summary

ActuaLegal is a desktop application developed in Java for legal case management.  
The system helps lawyers organize and monitor judicial proceedings.  
It provides user authentication through Supabase Auth.  
PostgreSQL is used to store and manage shared case information.  
Users can search for cases by filing number or assigned attorney.  
The application retrieves public information from Colombian judicial services.  
Administrators can review the history of recorded changes.  
Java Swing provides the graphical user interface.  
Automated unit tests are implemented using JUnit 5.  
GitHub Actions provides continuous integration for the project.

## Autor

**Jimmy Carpeta**

Desarrollo de software — Proyecto de prácticas profesionales.

**Empresa:** Actúa Legal Grupo Jurídico.

**GitHub:** [Jimmcr08](https://github.com/Jimmcr08)

## Apoyo al desarrollo

Durante el desarrollo del proyecto se utilizaron herramientas de
inteligencia artificial como apoyo para la revisión de código,
documentación, resolución de errores y elaboración de pruebas
unitarias.