package com.andina.sigeco.service;

import com.andina.sigeco.model.Cliente;
import com.andina.sigeco.model.Pedido;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * Envio de correos de confirmacion.
 * En produccion se conecta al SMTP corporativo; en local solo se loguea.
 */
@Service
public class NotificacionService {

    private static final Logger log = LoggerFactory.getLogger(NotificacionService.class);

    public void enviarConfirmacion(Cliente cliente, Pedido pedido) {
        if (cliente == null || !StringUtils.hasText(cliente.getEmail())) {
            Long clienteId = cliente != null ? cliente.getId() : null;
            String folio = pedido != null ? pedido.getFolio() : null;
            log.warn("Cliente {} sin email: no se envía la confirmación del pedido {}", clienteId, folio);
            return;
        }

        String destinatario = cliente.getEmail().trim().toLowerCase();
        log.info("Enviando confirmacion del pedido {} a {}", pedido.getFolio(), destinatario);
        // smtpClient.send(destinatario, ...)  -> se quito en local
    }
}
