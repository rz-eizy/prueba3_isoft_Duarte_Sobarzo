package cl.ufro.isoft.rickmorty.service;

import cl.ufro.isoft.rickmorty.model.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class ApiService {
    private final RestTemplate restTemplate;
    private final String URL = "";
    private static final int TEMPORADA_MINIMA = 1;
    private static final int TEMPORADA_MAXIMA = 5;

    public ApiService(RestTemplate restTemplate){
        this.restTemplate = restTemplate;
    }

    /*
            Metodo generalizado para que este reciba los parametros:
            - request: Ruta de la solicitud
            - responseType: Flexible a el tipo de respuesta que se espere
            Se dejo de esta manera para que pueda ser utilizado de la forma que se crea conveniente

            Metodo de uso:
                solicitudApi("pokemon/1", PokemonResponse.class)
            Como PokemonResponse usa un record con los parametros id y name
            la respuesta va a ser:
            { "id": 1, "name": "bulbasaur" }

            Para generar un record optimo es conveniente revisar la api para encontrar una solicitud
            documentada que entregue los datos que se necesitan:
                - https://pokeapi.co/docs/v2
        */
    public <T> T solicitudApi(String request, Class<T> responseType){
        try {
            return restTemplate.getForEntity(request, responseType).getBody();
        } catch (RestClientException e) {
            return null;
        }
    }


    /*
        DESAFIO 1
    * */
    public List<LostCharacterDTO> getLostCharacters() {
        String ids = IntStream.rangeClosed(1, 100)
                .mapToObj(String::valueOf)
                .collect(Collectors.joining(","));

        RmCharacterResponse[] characters = solicitudApi(
                "https://rickandmortyapi.com/api/character/" + ids,
                RmCharacterResponse[].class
        );

        if (characters == null) {
            return Collections.emptyList();
        }

        return Arrays.stream(characters)
                .filter(c -> "unknown".equals(c.getStatus()) && "Alien".equals(c.getSpecies()))
                .map(c -> new LostCharacterDTO(
                        c.getId(),
                        c.getName(),
                        c.getGender(),
                        (c.getLocation() != null && c.getLocation().getName() != null)
                                ? c.getLocation().getName()
                                : "unknown",
                        (c.getEpisode() != null) ? c.getEpisode().size() : 0
                ))
                .collect(Collectors.toList());
    }
   


    /*
        DESAFIO 2
    * */
    public ResponseEntity<Object> dominanciaPorEspecie(String species) {
        List<CharacterModels.CharacterResource> personajes = new ArrayList<>();
        int paginaActual = 1;
        int totalPaginas = 1;

        do {
            String ruta = "https://rickandmortyapi.com/api/character/?species=" + species + "&page=" + paginaActual;
            CharacterModels.CharacterPageResponse pagina = solicitudApi(ruta, CharacterModels.CharacterPageResponse.class);

            if (pagina == null || pagina.results() == null) {
                if (paginaActual == 1) {
                    return especieNoEncontrada(species);
                }
                return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(
                        Map.of("error", "No fue posible obtener los personajes desde la Rick and Morty API")
                );
            }

            for (CharacterModels.CharacterResource personaje : pagina.results()) {
                if (personaje.species() != null && personaje.species().equalsIgnoreCase(species)) {
                    personajes.add(personaje);
                }
            }

            totalPaginas = (pagina.info() == null) ? 1 : pagina.info().pages();
            paginaActual++;
        } while (paginaActual <= totalPaginas);

        if (personajes.isEmpty()) {
            return especieNoEncontrada(species);
        }

        CharacterModels.CharacterResource masFrecuente = personajes.get(0);
        for (CharacterModels.CharacterResource personaje : personajes) {
            int episodiosActual = cantidadEpisodios(personaje);
            int episodiosMaximo = cantidadEpisodios(masFrecuente);

            if (episodiosActual > episodiosMaximo
                    || (episodiosActual == episodiosMaximo && personaje.id() < masFrecuente.id())) {
                masFrecuente = personaje;
            }
        }

        CharacterModels.SpeciesDominanceDTO respuesta = new CharacterModels.SpeciesDominanceDTO(
                personajes.get(0).species(),
                personajes.size(),
                new CharacterModels.FrequentCharacterDTO(
                        masFrecuente.id(),
                        masFrecuente.name(),
                        cantidadEpisodios(masFrecuente)
                )
        );

        return ResponseEntity.ok(respuesta);
    }

    private int cantidadEpisodios(CharacterModels.CharacterResource personaje) {
        return personaje.episode() == null ? 0 : personaje.episode().size();
    }

    private ResponseEntity<Object> especieNoEncontrada(String species) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                Map.of("error", "Especie '" + species + "' no encontrada")
        );
    }



    /*
        DESAFIO 3
    * */
    public LocationCensusDTO getLocationCensus(String id) {
        RmLocationResponse location = solicitudApi(
                "https://rickandmortyapi.com/api/location/" + id,
                RmLocationResponse.class
        );

        if (location == null) {
            return null;
        }

        Map<String, Integer> estados = new LinkedHashMap<>();
        estados.put("Alive", 0);
        estados.put("Dead", 0);
        estados.put("unknown", 0);

        List<String> residentUrls = location.getResidents();
        if (residentUrls == null || residentUrls.isEmpty()) {
            return new LocationCensusDTO(
                    location.getId(),
                    location.getName(),
                    location.getType(),
                    location.getDimension(),
                    0,
                    estados
            );
        }

        List<RmCharacterResponse> residents = obtenerResidentesEnLote(residentUrls);
        for (RmCharacterResponse resident : residents) {
            String status = resident.getStatus();
            if (estados.containsKey(status)) {
                estados.put(status, estados.get(status) + 1);
            } else {
                estados.put("unknown", estados.get("unknown") + 1);
            }
        }

        return new LocationCensusDTO(
                location.getId(),
                location.getName(),
                location.getType(),
                location.getDimension(),
                residents.size(),
                estados
        );
    }

    private List<RmCharacterResponse> obtenerResidentesEnLote(List<String> residentUrls) {
        String ids = residentUrls.stream()
                .map(url -> url.substring(url.lastIndexOf('/') + 1))
                .collect(Collectors.joining(","));

        String batchUrl = "https://rickandmortyapi.com/api/character/" + ids;

        if (residentUrls.size() == 1) {
            RmCharacterResponse single = solicitudApi(batchUrl, RmCharacterResponse.class);
            return single != null ? Collections.singletonList(single) : Collections.emptyList();
        }

        RmCharacterResponse[] multiple = solicitudApi(batchUrl, RmCharacterResponse[].class);
        return multiple != null ? Arrays.asList(multiple) : Collections.emptyList();
    }



    /*
        DESAFIO 4
    * */
    public ResponseEntity<Object> episodiosPorTemporada(int season) {
        if (season < TEMPORADA_MINIMA || season > TEMPORADA_MAXIMA) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("error", "Temporada '" + season
                            + "' no encontrada. Temporadas válidas: 1, 2, 3, 4, 5")
            );
        }
        String codigoTemporada = String.format("S%02d", season);
        String siguientePagina = "https://rickandmortyapi.com/api/episode?episode=" + codigoTemporada;

        List<EpisodeModels.EpisodeDTO> episodios = new ArrayList<>();

        while (siguientePagina != null) {
            EpisodeModels.EpisodePageResponse pagina = solicitudApi(siguientePagina, EpisodeModels.EpisodePageResponse.class);

            if (pagina == null || pagina.results() == null) {
                return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(
                        Map.of("error", "No fue posible obtener los episodios desde la Rick and Morty API")
                );
            }

            for (EpisodeModels.EpisodeResource episodio : pagina.results()) {
                episodios.add(new EpisodeModels.EpisodeDTO(
                        episodio.episode(),
                        episodio.name(),
                        episodio.airDate(),
                        episodio.characters() == null ? 0 : episodio.characters().size()
                ));
            }
            siguientePagina = (pagina.info() == null) ? null : pagina.info().next();
        }
        return ResponseEntity.ok(episodios);
    }

}
