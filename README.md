# Prueba Tecnica BTG Pactual - Backend

## 1. Descripcion del Proyecto
Sistema de gestion de suscripciones a fondos de inversion. Permite la apertura, cancelacion y consulta de historial de transacciones para clientes.

## 2. Arquitectura (Hexagonal)
El sistema sigue los principios de Arquitectura Hexagonal para desacoplar la logica de negocio de las tecnologias externas.
- **Domain**: Modelos, excepciones y puertos (interfaces) que definen el contrato del negocio.
- **Application**: Servicios que implementan los casos de uso y orquestan la logica.
- **Infrastructure**: Adaptadores para REST API (Web), persistencia (Nitrite NoSQL) y notificaciones (SMTP/Twilio).

## 3. Tecnologias Utilizadas
- **Lenguaje**: Java 17+
- **Framework**: Spring Boot 3.2.4
- **Base de Datos NoSQL**: Nitrite Database (Base de datos embebida en archivo).
- **Notificaciones**: Twilio SDK (SMS) y Spring Mail (SMTP).
- **Pruebas**: JUnit 5 y Mockito.

## 4. Servicios Disponibles (REST API)
### Suscripciones
- **POST /api/subscriptions/open**: Abre una suscripcion a un fondo. 
  - Payload: `{ "clientId": "1", "fundId": "1", "amount": 75000 }`
- **POST /api/subscriptions/cancel**: Cancela una suscripcion activa y retorna el capital al saldo.
  - Query Params: `clientId`, `fundId`

### Consultas
- **GET /api/transactions/{clientId}**: Obtiene el historial de aperturas y cancelaciones.

## 5. Configuracion y Ejecucion Local
1. **Requisitos**: Maven 3.8+ y JDK 17.
2. **Construccion**: `mvn clean install` dentro de `btg-backend/`.
3. **Ejecucion**: `mvn spring-boot:run`.
4. **Variables**: Configurar credenciales en `src/main/resources/application.yml` o mediante variables de entorno.

## 6. Despliegue en AWS CloudFormation
Estrategia tecnica para el despliegue de la infraestructura:

### Recursos Requeridos
- **ECR**: Repositorio para la imagen Docker del backend.
- **ECS (Fargate)**: Orquestador para ejecutar el contenedor sin gestionar servidores.
- **EFS (Elastic File System)**: **Critico**. Al usar Nitrite (BD embebida), se debe montar un volumen EFS en el contenedor para que el archivo `btg_data.db` sea persistente entre reinicios.
- **Secrets Manager**: Para almacenar `TWILIO_AUTH_TOKEN` y `SMTP_PASSWORD`.
- **RDS (Aurora/PostgreSQL)**: Para la persistencia de la Parte 2 (SQL).

### Pasos de Despliegue
1. **Empaquetar**: Generar imagen Docker y subirla a Amazon ECR.
2. **Plantilla CloudFormation**:
   - Definir `AWS::ECS::TaskDefinition` con el punto de montaje del EFS.
   - Configurar `AWS::ECS::Service` con el Load Balancer (ALB).
   - Inyectar secretos de Secrets Manager como variables de entorno.
3. **Ejecucion**: Desplegar el stack mediante `aws cloudformation create-stack`.

## 7. Parte 2 - SQL
La consulta SQL optimizada para el requerimiento de clientes y sucursales visitadas se encuentra en el archivo raiz `solucion_parte_2.sql`.
