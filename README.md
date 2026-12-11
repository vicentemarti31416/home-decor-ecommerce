# Home Decor Ecommerce

Tienda online de artículos de decoración para el hogar, construida con una arquitectura de microservicios en Spring Boot y un frontend en Angular. El proyecto cubre el ciclo completo: desarrollo, contenedores con Docker y despliegue en Kubernetes.

![Arquitectura del proyecto](docs/architecture.svg)

## Funcionalidades

- Catálogo de productos con galería de imágenes, valoraciones y favoritos
- Carrito, pedidos y pago con tarjeta mediante Stripe
- Registro con email de confirmación, inicio de sesión y cambio de contraseña con código de verificación
- Chat en tiempo real entre clientes y administrador
- Panel de administración para gestionar productos e imágenes

## Arquitectura

| Servicio | Puerto | Responsabilidad |
| --- | --- | --- |
| **gateway** | 8090 | Punto de entrada único. Patrón BFF: el navegador solo maneja una cookie de sesión y el gateway reenvía el JWT a los servicios (TokenRelay) |
| **authorization** | 9000 | Servidor de autorización OAuth2 propio (Spring Authorization Server) |
| **users** | 8099 | Registro, perfil y datos de envío |
| **products** | 8095 | Catálogo, valoraciones e imágenes (Cloudinary) |
| **orders** | 8096 | Carrito y pedidos |
| **payments** | 8097 | Pagos con Stripe (PaymentIntent y webhooks) |
| **mail** | 8100 | Envío de correos con plantillas Thymeleaf |
| **chat** | 8111 | Chat con WebSocket y STOMP |
| **frontend** | 80 | Angular compilado y servido con Nginx |

**Infraestructura:** MariaDB, RabbitMQ y Apache Kafka.

### Comunicación entre servicios

- **Síncrona (HTTP):** `RestClient` entre servicios, autenticados con JWT. Las llamadas máquina a máquina (por ejemplo, el webhook de Stripe de payments a orders) usan el flujo `client_credentials`.
- **Asíncrona con Kafka:** orders publica eventos de actualización de stock en el topic `update-stock` y products los consume.
- **Asíncrona con RabbitMQ:** users y otros servicios publican en colas que consume mail para enviar los correos.

## Tecnologías

| Área | Tecnologías |
| --- | --- |
| Backend | Java 21 (hilos virtuales), Spring Boot 4, Spring Cloud Gateway, Spring Security, Spring Authorization Server, Spring Data JPA, Spring Session JDBC, Lombok, MapStruct |
| Frontend | Angular (signals y state services propios), Tailwind CSS, Flowbite, ngx-stripe |
| Mensajería | Apache Kafka (KRaft), RabbitMQ |
| Base de datos | MariaDB |
| Servicios externos | Stripe, Cloudinary, Gmail SMTP |
| Tests | JUnit 6, Mockito, Testcontainers |
| Contenedores y despliegue | Docker (multi-stage, usuario no root), Docker Compose, Kubernetes, Nginx |

## Estructura del repositorio

```
home-decor-ecommerce/
├── backend/              Un módulo por microservicio, cada uno con su Dockerfile
├── frontend/             Aplicación Angular, Dockerfile y configuración de Nginx
├── k8s/                  Manifiestos de Kubernetes
├── Docker/mariadb/init/  Script SQL con los datos de ejemplo
└── docker-compose.yaml
```

Cada microservicio tiene dos perfiles de Spring:

- **dev**: para ejecutarlo desde el IDE, con la infraestructura en `localhost`.
- **prod**: para contenedores, con los nombres de servicio (`mariadb`, `kafka:29092`, `rabbitmq`...).

## Configuración

Los secretos no están en el repositorio. Crea un fichero `.env` en la raíz con estas variables (sin comillas en los valores):

```
# Base de datos
MARIADB_ROOT_PASSWORD=
MARIADB_USER=
MARIADB_PASSWORD=
SPRING_DATASOURCE_USERNAME=
SPRING_DATASOURCE_PASSWORD=

# RabbitMQ
RABBITMQ_DEFAULT_USER=
RABBITMQ_DEFAULT_PASS=
SPRING_RABBITMQ_USERNAME=
SPRING_RABBITMQ_PASSWORD=

# phpMyAdmin
PMA_USER=
PMA_PASSWORD=

# OAuth2
CLIENT_ID=
CLIENT_SECRET=
PAYMENTS_ID=
PAYMENTS_SECRET=

# Correo
ADMIN=
EMAIL_SENDER=
EMAIL_PASSWORD=
EMAIL_FROM=

# Stripe y Cloudinary
STRIPE_SECRET_KEY=
STRIPE_WEBHOOK_SECRET=
CLOUDINARY_URL=

# URLs públicas
PUBLIC_URL=http://127.0.0.1:8090
AUTH_SERVER_PUBLIC_URL=http://localhost:9000
FRONTEND_URL=http://frontend:80

# Arranca también Stripe CLI y phpMyAdmin en local
COMPOSE_PROFILES=local
```

