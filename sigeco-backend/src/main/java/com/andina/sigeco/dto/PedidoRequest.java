package com.andina.sigeco.dto;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class PedidoRequest {

    @NotNull(message = "Selecciona un cliente.")
    private Long clienteId;

    @NotEmpty(message = "Agrega al menos un producto.")
    @Valid
    private List<ItemRequest> items;

    @Data
    public static class ItemRequest {

        @NotNull(message = "Selecciona un producto.")
        private Long productoId;

        @NotNull(message = "Captura la cantidad.")
        @Min(value = 1, message = "La cantidad debe ser al menos 1.")
        private Integer cantidad;
    }
}
