package br.com.ifba.academia.infrastructure.pagination;

import java.util.Map;
import java.util.Set;

public final class PaginacaoUtil {
    private static final Set<String> PARAMETROS_PAGINACAO = Set.of("page", "size", "sort");

    private PaginacaoUtil() {
    }

    public static boolean foiSolicitada(Map<String, String> parametros) {
        return parametros != null
                && parametros.keySet().stream().anyMatch(PARAMETROS_PAGINACAO::contains);
    }
}