## Puesta en marcha

> [!IMPORTANT]
> Accede siempre desde el navegador a **http://127.0.0.1:8090**, el gateway. Ni a `localhost:8090` ni al servidor de desarrollo de Angular: el login OAuth2 depende de que la dirección sea siempre la misma.

### Opción 1: Docker Compose

Levanta todo el entorno (infraestructura, microservicios y frontend) con un solo comando:

```bash
docker compose up -d --build
```

Con `COMPOSE_PROFILES=local`, también arrancan Stripe CLI (reenvía los webhooks de Stripe al gateway) y phpMyAdmin en http://localhost:8081.

Al arrancar por primera vez, MariaDB carga los datos de ejemplo de `Docker/mariadb/init/store.sql`.

### Opción 2: Desarrollo desde el IDE

1. Levanta solo la infraestructura:

   ```bash
   docker compose up -d mariadb rabbitmq kafka stripe-cli phpmyadmin
   ```

2. Arranca los microservicios desde el IDE con el perfil `dev` (es el perfil por defecto) y las variables del `.env` en la configuración de ejecución.
3. Arranca el frontend:

   ```bash
   cd frontend
   ng serve --host 127.0.0.1
   ```

### Opción 3: Kubernetes (local)

Probado con el Kubernetes de Docker Desktop. Los manifiestos usan las mismas imágenes que Docker Compose.

1. Construye las imágenes:

   ```bash
   docker compose build
   ```

2. Crea el namespace y fíjalo como predeterminado:

   ```bash
   kubectl apply -f k8s/00-namespace.yaml
   kubectl config set-context --current --namespace=store
   ```

3. Crea el Secret a partir del `.env` y el ConfigMap con los datos de ejemplo:

   ```bash
   kubectl create secret generic store-secrets --from-env-file=.env
   kubectl create configmap mariadb-init --from-file=Docker/mariadb/init/store.sql
   ```

4. Despliega todo:

   ```bash
   kubectl apply -f k8s/
   kubectl get pods -w
   ```

5. Cuando todos los Pods estén en `Running`, abre los túneles en dos terminales:

   ```bash
   kubectl port-forward svc/gateway 8090:8090
   kubectl port-forward svc/authorization 9000:9000
   ```

### Monitorización (Prometheus + Grafana)

```bash
helm repo add prometheus-community https://prometheus-community.github.io/helm-charts
helm repo update
helm install monitoring prometheus-community/kube-prometheus-stack -n monitoring --create-namespace
kubectl apply -f k8s/70-servicemonitor.yaml -f k8s/71-prometheusrule.yaml
kubectl port-forward svc/monitoring-grafana 3000:80 -n monitoring
```

Dashboard recomendado: **JVM (Micrometer)**, ID 4701. Al importarlo, añade una variable de tipo *Data source* llamada `DS_PROMETHEUS`.

Qué incluyen los manifiestos:

- **Deployments** para los microservicios, el frontend, RabbitMQ y Kafka.
- **StatefulSet** con volumen persistente para MariaDB.
- **Secrets** generados desde el `.env` y **ConfigMaps** para la configuración no secreta. Cada servicio recibe solo las variables que necesita.
- **Probes** de arranque y disponibilidad, y **límites de memoria** ajustados a la JVM (`-XX:MaxRAMPercentage=75`).
- **phpMyAdmin** como herramienta de desarrollo (`kubectl port-forward svc/phpmyadmin 8081:80`).

## Próximos pasos

- [ ] Entrada al clúster con Gateway API en lugar de `port-forward`
- [ ] Despliegue en AWS con EKS, ECR, ALB y certificado HTTPS de ACM
- [ ] CI/CD con GitHub Actions
- [ ] Kustomize para separar la configuración de cada entorno

## Sobre el desarrollo

Casi todo el código lo he escrito a mano, sin agentes de IA. He usado la IA como apoyo para consultas, resolver dudas y depurar errores, y en la parte de seguridad me sirvió como referencia para la configuración.
