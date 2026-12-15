package bocatto.logica.strategy;

/** Estrategia concreta: transferencia. No hay cambio, pero el número de comprobante es obligatorio. */
public class PagoDigital implements EstrategiaPago {

    @Override
    public String getNombre() {
        return "Digital / transferencia";
    }

    @Override
    public ResultadoPago pagar(double total, DatosPago datos) {
        String comprobante = datos.getComprobante();
        if (comprobante.isEmpty()) {
            return ResultadoPago.rechazado("Ingresa el número de comprobante de la transferencia.");
        }
        if (!comprobante.matches("[A-Za-z0-9-]{4,30}")) {
            return ResultadoPago.rechazado("El comprobante debe tener entre 4 y 30 letras o números.");
        }
        return ResultadoPago.aprobado("Comprobante " + comprobante, 0);
    }
}
