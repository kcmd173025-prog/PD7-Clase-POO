# Modelo Entidad-Relación — PD6

```mermaid
erDiagram
    STANDS {
        varchar id PK
        varchar ubicacion
        double metros_cuadrados
        double costo
        varchar estado
    }

    EDITORIALES {
        varchar id PK
        varchar nombre
        varchar pais
        varchar contacto
    }

    RESERVACIONES {
        varchar id PK
        varchar id_stand UK,FK
        varchar id_editorial FK
        varchar fecha
        varchar fecha_limite
        varchar estado_pago
    }

    PAGOS {
        varchar id PK
        varchar id_reservacion FK
        double monto
        varchar fecha_pago
        varchar metodo_pago
    }

    NOTIFICACIONES {
        varchar id PK
        varchar id_editorial FK
        varchar titulo
        varchar mensaje
        varchar fecha
        boolean leida
    }

    STANDS ||--o| RESERVACIONES : "asigna"
    EDITORIALES ||--o{ RESERVACIONES : "realiza"
    RESERVACIONES ||--o{ PAGOS : "recibe abonos"
    EDITORIALES ||--o{ NOTIFICACIONES : "recibe"
```
