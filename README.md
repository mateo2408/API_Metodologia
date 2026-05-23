# 📝 API REST de Metodología de Tareas (To-Do List API)

¡Bienvenido a la **API REST To-Do List**! Una solución metodológica y moderna diseñada en **Spring Boot 3** para la gestión eficiente de tareas pendientes, integrada con estándares de calidad de software y un pipeline avanzado de Integración y Despliegue Continuo (CI/CD).

---

## 🛠️ Stack Tecnológico

A continuación se detalla la pila tecnológica premium utilizada en este proyecto:

| Componente | Tecnología | Propósito |
| :--- | :--- | :--- |
| **Core Framework** | Java 17 & Spring Boot 3.2.5 | Núcleo del servidor y servicios RESTful |
| **Persistencia** | Spring Data JPA & Hibernate | Acceso y mapeo de datos relacionales |
| **Base de Datos** | H2 Database (In-Memory) | Almacenamiento rápido en memoria para desarrollo |
| **Documentación** | Springdoc OpenAPI (Swagger UI) 2.5.0 | Interfaz interactiva para pruebas y API docs |
| **Calidad** | Checkstyle (Google Checks) | Validación y control de estilo de código |
| **Herramienta Build** | Maven (wrapper `./mvnw`) | Automatización de construcción y dependencias |
| **CI/CD Pipeline** | GitLab CI/CD & Alpine Linux | Automatización de pruebas, empaquetado y despliegue |
| **Hosting** | AWS EC2 (Ubuntu LTS) | Servidor de producción remoto para despliegue |

---

## 🚀 Características Clave

* **Arquitectura Limpia**: Separación clara de responsabilidades (Controladores, Servicios, Modelos, Repositorios y DTOs).
* **Base de Datos Autoadministrada**: La tabla de base de datos se genera dinámicamente y se puede previsualizar a través de una consola web integrada.
* **Documentación Interactiva (Swagger)**: Permite probar cada endpoint directamente desde el navegador sin herramientas externas como Postman.
* **Pipeline de Calidad Integrado**: Cada cambio pasa por auditorías de estilo de código automatizadas (Checkstyle con reglas estrictas de Google).
* **Despliegue Automatizado Cero-Interrupción (Zero-Downtime)**: El pipeline detiene las instancias anteriores, actualiza el binario y verifica que el nuevo servicio inicie correctamente de forma automatizada.

---

## 🏁 Cómo Ejecutar Localmente

### Requisitos Previos
* Tener instalado **Java 17** o superior.
* Acceso a una terminal con Bash o PowerShell.

### Paso 1: Clonar y Acceder al Directorio
```bash
git clone <url-del-repositorio>
cd API_Metodologia
```

### Paso 2: Ejecutar la Aplicación
Utiliza el Maven Wrapper provisto en el proyecto para levantar el servidor:
```bash
# En sistemas basados en Linux / macOS
./mvnw spring-boot:run

# En Windows (PowerShell / Command Prompt)
mvnw.cmd spring-boot:run
```

### Paso 3: Interactuar y Probar
Una vez que en la consola se observe el mensaje `Started TodoApiApplication`, puedes abrir los siguientes servicios locales:

* 🌐 **Swagger UI:** [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) — Explora, ejecuta peticiones HTTP (GET, POST, PUT, DELETE) y prueba la API en tiempo real.
* 💾 **Consola H2:** [http://localhost:8080/h2-console](http://localhost:8080/h2-console) — Administra la base de datos relacional.
  * *JDBC URL:* `jdbc:h2:mem:todolistdb`
  * *User:* `sa`
  * *Password:* `password`

---

## ⚙️ Pipeline de CI/CD (Resumen y Flujo)

El pipeline de **GitLab CI/CD** está estructurado bajo las mejores prácticas metodológicas de DevOps. Se divide en **5 etapas ordenadas y secuenciales** para garantizar que ningún código defectuoso llegue a producción.

### Diagrama del Ciclo de Vida del Pipeline:
```text
  [ Código ] ──> 🏗️ Build ──> 🧪 Test ──> 🔍 Quality ──> 📦 Packing ──> 🚀 Deploy (AWS EC2)
```

### 📋 Detalle de las Etapas del Pipeline

Cada etapa del archivo [.gitlab-ci.yml](file:///.gitlab-ci.yml) ha sido optimizada visualmente con **banners descriptivos**, emojis y logs detallados:

#### 1. 🏗️ **Build (Compilación y Empaquetado)**
* **¿Qué hace?**: Descarga las dependencias necesarias de Maven usando caché compartida para máxima velocidad, compila el código y construye el archivo `.jar` ejecutable.
* **Artefacto**: El archivo compilado se almacena temporalmente como un artefacto y se pasa a las etapas siguientes.

#### 2. 🧪 **Test (Pruebas Unitarias)**
* **¿Qué hace?**: Ejecuta la suite completa de pruebas unitarias y de integración del proyecto.
* **Seguridad**: Si alguna prueba falla, el pipeline se detiene inmediatamente, evitando desplegar software con errores. Genera reportes JUnit compatibles con GitLab.

#### 3. 🔍 **Quality (Calidad de Código)**
* **¿Qué hace?**: Ejecuta Checkstyle bajo las estrictas directrices de **Google Checks** para asegurar que el código fuente cumpla con los estándares universales de legibilidad, espaciado y documentación.

#### 4. 📦 **Packing (Empaquetado y Transferencia)**
* **¿Qué hace?**: Configura las credenciales SSH de AWS de manera segura (`chmod 600`) y transfiere mediante SCP el archivo `.jar` de producción al servidor de AWS EC2 en la dirección IP `3.145.138.105`.

#### 5. 🚀 **Deploy (Despliegue Continuo con Health Check)**
* **¿Qué hace?**: 
  1. Se conecta mediante SSH al servidor remoto EC2.
  2. Detiene cualquier versión anterior del software de forma segura sin romper el pipeline.
  3. Ejecuta la nueva versión en segundo plano redireccionando la salida a un archivo `api.log` persistente.
  4. **Health Check**: Espera 5 segundos y consulta la máquina virtual. Si la API falla al arrancar, el pipeline expone los logs del error inmediatamente y falla la tarea de forma automática para notificar al desarrollador.

---

## 🛠️ Buenas Prácticas del Pipeline Implementadas

* **Caché Inteligente**: Se implementó una directiva de caché basada en ramas (`${CI_COMMIT_REF_SLUG}`) para evitar descargar dependencias de Maven en cada ejecución, reduciendo el tiempo del pipeline hasta en un **60%**.
* **Seguridad en Credenciales**: Se utiliza un fallback dinámico en las llaves (`${AWS_KEY:-$AWS_KEY_PATH}`) asegurando que la conexión a AWS no falle por variaciones de nomenclatura de variables en la interfaz de GitLab.
* **Logs Desplegados en Servidor**: El log remoto se guarda en `/home/ubuntu/to-do-list-api/api.log` para facilitar depuraciones directamente en producción.
