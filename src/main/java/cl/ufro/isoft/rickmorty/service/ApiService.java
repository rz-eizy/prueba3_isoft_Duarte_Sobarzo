package cl.ufro.isoft.rickmorty.service;

import cl.ufro.isoft.rickmorty.model.CharacterModels;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ApiService {
    private final RestTemplate restTemplate;
    private final String URL = "";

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



    /*
        DESAFIO 4
    * */

}
