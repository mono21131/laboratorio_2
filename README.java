import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;


enum NivelRiesgo {
    NORMAL,
    ADVERTENCIA,
    CRITICO
}

record LecturaSensor(
    String sensorId,
    double valor,
    String unidad,
    NivelRiesgo riesgo,
    String mensaje
) {}

abstract class Sensor {
    private final String id;
    private final String ubicacion;
    private volatile boolean activo;

    public Sensor(String id, String ubicacion, boolean activo) {
        this.id = id;
        this.ubicacion = ubicacion;
        this.activo = activo;
    }

    public String getId() { return id; }
    public String getUbicacion() { return ubicacion; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public abstract LecturaSensor tomarLectura();
    public abstract NivelRiesgo evaluarRiesgo(double valor);
}

class SensorHumedadSuelo extends Sensor {

    public SensorHumedadSuelo(String id, String ubicacion, boolean activo) {
        super(id, ubicacion, activo);
    }

    @Override
    public NivelRiesgo evaluarRiesgo(double valor) {
        if (valor < 20.0) {
            return NivelRiesgo.CRITICO;
        } else if (valor < 35.0) {
            return NivelRiesgo.ADVERTENCIA;
        }
        return NivelRiesgo.NORMAL;
    }

    @Override
    public LecturaSensor tomarLectura() {
        double humedad = ThreadLocalRandom.current().nextDouble(0.0, 100.0);
        NivelRiesgo riesgo = evaluarRiesgo(humedad);
        String mensaje = "Humedad en suelo: " + String.format("%.2f", humedad) + "%";

        return new LecturaSensor(getId(), humedad, "%", riesgo, mensaje);
    }
}

class SensorTemperatura extends Sensor {

    public SensorTemperatura(String id, String ubicacion, boolean activo) {
        super(id, ubicacion, activo);
    }

    @Override
    public NivelRiesgo evaluarRiesgo(double valor) {
        if (valor > 38.0) {
            return NivelRiesgo.CRITICO;
        } else if (valor > 30.0) {
            return NivelRiesgo.ADVERTENCIA;
        }
        return NivelRiesgo.NORMAL;
    }

    @Override
    public LecturaSensor tomarLectura() {
        double temp = ThreadLocalRandom.current().nextDouble(15.0, 45.0);
        NivelRiesgo riesgo = evaluarRiesgo(temp);
        String mensaje = "Temperatura ambiente: " + String.format("%.2f", temp) + "°C";

        return new LecturaSensor(getId(), temp, "°C", riesgo, mensaje);
    }
}

class EstacionMonitoreo {
    private final List<Sensor> sensores = new ArrayList<>();

    public void agregarSensor(Sensor sensor) {
        sensores.add(sensor);
    }

    public void procesarLecturas() {
        System.out.println("--- REGISTRO DE LECTURAS ---");
        for (Sensor s : sensores) {
            if (s.isActivo()) {
                LecturaSensor lectura = s.tomarLectura();
                System.out.println("[" + lectura.sensorId() + "] " + lectura.mensaje() + " | Estado: " + lectura.riesgo());
            }
        }
    }

    public void filtrarEstadosCriticos() {
        System.out.println("\n--- EVALUACIÓN DE ALERTAS ---");
        for (Sensor s : sensores) {
            if (s.isActivo()) {
                LecturaSensor lectura = s.tomarLectura();
                
                // Verificación fuertemente tipada con Enum (Sin Magic Strings)
                if (lectura.riesgo() == NivelRiesgo.CRITICO) {
                    System.out.println("ALERTA CRÍTICA: " + lectura.sensorId() + " -> " + lectura.mensaje());
                }
            }
        }
    }
}

public class Main {
    public static void main(String[] args) {
        EstacionMonitoreo estacion = new EstacionMonitoreo();

        estacion.agregarSensor(new SensorHumedadSuelo("HUM-01", "Lote Norte", true));
        estacion.agregarSensor(new SensorTemperatura("TEMP-01", "Invernadero", true));

        estacion.procesarLecturas();
        estacion.filtrarEstadosCriticos();
    }
}
