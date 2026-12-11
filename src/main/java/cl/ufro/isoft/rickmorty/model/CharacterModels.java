package cl.ufro.isoft.rickmorty.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class CharacterModels {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CharacterPageResponse(
            CharacterInfo info,
            List<CharacterResource> results
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CharacterInfo(
            int count,
            int pages,
            String next,
            String prev
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CharacterResource(
            int id,
            String name,
            String species,
            List<String> episode
    ) {}

    public record SpeciesDominanceDTO(
            String especie,
            @JsonProperty("total_personajes") int totalPersonajes,
            @JsonProperty("personaje_mas_frecuente") FrequentCharacterDTO personajeMasFrecuente
    ) {}

    public record FrequentCharacterDTO(
            int id,
            String nombre,
            int episodios
    ) {}
}