package modelo;

public class Cliente {
    private int idCliente;
    private String rut;
    private String nombreCompleto;
    private String correo;
    private String telefono;

    public Cliente() {
    }

    public Cliente(int idCliente, String rut, String nombreCompleto, String correo, String telefono) {
        this.idCliente = idCliente;
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setCorreo(correo);
        setTelefono(telefono);
    }

    public Cliente(String rut, String nombreCompleto, String correo, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setCorreo(correo);
        setTelefono(telefono);
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("El RUT del cliente es obligatorio.");
        }
        this.rut = rut.trim();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre completo del cliente es obligatorio.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || !correo.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("Ingresa un correo electrónico válido.");
        }
        this.correo = correo.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new IllegalArgumentException("El teléfono de contacto es obligatorio.");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
