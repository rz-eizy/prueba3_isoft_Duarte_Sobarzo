package cl.ufro.isoft.rickmorty.service;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import cl.ufro.isoft.rickmorty.model.LostCharacterDTO;
import cl.ufro.isoft.rickmorty.model.RmCharacterResponse;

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



    /*
        DESAFIO 3
    * */



    /*
        DESAFIO 4
    * */

}
