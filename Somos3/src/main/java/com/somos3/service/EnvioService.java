/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.somos3.service;

import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;


/**
 *
 * @author santi
 */

@Service
public class EnvioService {

    private final BigDecimal costoFijo;

    public EnvioService(@Value("${app.envio.costo:2500}") BigDecimal costoFijo) {
        this.costoFijo = costoFijo;
    }

    public BigDecimal calcular(BigDecimal subtotal) {
        return subtotal != null && subtotal.signum() > 0 ? costoFijo : BigDecimal.ZERO;
    }
}
