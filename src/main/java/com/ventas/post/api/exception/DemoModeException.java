package com.ventas.post.api.exception;

public class DemoModeException extends RuntimeException {

    public DemoModeException() {
        super("Modo DEMO: no es posible agregar, modificar ni eliminar información.");
    }
}