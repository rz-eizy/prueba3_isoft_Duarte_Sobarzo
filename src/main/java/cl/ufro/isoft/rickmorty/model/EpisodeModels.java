package cl.ufro.isoft.rickmorty.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class EpisodeModels {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record EpisodePageResponse(
            EpisodeInfo info,
            List<EpisodeResource> results
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record EpisodeInfo(
            int count,
            int pages,
            String next,
            String prev
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record EpisodeResource(
            int id,
            String name,
            @JsonProperty("air_date") String airDate,
            String episode,
            List<String> characters
    ) {}

    public record EpisodeDTO(
            String codigo,
            String nombre,
            @JsonProperty("fecha_emision") String fechaEmision,
            @JsonProperty("total_personajes") int totalPersonajes
    ) {}
}