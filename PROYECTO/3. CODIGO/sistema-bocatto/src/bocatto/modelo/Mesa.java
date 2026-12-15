package bocatto.modelo;

import java.io.Serializable;

/** Mesa del restaurante con su código QR (REQ002, REQ004 y REQ008). */
public class Mesa implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int numero;
    private String codigoQR;

    public Mesa(int numero, String codigoQR) {
        this.numero = numero;
        this.codigoQR = codigoQR;
    }

    public void asignarCodigoQR(String codigoQR) { this.codigoQR = codigoQR; }
    public int getNumero() { return numero; }
    public String getCodigoQR() { return codigoQR; }
}
