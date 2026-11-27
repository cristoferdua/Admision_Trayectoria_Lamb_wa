# Guía: demostrar el panel de Grafana (ACTIVO / CAÍDO) — Pregunta 4

*Guía de práctica para el examen final de Distribuidas — Pregunta 4: panel de estado del microservicio*

| Dato | Valor |
|---|---|
| Servicio de ejemplo | `cristoferdua-notificacion-ms` |
| Prometheus | [http://localhost:19090](http://localhost:19090) |
| Grafana | [http://localhost:13000](http://localhost:13000) (`admin` / `admin`) |
| Puntos | 6 (1 + 2 + 1 + 1 + 1) |
| Guía relacionada | [Agregar un servicio con saga Kafka](servicio-saga-kafka.md) |

!!! info "Qué vas a demostrar"
    Un panel **Stat** que dice **ACTIVO** (verde) o **CAÍDO** (rojo) según el estado de tu
    microservicio. Prometheus lo descubre **solo por Eureka**; no se configura a mano.

!!! tip "🔁 Cambia esto"
    Reemplaza `cristoferdua` por tu prefijo en la consulta de Grafana. El resto de la guía no cambia.

---

## 0. Antes de empezar

Debes tener corriendo:

- El microservicio `<prefijo>-notificacion-ms` (puerto `8090`).
- Prometheus (`lamb-prometheus-dev`) y Grafana (`lamb-grafana-dev`).
- El servicio registrado en Eureka ([http://localhost:18761](http://localhost:18761)).

Si aún no lo tienes, sigue primero la [guía de la saga](servicio-saga-kafka.md).

---

## 1. Prometheus ve el servicio (1 pto)

Abre [http://localhost:19090/targets](http://localhost:19090/targets) y busca el job
**`lamb-microservicios`**.

Debe aparecer un target con la etiqueta:

```text
application="CRISTOFERDUA-NOTIFICACION-MS"
```

y estado **UP**.

No configuras nada: `obs/prometheus/prometheus-dev.yml` usa `eureka_sd_configs`, y la etiqueta
`application` sale de `__meta_eureka_app_name` (por eso está en MAYÚSCULAS).

!!! success "Qué muestras al docente"
    El target en **UP** en la página **Targets**, con la etiqueta `application` en mayúsculas.

!!! note "Si no aparece"
    Espera 15–30 s (Prometheus refresca Eureka) y confirma que el servicio está en
    [http://localhost:18761](http://localhost:18761). También puedes probar en la pestaña
    **Graph** de Prometheus:

    ```promql
    up{job="lamb-microservicios"}
    ```

---

## 2. Crear el panel Stat (2 ptos)

1. Entra a [http://localhost:13000](http://localhost:13000) con **admin / admin**.
2. Menú izquierdo → **Dashboards** → **New** → **New dashboard**.
3. Clic en **Add visualization**.
4. En **Select data source**, elige **Prometheus**.
5. Arriba a la derecha, en el selector de visualización, elige **Stat**.
6. En el editor de la consulta, cambia de **Builder** a **Code** (icono `</>` o botón **Code**).
7. Pega la consulta:

```promql
max(up{application=~"(?i)cristoferdua-notificacion-ms"}) or vector(0)
```

8. En **Query options → Type**, elige **Instant** (para que devuelva un solo valor).
9. En **Panel options → Title**, escribe:

```text
Estado de cristoferdua-notificacion-ms
```

10. En **Standard options**:
    - **Color mode:** `Background`
    - **Color scheme:** `From thresholds (by value)`
    - **Graph mode:** `None`
    - **Text mode:** `Value`
11. Clic en **Apply**.

En este punto el panel debe mostrar **1** cuando el servicio está arriba.

!!! note "¿Por qué `or vector(0)`?"
    Si el target desaparece de Prometheus, `up{...}` no devuelve ninguna serie. `or vector(0)`
    fuerza un `0` para que el panel siempre tenga un valor y muestre **CAÍDO**.

---

## 3. Mapeo de valores y color (1 pto)

Con el panel en edición, en el panel derecho:

**Value mappings** → **Add value mapping** → tipo **Value**:

| Valor | Texto | Color |
|---:|---|---|
| `1` | `ACTIVO` | verde |
| `0` | `CAÍDO` | rojo |

**Thresholds** (Standard options → Thresholds):

- Base: **rojo**
- Agrega un threshold en `1`: **verde**

Así el **fondo** cambia de color: verde con `1`, rojo con `0`.

Queda como la Figura 2:

```text
+----------------------------------------+
| Estado de cristoferdua-notificacion-ms |
+----------------------------------------+
|                 ACTIVO                 |
|             (fondo verde)              |
+----------------------------------------+
```

Guarda el dashboard: botón **Save** (arriba a la derecha) → nombre, por ejemplo
`Estado de servicios` → **Save**.

---

## 4. Apagar y encender (2 ptos)

Para verlo cambiar, pon el dashboard en auto-refresh: arriba a la derecha, selector de refresh → **5s**.

### Apagar (1 pto)

1. Ve a la terminal donde corre el microservicio y presiona `Ctrl+C`.
2. Espera. El panel debe pasar a **CAÍDO** (rojo).
3. Puede tardar hasta **2 minutos** porque Eureka retiene la instancia; normalmente cambia en
   ~15–30 s, cuando el scrape falla.

### Encender (1 pto)

```powershell
cd services\cristoferdua-notificacion-ms
.\mvnw.cmd spring-boot:run
```

Espera el siguiente scrape y el panel vuelve a **ACTIVO** (verde).

---

## 5. Guion para el docente

| Momento | Qué dices / muestras |
|---|---|
| Targets | "Prometheus descubre el servicio solo por Eureka; aquí está en UP con la etiqueta `application`." |
| Panel | "El panel Stat usa `max(up{...}) or vector(0)`: devuelve 1 si está arriba y 0 si no." |
| Mapeo | "1 se muestra ACTIVO en verde y 0 CAÍDO en rojo." |
| Apagar | "Detengo el microservicio; el panel pasa a CAÍDO." |
| Encender | "Lo vuelvo a arrancar; el panel regresa a ACTIVO." |

---

## 6. Si algo falla

| Síntoma | Solución |
|---|---|
| El target no aparece en Prometheus | Espera 15–30 s; confirma que el servicio está en Eureka (`http://localhost:18761`). |
| La consulta devuelve **No data** | Revisa la regex y que la etiqueta sea `application` (no `app`). Prueba `up{job="lamb-microservicios"}`. |
| El panel se queda en 1 al apagar | Espera el siguiente scrape (15 s) o hasta 2 min por Eureka; verifica que el proceso murió. |
| No sale el texto ACTIVO/CAÍDO | Revisa que el Value mapping sea de tipo **Value** (no Regex) con `1` y `0`. |
| El fondo no cambia de color | Pon **Color mode = Background** y **Color scheme = From thresholds (by value)**; thresholds 0 rojo y 1 verde. |
| "Datasource not found" | Elige la fuente **Prometheus** (ya provisionada, es la default). |
| El panel muestra un rango en vez de un valor | Activa **Instant** en las opciones de la consulta. |
