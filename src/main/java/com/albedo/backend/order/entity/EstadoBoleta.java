package com.albedo.backend.order.entity;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

/** Estados de una boleta. La etiqueta es el texto que muestra el frontend. */
public enum EstadoBoleta {
    PENDIENTE("Pendiente"),
    EN_PREPARACION("En preparación"),
    ENVIADO("Enviado"),
    ENTREGADO("Entregado"),
    CANCELADO("Cancelado");

    private final String etiqueta;

    EstadoBoleta(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /** Acepta la etiqueta ("En preparación") o el nombre ("EN_PREPARACION"), sin importar tildes ni mayúsculas. */
    public static Optional<EstadoBoleta> desdeTexto(String texto) {
        if (texto == null) return Optional.empty();
        String buscado = normalizar(texto);
        return Arrays.stream(values())
                .filter(e -> normalizar(e.name()).equals(buscado) || normalizar(e.etiqueta).equals(buscado))
                .findFirst();
    }

    private static String normalizar(String valor) {
        return Normalizer.normalize(valor, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replace('_', ' ')
                .trim()
                .toLowerCase(Locale.ROOT);
    }
}
