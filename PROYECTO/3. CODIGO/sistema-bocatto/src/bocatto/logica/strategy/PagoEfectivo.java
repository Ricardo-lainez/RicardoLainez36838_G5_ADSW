package bocatto.logica.strategy;

/** Estrategia concreta: el valor recibido tiene que alcanzar y se calcula el cambio. */
public class PagoEfectivo implements EstrategiaPago {

    @Override
    public String getNombre() {
        return "Efectivo";
    }

    @Override
    public ResultadoPago pagar(double total, DatosPago datos) {
        double recibido = datos.getMontoRecibido();
        if (recibido < total) {
            return ResultadoPago.rechazado(String.format(
                    "El valor recibido ($%.2f) no alcanza para el total ($%.2f).", recibido, total));
        }
        double cambio = Math.round((recibido - total) * 100.0) / 100.0;
        return ResultadoPago.aprobado(String.format("Recibido $%.2f, cambio $%.2f", recibido, cambio), cambio);
    }
}
