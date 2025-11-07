# Sistema Multi-Tenant para Restaurantes

## Configuración Automática Implementada

El sistema ahora está completamente automatizado para manejar múltiples tenants (restaurantes) con sus propios esquemas de base de datos.

### ✅ Qué se Automatizó

1. **Creación automática de esquemas por tenant**
2. **Inicialización automática de tablas para cada restaurante**
3. **Inserción de datos de ejemplo**
4. **Manejo robusto de errores de conexión**
5. **Pool de conexiones optimizado**

### 🚀 Instrucciones de Inicio

#### 1. Levantar las bases de datos
```bash
# Iniciar Docker Compose para las bases de datos
./gradlew composeUp

# O manualmente:
docker-compose -f src/main/docker/services.yml up -d
```

#### 2. Ejecutar la aplicación
```bash
./gradlew bootRun
```

### 🧪 Probar el Multi-Tenant

La aplicación automáticamente:
- Crea los esquemas `rest_1`, `rest_2`, `rest_3`
- Inserta datos de ejemplo en cada esquema
- Configura 3 restaurantes de prueba

#### Endpoints de Prueba

**1. Información del tenant:**
```bash
curl -H "X-Tenant-ID: rest_1" http://localhost:8080/api/test/tenant-info
curl -H "X-Tenant-ID: rest_2" http://localhost:8080/api/test/tenant-info
curl -H "X-Tenant-ID: rest_3" http://localhost:8080/api/test/tenant-info
```

**2. Categorías por tenant:**
```bash
curl -H "X-Tenant-ID: rest_1" http://localhost:8080/api/test/categorias
curl -H "X-Tenant-ID: rest_2" http://localhost:8080/api/test/categorias
```

**3. Productos por tenant:**
```bash
curl -H "X-Tenant-ID: rest_1" http://localhost:8080/api/test/productos
curl -H "X-Tenant-ID: rest_2" http://localhost:8080/api/test/productos
```

**4. Mesas por tenant:**
```bash
curl -H "X-Tenant-ID: rest_1" http://localhost:8080/api/test/mesas
curl -H "X-Tenant-ID: rest_3" http://localhost:8080/api/test/mesas
```

### 🏗️ Arquitectura

```
Config DB (puerto 5432)          Tenant DB (puerto 5433)
├── tenants                       ├── Schema: rest_1
├── databases                     │   ├── categorias
                                  │   ├── productos
                                  │   ├── mesas
                                  │   ├── pedidos
                                  │   └── detalles_pedido
                                  ├── Schema: rest_2
                                  │   ├── categorias
                                  │   └── ... (mismas tablas)
                                  └── Schema: rest_3
                                      ├── categorias
                                      └── ... (mismas tablas)
```

### 📝 Tenants Configurados

| Tenant ID | Nombre | Email | Schema |
|-----------|---------|-------|---------|
| rest_1 | Restaurant prueba | restaurant@example.com | rest_1 |
| rest_2 | La Parrilla del Chef | chef@parrilla.com | rest_2 |
| rest_3 | Pizzería Italiana | info@pizzaitaliana.com | rest_3 |

### 🔧 Componentes Principales

1. **TenantInterceptor**: Captura el header `X-Tenant-ID`
2. **TenantContext**: Maneja el contexto del tenant actual
3. **DataSourceManager**: Gestiona conexiones a diferentes shards
4. **SchemaManager**: Crea esquemas y tablas automáticamente
5. **TenantDslContextResolver**: Proporciona DSLContext con el schema correcto

### ⚡ Características

- **Aislamiento completo**: Cada tenant tiene su propio schema
- **Escalabilidad**: Soporte para múltiples shards
- **Cache**: Configuraciones de tenant se cachean
- **Resilencia**: Manejo robusto de errores de conexión
- **Automatización**: Todo se configura automáticamente al inicio

### 🛠️ Agregar Nuevos Tenants

1. Insertar en la tabla `tenants` en la Config DB
2. Reiniciar la aplicación (automáticamente crea el schema)

```sql
INSERT INTO tenants (tenant_id, nombre, email, activo, shard_id, schema_name, created_at, updated_at)
VALUES ('rest_4', 'Nuevo Restaurante', 'nuevo@rest.com', true, 'dbselected1', 'rest_4', now(), now());
```

### 🐛 Solución de Problemas

Si encuentras errores:

1. **Verificar que las bases de datos estén corriendo:**
   ```bash
   docker ps
   ```

2. **Verificar logs:**
   ```bash
   ./gradlew bootRun
   # Buscar mensajes como "DataSource creado para shard"
   ```

3. **Verificar conectividad:**
   ```bash
   psql -h localhost -p 5432 -U postgres -d restaurant_config
   psql -h localhost -p 5433 -U postgres -d postgres
   ```