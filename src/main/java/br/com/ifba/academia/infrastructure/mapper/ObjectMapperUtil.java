package br.com.ifba.academia.infrastructure.mapper;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.stereotype.Component;

/** Conversor central de objetos de domínio e DTOs da API. */
@Component
public class ObjectMapperUtil {
    private final ModelMapper modelMapper;

    public ObjectMapperUtil() {
        this.modelMapper = new ModelMapper();
        this.modelMapper.getConfiguration()
                .setMatchingStrategy(MatchingStrategies.STRICT)
                .setSkipNullEnabled(true);
    }

    public <D, E> D map(E origem, Class<D> destino) {
        return origem == null ? null : modelMapper.map(origem, destino);
    }

    public <D, E> List<D> mapAll(Collection<E> origens, Class<D> destino) {
        if (origens == null) {
            return List.of();
        }
        return origens.stream()
                .filter(Objects::nonNull)
                .map(origem -> map(origem, destino))
                .collect(Collectors.toList());
    }
}
