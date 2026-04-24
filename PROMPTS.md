# Historial de Prompts y Decisiones Arquitectónicas (Backend)

Este documento recopila de manera optimizada los prompts entregados por el usuario y explica las decisiones arquitectónicas implementadas en el Backend de **NanoBank Ledger MVP**.

## Prompt 1: Inicialización del Proyecto (Java 21 + Spring Boot 3)
**Objetivo:** Construir un API escalable, limpia y funcional que brinde servicio a una futura aplicación financiera en tiempo real, respetando estándares y SOLID.
* **Decisión/Explicación:** Se definieron tres capas principales en la arquitectura: `Domain` (Entidades y Repositorios), `Application` (Servicios con Lógica de Negocio y Data Transfer Objects, junto con MapStruct), e `Infrastructure/Presentation` (Controladores REST y Manejadores Globales). Esto permite reemplazar cualquier base de datos futuramente de forma agnóstica.

## Prompt 5 & 8: Testing Unitario Pospuesto para el Final
**Objetivo:** Posponer JUnit para enfocarse primero en la lógica cruda y en las buenas prácticas durante el MVP.
* **Decisión/Explicación:** Primero se implementó la lógica dura y los controladores para las billeteras y transacciones (`WalletService`, `TransactionService`). Finalmente, se ejecutó una cobertura de calidad mockeada mediante `JUnit 5 + Mockito` para emular repositorios y cerciorarse de los recálculos aritméticos y la prevención de fraudes o balances negativos.

## Planificación Extendida (Integración)
**Objetivo:** Entregar un API REST que reaccione eficientemente al esquema de "Mocks" que emplea el Frontend y documentar los casos.
* **Decisión/Explicación:** Las APIs respetan estandarización JSON (`/api/v1/wallets`, `/api/v1/transactions`). El proyecto incluye el `springdoc-openapi-starter-webmvc-ui` (Swagger), el cual auto-documentará funcionalmente estas interfaces inmediatamente cuando el usuario inicie su contenedor e ingrese a la ruta `http://localhost:8080/swagger-ui.html`. Se sembró también un DataLoader inicial para poblar un usuario local forzado que permita al MVP Frontend recuperar los datos automáticamente si no ha implementado el alta de registro.
