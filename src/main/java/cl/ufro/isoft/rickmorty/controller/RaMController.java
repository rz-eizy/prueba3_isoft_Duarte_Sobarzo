package cl.ufro.isoft.rickmorty.controller;

import cl.ufro.isoft.rickmorty.model.LocationCensusDTO;
import cl.ufro.isoft.rickmorty.model.LostCharacterDTO;
import cl.ufro.isoft.rickmorty.service.ApiService;

import java.util.Collections;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class RaMController {
    private final ApiService service;

    public RaMController(ApiService apiService){
        this.service = apiService;
    }

    @GetMapping("/characters/lost")
    public ResponseEntity<List<LostCharacterDTO>> getLostCharacters() {
        return ResponseEntity.ok(service.getLostCharacters());
    }
    
    @GetMapping("/characters/species-dominance/{species}")
    public ResponseEntity<Object> desafio2(@PathVariable String species){
        return service.dominanciaPorEspecie(species);
    }

    @GetMapping("/locations/{id}/census")
    public ResponseEntity<?> desafio3(@PathVariable String id){
        LocationCensusDTO census = service.getLocationCensus(id);
        if (census == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Collections.singletonMap("error", "Ubicación '" + id + "' no encontrada"));
        }
        return ResponseEntity.ok(census);
    }

    @GetMapping("/episodes/season/{season}")
    public ResponseEntity<Object> desafio4(@PathVariable int season){
        return service.episodiosPorTemporada(season);
    }
}
