package com.cale.demo.application.port.in.auth;

public class RegistrarUsuarioCommand {

    private final String nombre;
    private final String apellido;
    private final String email;
    private final String password;

    public RegistrarUsuarioCommand(
            String nombre,
            String apellido,
            String email,
            String password) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.email = email;
        this.password = password;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }
}