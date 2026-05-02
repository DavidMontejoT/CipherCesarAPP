# Cipher César

Cifrado César con interfaz gráfica moderna en Java + Swing + FlatLaf.

## Requisitos

- **Java 17+**
- **Maven 3.8+**

## Compilar y ejecutar

```bash
# Compilar y empaquetar
mvn clean package

# Ejecutar
java -jar target/cipher-cesar-1.0.0.jar
```

## Atajos de teclado

| Atajo | Acción |
|-------|--------|
| `Ctrl + Enter` | Encriptar |
| `Ctrl + D` | Desencriptar |
| `Ctrl + C` | Copiar resultado |
| `Ctrl + L` | Limpiar todo |
| `Ctrl + T` | Intercambiar entrada ↔ resultado |
| `Ctrl + O` | Abrir archivo |
| `Ctrl + S` | Guardar resultado |

## Características

- Interfaz oscura moderna (FlatLaf Dark)
- Encriptación y desencriptación en tiempo real
- Slider de desplazamiento (1-25)
- Presets: ROT13, César (3), ROT5
- Carga y guardado de archivos de texto
- Copia al portapapeles
- Contador de caracteres
