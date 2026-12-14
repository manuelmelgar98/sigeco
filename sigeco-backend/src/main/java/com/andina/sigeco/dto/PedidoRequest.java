package com.andina.sigeco.dto;

import lombok.Data;

import java.util.List;

@Data
public class PedidoRequest {

    private Long clienteId;

    private List<ItemRequest> items;

    @Data
    public static class ItemRequest {
        private Long productoId;
        private Integer cantidad;
    }
}
