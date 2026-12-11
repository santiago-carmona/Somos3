/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.somos3.exception;

/**
 *
 * @author santi
 */

public class NegocioException extends RuntimeException {

    private final String clave;
    private final transient Object[] args;

    public NegocioException(String clave, Object... args) {
        super(clave);
        this.clave = clave;
        this.args = args;
    }

    public String getClave() {
        return clave;
    }

    public Object[] getArgs() {
        return args;
    }
}
