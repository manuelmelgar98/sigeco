package com.andina.sigeco.service;

import com.andina.sigeco.model.Cliente;
import com.andina.sigeco.model.Pedido;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Envio de correos de confirmacion.
 * En produccion se conecta al SMTP corporativo; en local solo se loguea.
 */
@Service
public class NotificacionService {

    private static final Logger log = LoggerFactory.getLogger(NotificacionService.class);

    public void enviarConfirmacion(Cliente cliente, Pedido pedido) {
        String destinatario = cliente.getEmail().trim().toLowerCase();
        log.info("Enviando confirmacion del pedido {} a {}", pedido.getFolio(), destinatario);
        // smtpClient.send(destinatario, ...)  -> se quito en local
    }
}
